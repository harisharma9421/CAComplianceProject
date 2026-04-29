package com.smartca.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(
        name = "firm_service_mappings",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_firm_service", columnNames = {"tenant_id", "service_id"})
        },
        indexes = {
                @Index(name = "idx_fsm_tenant", columnList = "tenant_id"),
                @Index(name = "idx_fsm_service", columnList = "service_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FirmServiceMapping extends BaseEntity {

    @Id
    @GeneratedValue
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id", columnDefinition = "char(36)", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_fsm_tenant"))
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_fsm_service"))
    private ServiceMaster service;

    @Column(name = "base_price", precision = 12, scale = 2)
    private BigDecimal basePrice;

    @Column(name = "offered", nullable = false)
    @Builder.Default
    private Boolean offered = Boolean.TRUE;

    @Column(name = "custom_notes", length = 500)
    private String customNotes;
}
