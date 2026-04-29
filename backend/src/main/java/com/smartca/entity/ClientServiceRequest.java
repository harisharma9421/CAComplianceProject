package com.smartca.entity;

import com.smartca.enums.ServiceRequestStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

/**
 * A client's engagement with a firm for a specific service. Anchors the
 * document-submission workflow — the checklist lives here.
 */
@Entity
@Table(
        name = "client_service_requests",
        indexes = {
                @Index(name = "idx_csr_tenant", columnList = "tenant_id"),
                @Index(name = "idx_csr_client", columnList = "client_user_id"),
                @Index(name = "idx_csr_service", columnList = "service_id"),
                @Index(name = "idx_csr_status", columnList = "status")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientServiceRequest extends BaseEntity {

    @Id
    @GeneratedValue
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id", columnDefinition = "char(36)", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_csr_tenant"))
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_user_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_csr_client"))
    private User clientUser;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_csr_service"))
    private ServiceMaster service;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private ServiceRequestStatus status = ServiceRequestStatus.DRAFT;

    @Column(name = "notes", length = 1000)
    private String notes;

    @Column(name = "submitted_at")
    private Instant submittedAt;

    @Column(name = "completed_at")
    private Instant completedAt;
}
