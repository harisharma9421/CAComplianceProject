package com.smartca.entity;

import com.smartca.enums.FilingStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "filings")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Filing {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "filing_id")
    private UUID filingId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Column(name = "filing_type", nullable = false)
    private String filingType;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private FilingStatus status = FilingStatus.DRAFT;

    @Column(name = "submission_date")
    private LocalDate submissionDate;
}
