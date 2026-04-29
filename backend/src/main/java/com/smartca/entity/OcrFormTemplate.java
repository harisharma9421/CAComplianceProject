package com.smartca.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * OCR form template for a document/filing type.
 * Defines which fields to extract via OCR and how to map them.
 * Example: "PAN Card OCR" extracts "PAN_NUMBER", "HOLDER_NAME", "DOB", etc.
 */
@Entity
@Table(
        name = "ocr_form_templates",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_oft_code", columnNames = {"code"})
        },
        indexes = {
                @Index(name = "idx_oft_service", columnList = "service_id"),
                @Index(name = "idx_oft_filing", columnList = "filing_type")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OcrFormTemplate extends BaseEntity {

    @Id
    @GeneratedValue
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id", columnDefinition = "char(36)", updatable = false, nullable = false)
    private UUID id;

    /** Unique identifier for this OCR template, e.g., "PAN_CARD_OCR" */
    @Column(name = "code", nullable = false, unique = true, length = 100)
    private String code;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "description", length = 1000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", foreignKey = @ForeignKey(name = "fk_oft_service"))
    private ServiceMaster service;

    /** Filing type this OCR form targets, e.g., "GST_RETURN", "INCOME_TAX", "REGISTRATION" */
    @Column(name = "filing_type", length = 100)
    private String filingType;

    /** Document type for this OCR, e.g., "PAN_CARD", "AADHAAR", "GST_CERTIFICATE" */
    @Column(name = "document_type", length = 100)
    private String documentType;

    @OneToMany(mappedBy = "ocrTemplate", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<OcrField> fields = new HashSet<>();

    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = Boolean.TRUE;
}
