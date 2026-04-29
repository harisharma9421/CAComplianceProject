package com.smartca.service;

import com.smartca.dto.request.CreateServiceRequestDto;
import com.smartca.dto.response.ChecklistItemResponse;
import com.smartca.dto.response.ClientServiceRequestResponse;
import com.smartca.entity.ClientDocumentSubmission;
import com.smartca.entity.ClientServiceRequest;
import com.smartca.entity.Document;
import com.smartca.entity.ServiceDocumentTemplate;
import com.smartca.entity.ServiceMaster;
import com.smartca.entity.Tenant;
import com.smartca.entity.User;
import com.smartca.enums.DocumentStatus;
import com.smartca.enums.Role;
import com.smartca.enums.ServiceRequestStatus;
import com.smartca.exception.BusinessRuleException;
import com.smartca.exception.ForbiddenException;
import com.smartca.exception.ResourceNotFoundException;
import com.smartca.repository.ClientDocumentSubmissionRepository;
import com.smartca.repository.ClientFirmMappingRepository;
import com.smartca.repository.ClientServiceRequestRepository;
import com.smartca.repository.DocumentRepository;
import com.smartca.repository.ServiceDocumentTemplateRepository;
import com.smartca.repository.ServiceMasterRepository;
import com.smartca.repository.TenantRepository;
import com.smartca.repository.UserRepository;
import com.smartca.security.SecurityUtils;
import com.smartca.util.FileStorageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service-driven document workflow. Enforces:
 *  - A request must be created for (client, firm, service) before any upload.
 *  - Uploads are only accepted against a template on the request's service.
 *  - The file MIME type is checked against the template's allowedTypes list.
 *  - A request cannot transition to SUBMITTED until all required templates
 *    have an accepted submission.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ClientServiceRequestService {

    private final ClientServiceRequestRepository requestRepository;
    private final ClientDocumentSubmissionRepository submissionRepository;
    private final ServiceDocumentTemplateRepository templateRepository;
    private final ServiceMasterRepository serviceRepository;
    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final ClientFirmMappingRepository mappingRepository;
    private final DocumentRepository documentRepository;
    private final FileStorageUtil fileStorageUtil;
    private final DocumentPipelineService pipelineService;

    // ─── Create / list ─────────────────────────────────────────────────────

    @Transactional
    public ClientServiceRequestResponse create(UUID clientUserId, CreateServiceRequestDto req) {
        User client = userRepository.findById(clientUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", clientUserId));
        if (client.getRole() != Role.CLIENT) {
            throw new BusinessRuleException("Only clients can create service requests");
        }
        Tenant tenant = tenantRepository.findById(req.getTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", req.getTenantId()));
        boolean linked = mappingRepository.existsByClientUserIdAndTenantIdAndActiveTrue(
                clientUserId, tenant.getId());
        if (!linked) {
            throw new ForbiddenException("Client is not linked to this firm");
        }
        ServiceMaster service = serviceRepository.findById(req.getServiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Service", req.getServiceId()));
        if (!Boolean.TRUE.equals(service.getActive())) {
            throw new BusinessRuleException("Service is inactive");
        }

        // Reuse an in-progress DRAFT if one already exists.
        ClientServiceRequest existing = requestRepository
                .findByClientUserIdAndTenantIdAndServiceIdAndStatus(
                        clientUserId, tenant.getId(), service.getId(), ServiceRequestStatus.DRAFT)
                .orElse(null);
        if (existing != null) {
            return toResponseWithChecklist(existing);
        }

        ClientServiceRequest r = ClientServiceRequest.builder()
                .tenant(tenant)
                .clientUser(client)
                .service(service)
                .status(ServiceRequestStatus.DRAFT)
                .notes(req.getNotes())
                .build();
        r = requestRepository.save(r);
        log.info("Service request created: id={} client={} service={}", r.getId(),
                clientUserId, service.getCode());
        return toResponseWithChecklist(r);
    }

    @Transactional(readOnly = true)
    public ClientServiceRequestResponse get(UUID requestId) {
        ClientServiceRequest r = requireReadable(requestId);
        return toResponseWithChecklist(r);
    }

    @Transactional(readOnly = true)
    public Page<ClientServiceRequestResponse> listForClient(UUID clientUserId, Pageable pageable) {
        return requestRepository.findByClientUserId(clientUserId, pageable)
                .map(this::toResponseSummary);
    }

    @Transactional(readOnly = true)
    public Page<ClientServiceRequestResponse> listForFirm(UUID tenantId,
                                                          ServiceRequestStatus status,
                                                          Pageable pageable) {
        Page<ClientServiceRequest> page = (status == null)
                ? requestRepository.findByTenantId(tenantId, pageable)
                : requestRepository.findByTenantIdAndStatus(tenantId, status, pageable);
        return page.map(this::toResponseSummary);
    }

    @Transactional(readOnly = true)
    public List<ChecklistItemResponse> checklist(UUID requestId) {
        ClientServiceRequest r = requireReadable(requestId);
        return buildChecklist(r);
    }

    // ─── Upload / submit ──────────────────────────────────────────────────

    @Transactional
    public ChecklistItemResponse upload(UUID requestId, UUID templateId, MultipartFile file) {
        ClientServiceRequest r = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceRequest", requestId));
        requireOwnerOrFirm(r);

        if (!SecurityUtils.isClient() && !SecurityUtils.isSuperAdmin()) {
            throw new ForbiddenException("Only the client can upload documents");
        }
        if (r.getStatus() != ServiceRequestStatus.DRAFT
                && r.getStatus() != ServiceRequestStatus.UNDER_REVIEW) {
            throw new BusinessRuleException(
                    "Cannot upload documents to a request in status " + r.getStatus());
        }

        ServiceDocumentTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new ResourceNotFoundException("Template", templateId));
        if (!template.getService().getId().equals(r.getService().getId())) {
            throw new BusinessRuleException("Template does not belong to this request's service");
        }
        validateAllowedType(template, file);

        FileStorageUtil.StoredFile stored = fileStorageUtil.store(
                file, r.getTenant().getId(), r.getClientUser().getId());

        Document doc = Document.builder()
                .tenant(r.getTenant())
                .clientUser(r.getClientUser())
                .service(r.getService())
                .title(template.getLabel())
                .description("Uploaded against template " + template.getCode())
                .originalFilename(stored.getOriginalFilename())
                .storagePath(stored.getStoragePath())
                .contentType(stored.getContentType())
                .fileSize(stored.getSize())
                .checksum(stored.getChecksum())
                .status(DocumentStatus.UPLOADED)
                .currentVersion(1)
                .build();
        final Document saved = documentRepository.save(doc);

        // Kick OCR immediately so it's ready by the time the CA opens the doc.
        pipelineService.onDocumentUploaded(saved);

        ClientDocumentSubmission submission = submissionRepository
                .findByRequestIdAndTemplateId(requestId, templateId)
                .orElseGet(() -> ClientDocumentSubmission.builder()
                        .request(r)
                        .template(template)
                        .document(saved)
                        .build());
        submission.setDocument(saved);
        submissionRepository.save(submission);
        log.info("Submission stored: request={} template={} doc={}",
                requestId, templateId, doc.getId());

        return buildChecklistItem(template, submission);
    }

    @Transactional
    public ClientServiceRequestResponse submit(UUID requestId) {
        ClientServiceRequest r = requireReadable(requestId);
        if (r.getStatus() != ServiceRequestStatus.DRAFT) {
            throw new BusinessRuleException(
                    "Request is already " + r.getStatus().name().toLowerCase());
        }
        List<ServiceDocumentTemplate> templates = templateRepository
                .findByServiceIdOrderByDisplayOrderAsc(r.getService().getId());
        Map<UUID, ClientDocumentSubmission> submitted = submissionRepository
                .findByRequestId(r.getId()).stream()
                .collect(Collectors.toMap(cds -> cds.getTemplate().getId(), s -> s));

        List<String> missing = templates.stream()
                .filter(t -> Boolean.TRUE.equals(t.getRequired()))
                .filter(t -> !submitted.containsKey(t.getId()))
                .map(ServiceDocumentTemplate::getLabel)
                .toList();
        if (!missing.isEmpty()) {
            throw new BusinessRuleException("Missing required documents: " + String.join(", ", missing));
        }

        r.setStatus(ServiceRequestStatus.SUBMITTED);
        r.setSubmittedAt(Instant.now());
        requestRepository.save(r);
        log.info("Service request submitted: id={}", r.getId());
        return toResponseWithChecklist(r);
    }

    // ─── Internals ─────────────────────────────────────────────────────────

    private void validateAllowedType(ServiceDocumentTemplate template, MultipartFile file) {
        String allowed = template.getAllowedTypes();
        if (allowed == null || allowed.isBlank()) return;
        String[] tokens = Arrays.stream(allowed.split(","))
                .map(String::trim).filter(s -> !s.isBlank())
                .toArray(String[]::new);
        String mime = file.getContentType() == null ? "" : file.getContentType().toLowerCase();
        String filename = file.getOriginalFilename() == null
                ? "" : file.getOriginalFilename().toLowerCase();
        for (String t : tokens) {
            String tl = t.toLowerCase();
            if (tl.startsWith(".") && filename.endsWith(tl)) return;
            if (tl.contains("/") && mime.equals(tl)) return;
            if (tl.endsWith("/*") && mime.startsWith(tl.substring(0, tl.length() - 1))) return;
            if (!tl.contains("/") && !tl.startsWith(".") && mime.contains(tl)) return;
        }
        throw new BusinessRuleException(
                "File type not allowed for " + template.getLabel() + ". Allowed: " + allowed);
    }

    private ClientServiceRequest requireReadable(UUID requestId) {
        ClientServiceRequest r = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceRequest", requestId));
        requireOwnerOrFirm(r);
        return r;
    }

    private void requireOwnerOrFirm(ClientServiceRequest r) {
        if (SecurityUtils.isSuperAdmin()) return;
        UUID userId = SecurityUtils.currentUserId();
        UUID tenantId = SecurityUtils.currentTenantId();
        if (SecurityUtils.isClient()) {
            if (!r.getClientUser().getId().equals(userId)) {
                throw new ForbiddenException("Not allowed");
            }
            return;
        }
        if (SecurityUtils.isFirmUser()) {
            if (tenantId == null || !r.getTenant().getId().equals(tenantId)) {
                throw new ForbiddenException("Not allowed");
            }
            return;
        }
        throw new ForbiddenException("Not allowed");
    }

    private ClientServiceRequestResponse toResponseSummary(ClientServiceRequest r) {
        List<ServiceDocumentTemplate> templates = templateRepository
                .findByServiceIdOrderByDisplayOrderAsc(r.getService().getId());
        int totalRequired = (int) templates.stream().filter(t -> Boolean.TRUE.equals(t.getRequired())).count();
        long submitted = submissionRepository.countByRequestId(r.getId());
        return baseResponse(r)
                .totalRequired(totalRequired)
                .completedRequired((int) Math.min(totalRequired, submitted))
                .build();
    }

    private ClientServiceRequestResponse toResponseWithChecklist(ClientServiceRequest r) {
        List<ChecklistItemResponse> items = buildChecklist(r);
        int totalRequired = (int) items.stream().filter(i -> Boolean.TRUE.equals(i.getRequired())).count();
        int completedRequired = (int) items.stream()
                .filter(i -> Boolean.TRUE.equals(i.getRequired()) && i.isSubmitted())
                .count();
        return baseResponse(r)
                .items(items)
                .totalRequired(totalRequired)
                .completedRequired(completedRequired)
                .build();
    }

    private ClientServiceRequestResponse.ClientServiceRequestResponseBuilder baseResponse(
            ClientServiceRequest r) {
        return ClientServiceRequestResponse.builder()
                .id(r.getId())
                .tenantId(r.getTenant().getId())
                .tenantName(r.getTenant().getFirmName())
                .clientUserId(r.getClientUser().getId())
                .clientName(r.getClientUser().getFullName())
                .serviceId(r.getService().getId())
                .serviceCode(r.getService().getCode())
                .serviceName(r.getService().getName())
                .status(r.getStatus())
                .notes(r.getNotes())
                .submittedAt(r.getSubmittedAt())
                .completedAt(r.getCompletedAt())
                .createdAt(r.getCreatedAt());
    }

    private List<ChecklistItemResponse> buildChecklist(ClientServiceRequest r) {
        List<ServiceDocumentTemplate> templates = templateRepository
                .findByServiceIdOrderByDisplayOrderAsc(r.getService().getId());
        Map<UUID, ClientDocumentSubmission> subs = new HashMap<>();
        for (ClientDocumentSubmission s : submissionRepository.findByRequestId(r.getId())) {
            subs.put(s.getTemplate().getId(), s);
        }
        return templates.stream()
                .map(t -> buildChecklistItem(t, subs.get(t.getId())))
                .toList();
    }

    private ChecklistItemResponse buildChecklistItem(ServiceDocumentTemplate t,
                                                     ClientDocumentSubmission submission) {
        ChecklistItemResponse.ChecklistItemResponseBuilder b = ChecklistItemResponse.builder()
                .templateId(t.getId())
                .code(t.getCode())
                .label(t.getLabel())
                .description(t.getDescription())
                .allowedTypes(t.getAllowedTypes())
                .required(t.getRequired())
                .displayOrder(t.getDisplayOrder())
                .submitted(submission != null);
        if (submission != null) {
            Document d = submission.getDocument();
            b.documentId(d.getId())
                    .documentTitle(d.getTitle())
                    .originalFilename(d.getOriginalFilename())
                    .fileSize(d.getFileSize())
                    .uploadedAt(d.getUpdatedAt())
                    .ocrStatus(d.getStatus() != null ? d.getStatus().name() : null);
        }
        return b.build();
    }
}
