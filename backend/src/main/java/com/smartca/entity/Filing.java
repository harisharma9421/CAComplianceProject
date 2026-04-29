package com.smartca.entity;

import com.smartca.enums.FilingStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
        name = "filings",
        indexes = {
                @Index(name = "idx_filing_tenant", columnList = "tenant_id"),
                @Index(name = "idx_filing_client", columnList = "client_user_id"),
                @Index(name = "idx_filing_status", columnList = "status"),
                @Index(name = "idx_filing_service", columnList = "service_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Filing extends BaseEntity {

    @Id
    @GeneratedValue
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id", columnDefinition = "char(36)", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_filing_tenant"))
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_user_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_filing_client"))
    private User clientUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", foreignKey = @ForeignKey(name = "fk_filing_service"))
    private ServiceMaster service;

    @Column(name = "filing_type", nullable = false, length = 100)
    private String filingType;

    @Column(name = "period", length = 50)
    private String period;

    @Column(name = "financial_year", length = 20)
    private String financialYear;

    @Column(name = "reference_number", length = 100)
    private String referenceNumber;

    @Column(name = "acknowledgement_number", length = 100)
    private String acknowledgementNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private FilingStatus status;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "submitted_at")
    private Instant submittedAt;

    @Column(name = "remarks", length = 1000)
    private String remarks;
}
