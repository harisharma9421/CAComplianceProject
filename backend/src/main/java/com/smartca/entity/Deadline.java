package com.smartca.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
        name = "deadlines",
        indexes = {
                @Index(name = "idx_deadline_tenant", columnList = "tenant_id"),
                @Index(name = "idx_deadline_date", columnList = "due_date"),
                @Index(name = "idx_deadline_task", columnList = "task_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Deadline extends BaseEntity {

    @Id
    @GeneratedValue
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id", columnDefinition = "char(36)", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_deadline_tenant"))
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", foreignKey = @ForeignKey(name = "fk_deadline_task"))
    private ComplianceTask task;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_user_id", foreignKey = @ForeignKey(name = "fk_deadline_client"))
    private User clientUser;

    @Column(name = "title", nullable = false, length = 250)
    private String title;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "reminder_days_before", nullable = false)
    @Builder.Default
    private Integer reminderDaysBefore = 3;

    @Column(name = "completed", nullable = false)
    @Builder.Default
    private Boolean completed = Boolean.FALSE;
}
