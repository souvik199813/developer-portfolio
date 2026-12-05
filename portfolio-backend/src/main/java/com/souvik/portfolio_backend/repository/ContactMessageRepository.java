package com.souvik.portfolio_backend.repository;


import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.ContactMessage;
import com.souvik.portfolio_backend.model.ContactMessageStatus;

/** Internal persistence access; public visibility and authorization belong to services. */
public interface ContactMessageRepository extends JpaRepository<ContactMessage, UUID> {
    Page<ContactMessage> findByProfile_IdAndStatusOrderByCreatedAtDescIdAsc(UUID profileId, ContactMessageStatus status, Pageable pageable);
}
