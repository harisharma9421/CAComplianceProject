package com.smartca.entity;

import com.smartca.enums.RegistrationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "firm_registration_requests",
        indexes = {
                @Index(name = "idx_reg_status", columnList = "status"),
                @Index(name = "idx_reg_email", columnList = "firm_email")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FirmRegistrationRequest extends BaseEntity {

    @Id
    @GeneratedValue
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id", columnDefinition = "char(36)", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "firm_name", nullable = false, length = 200)
    private String firmName;

    @Column(name = "firm_email", nullable = false, length = 150)
    private String firmEmail;

    @Column(name = "firm_phone", length = 20)
    private String firmPhone;

    @Column(name = "admin_full_name", nullable = false, length = 200)
    private String adminFullName;

    @Column(name = "admin_email", nullable = false, length = 150)
    private String adminEmail;

    @Column(name = "admin_password_hash", nullable = false, length = 255)
    private String adminPasswordHash;

    @Column(name = "registration_number", length = 100)
    private String registrationNumber;

    @Column(name = "gst_number", length = 50)
    private String gstNumber;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "state", length = 100)
    private String state;

    @Column(name = "country", length = 100)
    private String country;

    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Column(name = "website", length = 200)
    private String website;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RegistrationStatus status;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "reviewed_by", columnDefinition = "char(36)")
    private UUID reviewedBy;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_tenant_id", foreignKey = @ForeignKey(name = "fk_reg_tenant"))
    private Tenant createdTenant;
}
