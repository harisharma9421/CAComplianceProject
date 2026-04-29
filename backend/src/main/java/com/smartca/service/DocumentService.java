package com.smartca.service;

import com.smartca.dto.request.DocumentUploadRequest;
import com.smartca.dto.response.DocumentResponse;
import com.smartca.entity.Document;
import com.smartca.entity.DocumentVersion;
import com.smartca.entity.ServiceMaster;
import com.smartca.entity.Tenant;
import com.smartca.entity.User;
import com.smartca.enums.AuditAction;
import com.smartca.enums.DocumentStatus;
import com.smartca.enums.NotificationType;
import com.smartca.enums.Role;
import com.smartca.exception.BusinessRuleException;
import com.smartca.exception.ForbiddenException;
import com.smartca.exception.ResourceNotFoundException;
import com.smartca.mapper.DocumentMapper;
import com.smartca.repository.ClientFirmMappingRepository;
import com.smartca.repository.DocumentRepository;
import com.smartca.repository.DocumentVersionRepository;
import com.smartca.repository.ServiceMasterRepository;
import com.smartca.repository.TenantRepository;
import com.smartca.repository.UserRepository;
import com.smartca.security.SecurityUtils;
import com.smartca.util.FileStorageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final DocumentVersionRepository versionRepository;
    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final ServiceMasterRepository serviceRepository;
    private final ClientFirmMappingRepository mappingRepository;
    private final DocumentMapper documentMapper;
    private final FileStorageUtil fileStorageUtil;
    private final ServiceManagementService serviceManagementService;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    @Transactional
    public DocumentResponse upload(UUID clientUserId, DocumentUploadRequest req, MultipartFile file) {
        User client = userRepository.findById(clientUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", clientUserId));
        if (client.getRole() != Role.CLIENT) {
            throw new BusinessRuleException("Uploader must be a client");
        }

        Tenant tenant = tenantRepository.findById(req.getTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant", req.getTenantId()));

        boolean linked = mappingRepository.existsByClientUserIdAndTenantIdAndActiveTrue(
                clientUserId, tenant.getId());
        if (!linked) {
            throw new ForbiddenException("Client is not linked to this firm");
        }

        ServiceMaster service = null;
        if (req.getServiceId() != null) {
            service = serviceRepository.findById(req.getServiceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Service", req.getServiceId()));
            serviceManagementService.validateFirmOffersService(tenant.getId(), service.getId());
        }

        FileStorageUtil.StoredFile stored = fileStorageUtil.store(file, tenant.getId(), client.getId());

        Document doc = Document.builder()
                .tenant(tenant)
                .clientUser(client)
                .service(service)
                .title(req.getTitle())
                .description(req.getDescription())
                .originalFilename(stored.getOriginalFilename())
                .storagePath(stored.getStoragePath())
                .contentType(stored.getContentType())
                .fileSize(stored.getSize())
                .checksum(stored.getChecksum())
                .status(DocumentStatus.UPLOADED)
                .currentVersion(1)
                .build();
        doc = documentRepository.save(doc);

        DocumentVersion v = DocumentVersion.builder()
                .document(doc)
                .versionNumber(1)
                .storagePath(stored.getStoragePath())
                .contentType(stored.getContentType())
                .fileSize(stored.getSize())
                .checksum(stored.getChecksum())
                .uploadedBy(client.getId())
                .changeNotes("Initial upload")
                .build();
        versionRepository.save(v);

        auditLogService.record(AuditAction.UPLOAD, "Document", doc.getId(),
                "Document uploaded: " + doc.getTitle());

        notifyFirmAdmins(tenant, "New document from " + client.getFullName(),
                "Document '" + doc.getTitle() + "' uploaded.", doc.getId());

        log.info("Document uploaded: id={} client={} tenant={}", doc.getId(), client.getId(), tenant.getId());
        return documentMapper.toResponse(doc);
    }

    @Transactional(readOnly = true)
    public Page<DocumentResponse> listForFirm(UUID tenantId, Pageable pageable) {
        return documentRepository.findByTenantId(tenantId, pageable).map(documentMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<DocumentResponse> listForClient(UUID clientUserId, Pageable pageable) {
        return documentRepository.findByClientUserId(clientUserId, pageable).map(documentMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<DocumentResponse> listAll(Pageable pageable) {
        return documentRepository.findAll(pageable).map(documentMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public DocumentResponse getOne(UUID documentId) {
        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document", documentId));
        assertCanRead(doc);
        return documentMapper.toResponse(doc);
    }

    @Transactional
    public DocumentResponse updateStatus(UUID documentId, DocumentStatus status, String notes) {
        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document", documentId));
        assertFirmOwns(doc);
        doc.setStatus(status);
        if (notes != null) {
            doc.setReviewedNotes(notes);
        }
        auditLogService.record(AuditAction.UPDATE, "Document", doc.getId(),
                "Document status changed to " + status);
        return documentMapper.toResponse(doc);
    }

    private void notifyFirmAdmins(Tenant tenant, String title, String message, UUID referenceId) {
        List<User> users = userRepository.findByTenantIdAndRole(tenant.getId(), Role.CA_ADMIN,
                PageRequest.of(0, 50)).getContent();
        for (User u : users) {
            notificationService.push(u, tenant, NotificationType.DOCUMENT_UPLOAD,
                    title, message, referenceId, null);
        }
    }

    private void assertCanRead(Document doc) {
        if (SecurityUtils.isSuperAdmin()) return;
        UUID userId = SecurityUtils.currentUserId();
        UUID tenantId = SecurityUtils.currentTenantId();
        if (SecurityUtils.isClient()) {
            if (!doc.getClientUser().getId().equals(userId)) {
                throw new ForbiddenException("Not allowed");
            }
            return;
        }
        if (SecurityUtils.isFirmUser()) {
            if (tenantId == null || !doc.getTenant().getId().equals(tenantId)) {
                throw new ForbiddenException("Not allowed");
            }
            return;
        }
        throw new ForbiddenException("Not allowed");
    }

    private void assertFirmOwns(Document doc) {
        if (SecurityUtils.isSuperAdmin()) return;
        UUID tenantId = SecurityUtils.currentTenantId();
        if (tenantId == null || !doc.getTenant().getId().equals(tenantId)) {
            throw new ForbiddenException("Not allowed");
        }
    }
}
