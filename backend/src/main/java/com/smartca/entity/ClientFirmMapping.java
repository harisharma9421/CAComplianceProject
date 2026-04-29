package com.smartca.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "client_firm_mappings",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_client_firm", columnNames = {"client_user_id", "tenant_id"})
        },
        indexes = {
                @Index(name = "idx_cfm_client", columnList = "client_user_id"),
                @Index(name = "idx_cfm_tenant", columnList = "tenant_id"),
                @Index(name = "idx_cfm_active", columnList = "active")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientFirmMapping extends BaseEntity {

    @Id
    @GeneratedValue
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id", columnDefinition = "char(36)", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_user_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_cfm_client"))
    private User clientUser;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_cfm_tenant"))
    private Tenant tenant;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = Boolean.TRUE;

    @Column(name = "linked_at", nullable = false)
    private Instant linkedAt;

    @Column(name = "unlinked_at")
    private Instant unlinkedAt;

    @Column(name = "notes", length = 500)
    private String notes;
}
