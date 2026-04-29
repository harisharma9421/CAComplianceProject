package com.smartca.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * A form definition attached to a service.
 * Each service can have a custom form that clients fill out.
 * Example: "GST Filing" form contains fields like "GSTIN", "Sales", "Purchases", etc.
 */
@Entity
@Table(
        name = "service_form_templates",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_sft_service", columnNames = {"service_id"})
        },
        indexes = {
                @Index(name = "idx_sft_service", columnList = "service_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceFormTemplate extends BaseEntity {

    @Id
    @GeneratedValue
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id", columnDefinition = "char(36)", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_sft_service"))
    private ServiceMaster service;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", length = 1000)
    private String description;

    /** Form submission instructions for clients */
    @Column(name = "instructions", columnDefinition = "TEXT")
    private String instructions;

    @OneToMany(mappedBy = "formTemplate", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<FormField> fields = new HashSet<>();

    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = Boolean.TRUE;
}
