package com.smartca.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/**
 * Individual form field within a ServiceFormTemplate.
 * Defines what data to collect from clients.
 */
@Entity
@Table(
        name = "form_fields",
        indexes = {
                @Index(name = "idx_ff_form", columnList = "form_template_id"),
                @Index(name = "idx_ff_order", columnList = "display_order")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormField extends BaseEntity {

    @Id
    @GeneratedValue
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id", columnDefinition = "char(36)", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "form_template_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ff_form_template"))
    private ServiceFormTemplate formTemplate;

    /** Unique field identifier within form, e.g. "gstin", "sales_amount" */
    @Column(name = "field_key", nullable = false, length = 100)
    private String fieldKey;

    @Column(name = "label", nullable = false, length = 200)
    private String label;

    @Column(name = "placeholder", length = 500)
    private String placeholder;

    @Column(name = "description", length = 1000)
    private String description;

    /** Field type: TEXT, NUMBER, EMAIL, DATE, TEXTAREA, SELECT, CHECKBOX, RADIO, CURRENCY, etc. */
    @Column(name = "field_type", nullable = false, length = 50)
    private String fieldType;

    /** Validation pattern (regex) if applicable */
    @Column(name = "validation_pattern", length = 500)
    private String validationPattern;

    @Column(name = "validation_message", length = 500)
    private String validationMessage;

    /** JSON formatted - options for SELECT, RADIO, CHECKBOX fields */
    @Column(name = "options", columnDefinition = "JSON")
    private String options;

    @Column(name = "required", nullable = false)
    @Builder.Default
    private Boolean required = Boolean.FALSE;

    @Column(name = "display_order", nullable = false)
    @Builder.Default
    private Integer displayOrder = 0;

    /** For conditional display: e.g., "hasGST==true" */
    @Column(name = "visibility_condition", length = 500)
    private String visibilityCondition;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = Boolean.TRUE;
}
