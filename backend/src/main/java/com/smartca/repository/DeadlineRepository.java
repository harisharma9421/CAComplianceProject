package com.smartca.repository;

import com.smartca.entity.Deadline;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DeadlineRepository extends JpaRepository<Deadline, UUID> {

    Page<Deadline> findByTenantId(UUID tenantId, Pageable pageable);

    List<Deadline> findByTenantIdAndDueDateBetween(UUID tenantId, LocalDate from, LocalDate to);

    List<Deadline> findByDueDateAndCompletedFalse(LocalDate dueDate);

    Optional<Deadline> findByIdAndTenantId(UUID id, UUID tenantId);
}
