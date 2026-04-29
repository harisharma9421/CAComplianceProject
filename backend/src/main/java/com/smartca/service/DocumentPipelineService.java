package com.smartca.service;

import com.smartca.dto.response.DocumentResponse;
import com.smartca.entity.Document;
import com.smartca.enums.DocumentStatus;
import com.smartca.exception.BusinessRuleException;
import com.smartca.exception.ResourceNotFoundException;
import com.smartca.filing.FilingRequest;
import com.smartca.filing.FilingResult;
import com.smartca.filing.FilingStrategy;
import com.smartca.filing.FilingStrategyFactory;
import com.smartca.ocr.OcrException;
import com.smartca.ocr.OcrService;
import com.smartca.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Document pipeline: runs real OCR asynchronously, then drives verification
 * and a simulated auto-filing to the government gateway. State is kept
 * in-memory keyed by document id (the DB persists the structural status
 * enum; this is live progress the UI polls).
 *
 * <p>OCR uses {@link OcrService} with strategy-per-filetype (PDF / image /
 * text). Filing remains time-based (mock gateway) — it completes ~4s after
 * verify so the UI shows the full Upload → OCR → Verify → Filing → Done
 * animation without calling a real government API.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentPipelineService {

    public enum OcrStatus { PENDING, PROCESSING, COMPLETED, FAILED }
    public enum VerificationStatus { UNVERIFIED, VERIFIED, REJECTED }
    public enum AutoFilingStatus { NOT_STARTED, IN_PROGRESS, FILED, FAILED }

    private static final long FILING_DURATION_MS = 4_000L;

    private final DocumentRepository documentRepository;
    private final DocumentService documentService;
    private final OcrService ocrService;
    private final FilingStrategyFactory filingStrategyFactory;

    private final Map<UUID, PipelineState> states = new ConcurrentHashMap<>();

    // ─── Public API ────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public DocumentResponse get(UUID documentId) {
        return documentService.getOne(documentId);
    }

    public OcrStatusView ocrStatus(UUID documentId) {
        Document doc = loadReadable(documentId);
        PipelineState s = ensureState(doc);
        OcrStatusView v = new OcrStatusView();
        v.documentId = doc.getId();
        v.status = s.ocrStatus;
        v.progress = estimateProgress(s);
        v.startedAt = s.ocrStartedAt;
        v.completedAt = s.ocrCompletedAt;
        v.errorMessage = s.ocrError;
        return v;
    }

    public ExtractedDataView extractedData(UUID documentId) {
        Document doc = loadReadable(documentId);
        PipelineState s = ensureState(doc);
        if (s.ocrStatus == OcrStatus.FAILED) {
            throw new BusinessRuleException(
                    s.ocrError != null ? s.ocrError : "OCR failed for this document");
        }
        if (s.ocrStatus != OcrStatus.COMPLETED) {
            throw new BusinessRuleException("OCR is still processing");
        }
        return buildExtractedView(doc, s);
    }

    @Transactional
    public ExtractedDataView verify(UUID documentId, VerifyRequest req, String verifierName) {
        Document doc = loadReadable(documentId);
        PipelineState s = ensureState(doc);
        if (s.ocrStatus != OcrStatus.COMPLETED) {
            throw new BusinessRuleException("Cannot verify before OCR completes");
        }
        s.name = req.name;
        s.pan = req.pan;
        s.gstin = req.gstin;
        s.amount = req.amount;
        s.verificationStatus = VerificationStatus.VERIFIED;
        s.verifiedAt = Instant.now();
        s.verifiedBy = verifierName;
        // Capture service metadata once, at verify time — the Document has
        // the live Tenant/ServiceMaster relationship. The strategy factory
        // resolves by code on tick, so the pipeline stays decoupled from
        // ServiceMaster after verify.
        if (doc.getService() != null) {
            s.serviceCode = doc.getService().getCode();
            s.serviceName = doc.getService().getName();
        }
        s.filingStatus = AutoFilingStatus.IN_PROGRESS;
        s.filingStartedAt = Instant.now();

        doc.setStatus(DocumentStatus.APPROVED);
        if (req.notes != null && !req.notes.isBlank()) {
            doc.setReviewedNotes(req.notes);
        }
        documentRepository.save(doc);

        log.info("Document {} verified by {}; auto-filing started", doc.getId(), verifierName);
        return buildExtractedView(doc, s);
    }

    public FilingStatusView filingStatus(UUID documentId) {
        Document doc = loadReadable(documentId);
        PipelineState s = ensureState(doc);
        tickFiling(s, doc);
        FilingStatusView v = new FilingStatusView();
        v.documentId = doc.getId();
        v.status = s.filingStatus;
        v.acknowledgementId = s.acknowledgementId;
        v.referenceNumber = s.referenceNumber;
        v.submittedAt = s.filingStartedAt;
        v.lastUpdatedAt = s.filingUpdatedAt;
        v.errorMessage = s.filingError;
        v.retryCount = s.filingRetries;
        v.serviceCode = s.serviceCode;
        v.serviceName = s.serviceName;
        v.serviceMessage = s.serviceMessage;
        return v;
    }

    /** Hook called by upload flows to pre-warm OCR the moment a doc is created. */
    public void onDocumentUploaded(Document doc) {
        ensureState(doc);
    }

    // ─── Internals ─────────────────────────────────────────────────────────

    private Document loadReadable(UUID id) {
        Document doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document", id));
        documentService.getOne(id); // auth check — throws if caller can't read
        return doc;
    }

    private PipelineState ensureState(Document doc) {
        return states.computeIfAbsent(doc.getId(), id -> kickOffOcr(doc));
    }

    private PipelineState kickOffOcr(Document doc) {
        PipelineState s = new PipelineState();
        s.ocrStatus = OcrStatus.PROCESSING;
        s.ocrStartedAt = Instant.now();

        OcrService.OcrRequest req = new OcrService.OcrRequest();
        req.setStoragePath(doc.getStoragePath());
        req.setFilename(doc.getOriginalFilename());
        req.setContentType(doc.getContentType());

        ocrService.extractAsync(req).whenComplete((result, ex) -> {
            if (ex != null) {
                Throwable cause = ex instanceof java.util.concurrent.CompletionException && ex.getCause() != null
                        ? ex.getCause() : ex;
                s.ocrStatus = OcrStatus.FAILED;
                s.ocrError = cause instanceof OcrException
                        ? cause.getMessage()
                        : "OCR failed: " + cause.getMessage();
                s.ocrCompletedAt = Instant.now();
                log.info("OCR failed for doc {}: {}", doc.getId(), s.ocrError);
                return;
            }
            s.name = result.getName();
            s.pan = result.getPan();
            s.gstin = result.getGstin();
            s.amount = result.getAmount();
            s.confidence = result.getConfidence();
            s.rawText = result.getRawText();
            s.strategy = result.getStrategy();
            s.ocrStatus = OcrStatus.COMPLETED;
            s.ocrCompletedAt = Instant.now();
            log.info("OCR completed for doc {} via {} (confidence={})",
                    doc.getId(), s.strategy, s.confidence);
        });

        return s;
    }

    private int estimateProgress(PipelineState s) {
        if (s.ocrStatus == OcrStatus.COMPLETED) return 100;
        if (s.ocrStatus == OcrStatus.FAILED) return 100;
        if (s.ocrStartedAt == null) return 5;
        // Soft curve: grow to 95% over ~8s so the bar animates while async work runs.
        long elapsed = Instant.now().toEpochMilli() - s.ocrStartedAt.toEpochMilli();
        int pct = (int) Math.min(95, 10 + (elapsed * 85) / 8_000L);
        return Math.max(pct, 5);
    }

    /**
     * Advance the filing state machine.
     *
     * <p>Business rule enforced here: filing only runs once OCR has completed
     * and a CA has verified the document. {@code verify()} already checks both;
     * this method is idempotent and safe to call on every poll.</p>
     */
    private void tickFiling(PipelineState s, Document doc) {
        if (s.filingStatus == AutoFilingStatus.NOT_STARTED) return;
        if (s.filingStatus == AutoFilingStatus.FILED
                || s.filingStatus == AutoFilingStatus.FAILED) return;

        long elapsed = Instant.now().toEpochMilli() - s.filingStartedAt.toEpochMilli();
        if (elapsed < FILING_DURATION_MS) {
            s.filingUpdatedAt = Instant.now();
            return;
        }

        // Safety net — should never trip because verify() guards this, but
        // makes the strategy path impossible to enter without OCR + verify.
        if (s.ocrStatus != OcrStatus.COMPLETED
                || s.verificationStatus != VerificationStatus.VERIFIED) {
            s.filingStatus = AutoFilingStatus.FAILED;
            s.filingError = "Cannot file: OCR and verification must complete first";
            s.filingUpdatedAt = Instant.now();
            return;
        }

        FilingStrategy strategy = filingStrategyFactory.resolve(s.serviceCode);
        s.serviceStrategy = strategy.getClass().getSimpleName();

        FilingRequest req = FilingRequest.builder()
                .documentId(doc.getId())
                .tenantId(doc.getTenant() != null ? doc.getTenant().getId() : null)
                .clientUserId(doc.getClientUser() != null ? doc.getClientUser().getId() : null)
                .serviceCode(s.serviceCode)
                .serviceName(s.serviceName)
                .name(s.name)
                .pan(s.pan)
                .gstin(s.gstin)
                .amount(s.amount)
                .notes(doc.getReviewedNotes())
                .build();

        try {
            FilingResult result = strategy.file(req);
            if (result.getOutcome() == FilingResult.Outcome.SUCCESS) {
                s.filingStatus = AutoFilingStatus.FILED;
                s.acknowledgementId = result.getAcknowledgementId();
                s.referenceNumber = result.getReferenceNumber();
                s.serviceMessage = result.getMessage();
                log.info("Filing succeeded for doc {} via {}: ack={}",
                        doc.getId(), s.serviceStrategy, s.acknowledgementId);
            } else {
                s.filingStatus = AutoFilingStatus.FAILED;
                s.filingError = result.getErrorMessage() != null
                        ? result.getErrorMessage() : "Filing rejected by gateway";
                s.serviceMessage = result.getMessage();
                log.info("Filing failed for doc {} via {}: {}",
                        doc.getId(), s.serviceStrategy, s.filingError);
            }
        } catch (RuntimeException ex) {
            s.filingStatus = AutoFilingStatus.FAILED;
            s.filingError = ex.getMessage() != null ? ex.getMessage() : "Filing gateway error";
            log.warn("Filing strategy {} threw for doc {}", s.serviceStrategy, doc.getId(), ex);
        }
        s.filingUpdatedAt = Instant.now();
    }

    private ExtractedDataView buildExtractedView(Document doc, PipelineState s) {
        ExtractedDataView v = new ExtractedDataView();
        v.documentId = doc.getId();
        v.ocrStatus = s.ocrStatus;
        v.verificationStatus = s.verificationStatus;
        v.verifiedAt = s.verifiedAt;
        v.verifiedBy = s.verifiedBy;
        ExtractedFields ef = new ExtractedFields();
        ef.name = s.name;
        ef.pan = s.pan;
        ef.gstin = s.gstin;
        ef.amount = s.amount;
        ef.confidence = s.confidence;
        ef.strategy = s.strategy;
        v.extracted = ef;
        return v;
    }

    // ─── State & DTO view classes ──────────────────────────────────────────

    private static class PipelineState {
        volatile OcrStatus ocrStatus = OcrStatus.PENDING;
        volatile Instant ocrStartedAt;
        volatile Instant ocrCompletedAt;
        volatile String ocrError;

        volatile String name;
        volatile String pan;
        volatile String gstin;
        volatile Double amount;
        volatile Double confidence;
        volatile String rawText;
        volatile String strategy;

        volatile VerificationStatus verificationStatus = VerificationStatus.UNVERIFIED;
        volatile Instant verifiedAt;
        volatile String verifiedBy;

        // Service-specific filing metadata (captured at verify time, used by
        // the strategy factory on tick).
        volatile String serviceCode;
        volatile String serviceName;
        volatile String serviceMessage;
        volatile String serviceStrategy;

        volatile AutoFilingStatus filingStatus = AutoFilingStatus.NOT_STARTED;
        volatile Instant filingStartedAt;
        volatile Instant filingUpdatedAt;
        volatile String acknowledgementId;
        volatile String referenceNumber;
        volatile String filingError;
        volatile Integer filingRetries = 0;
    }

    public static class VerifyRequest {
        public String name;
        public String pan;
        public String gstin;
        public Double amount;
        public String notes;
    }

    public static class OcrStatusView {
        public UUID documentId;
        public OcrStatus status;
        public Integer progress;
        public Instant startedAt;
        public Instant completedAt;
        public String errorMessage;
    }

    public static class ExtractedFields {
        public String name;
        public String pan;
        public String gstin;
        public Double amount;
        public Double confidence;
        public String strategy;
    }

    public static class ExtractedDataView {
        public UUID documentId;
        public OcrStatus ocrStatus;
        public VerificationStatus verificationStatus;
        public ExtractedFields extracted;
        public Instant verifiedAt;
        public String verifiedBy;
    }

    public static class FilingStatusView {
        public UUID documentId;
        public AutoFilingStatus status;
        public String acknowledgementId;
        public String referenceNumber;
        public Instant submittedAt;
        public Instant lastUpdatedAt;
        public String errorMessage;
        public Integer retryCount;

        /** Service metadata so the UI can tailor badges & copy per service. */
        public String serviceCode;
        public String serviceName;
        public String serviceMessage;
    }
}
