package com.smartca.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/**
 * A required (or optional) document definition attached to a service.
 * Example: "GST Filing" requires "GSTIN Certificate" and "Sales Invoice".
 */
@Entity
@Table(
        name = "service_document_templates",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_sdt_service_code", columnNames = {"service_id", "code"})
        },
        indexes = {
                @Index(name = "idx_sdt_service", columnList = "service_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceDocumentTemplate extends BaseEntity {

    @Id
    @GeneratedValue
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id", columnDefinition = "char(36)", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_sdt_service"))
    private ServiceMaster service;

    /** Stable machine key, e.g. "PAN_CARD" — used by the UI to render icons. */
    @Column(name = "code", nullable = false, length = 60)
    private String code;

    @Column(name = "label", nullable = false, length = 150)
    private String label;

    @Column(name = "description", length = 500)
    private String description;

    /** Comma-separated MIME types or extensions. Null = any accepted. */
    @Column(name = "allowed_types", length = 250)
    private String allowedTypes;

    @Column(name = "required", nullable = false)
    @Builder.Default
    private Boolean required = Boolean.TRUE;

    @Column(name = "display_order", nullable = false)
    @Builder.Default
    private Integer displayOrder = 0;
}
