package com.smartca.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/**
 * An OCR field within an OcrFormTemplate.
 * Defines what data to extract from a document and how to validate it.
 */
@Entity
@Table(
        name = "ocr_fields",
        indexes = {
                @Index(name = "idx_ocr_template", columnList = "ocr_template_id"),
                @Index(name = "idx_ocr_order", columnList = "display_order")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OcrField extends BaseEntity {

    @Id
    @GeneratedValue
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id", columnDefinition = "char(36)", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ocr_template_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ocr_field_template"))
    private OcrFormTemplate ocrTemplate;

    /** Unique field key, e.g., "pan_number", "holder_name", "dob" */
    @Column(name = "field_key", nullable = false, length = 100)
    private String fieldKey;

    @Column(name = "label", nullable = false, length = 200)
    private String label;

    @Column(name = "description", length = 1000)
    private String description;

    /** Data type: STRING, NUMBER, DATE, EMAIL, PHONE, CURRENCY, etc. */
    @Column(name = "data_type", nullable = false, length = 50)
    private String dataType;

    /** Validation pattern (regex) */
    @Column(name = "validation_pattern", length = 500)
    private String validationPattern;

    @Column(name = "validation_message", length = 500)
    private String validationMessage;

    @Column(name = "required", nullable = false)
    @Builder.Default
    private Boolean required = Boolean.TRUE;

    @Column(name = "display_order", nullable = false)
    @Builder.Default
    private Integer displayOrder = 0;

    /** Additional help text for the client about this field */
    @Column(name = "help_text", length = 500)
    private String helpText;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = Boolean.TRUE;
}
