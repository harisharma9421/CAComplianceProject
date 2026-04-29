package com.smartca.repository;

import com.smartca.entity.User;
import com.smartca.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    List<User> findByRoleAndActiveTrue(Role role);

    Page<User> findByTenantIdAndRole(UUID tenantId, Role role, Pageable pageable);

    long countByTenantIdAndRole(UUID tenantId, Role role);

    @Query("select u from User u where u.role = :role and u.deleted = false")
    Page<User> findAllByRole(Role role, Pageable pageable);
}
