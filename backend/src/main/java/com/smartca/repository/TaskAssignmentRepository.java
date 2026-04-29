package com.smartca.repository;

import com.smartca.entity.TaskAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TaskAssignmentRepository extends JpaRepository<TaskAssignment, UUID> {

    List<TaskAssignment> findByTaskIdAndActiveTrue(UUID taskId);

    List<TaskAssignment> findByAssigneeIdAndActiveTrue(UUID assigneeId);

    Optional<TaskAssignment> findByTaskIdAndAssigneeId(UUID taskId, UUID assigneeId);
}
