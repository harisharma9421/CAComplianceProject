package com.smartca.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "task_assignments",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_task_assignee", columnNames = {"task_id", "assignee_user_id"})
        },
        indexes = {
                @Index(name = "idx_ta_task", columnList = "task_id"),
                @Index(name = "idx_ta_assignee", columnList = "assignee_user_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskAssignment extends BaseEntity {

    @Id
    @GeneratedValue
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id", columnDefinition = "char(36)", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "task_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ta_task"))
    private ComplianceTask task;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assignee_user_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ta_assignee"))
    private User assignee;

    @Column(name = "assigned_at", nullable = false)
    private Instant assignedAt;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "assigned_by", columnDefinition = "char(36)")
    private UUID assignedBy;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = Boolean.TRUE;
}
