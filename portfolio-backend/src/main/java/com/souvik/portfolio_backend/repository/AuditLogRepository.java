package com.souvik.portfolio_backend.repository;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.AuditLog;

/** Internal persistence access; public visibility and authorization belong to services. */
public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
    Page<AuditLog> findByAdminUser_IdOrderByOccurredAtDescIdAsc(UUID adminUserId, Pageable pageable);
}
