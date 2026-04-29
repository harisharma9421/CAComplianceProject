package com.smartca.repository;

import com.smartca.entity.FirmRegistrationRequest;
import com.smartca.enums.RegistrationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface FirmRegistrationRequestRepository extends JpaRepository<FirmRegistrationRequest, UUID> {

    boolean existsByFirmEmailIgnoreCaseAndStatus(String firmEmail, RegistrationStatus status);

    boolean existsByAdminEmailIgnoreCaseAndStatus(String adminEmail, RegistrationStatus status);

    Page<FirmRegistrationRequest> findByStatus(RegistrationStatus status, Pageable pageable);

    Optional<FirmRegistrationRequest> findByFirmEmailIgnoreCase(String firmEmail);

    long countByStatus(RegistrationStatus status);
}
