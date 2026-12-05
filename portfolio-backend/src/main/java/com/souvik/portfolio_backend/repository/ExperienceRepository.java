package com.souvik.portfolio_backend.repository;


import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.ContentStatus;
import com.souvik.portfolio_backend.model.Experience;

/** Internal persistence access; public visibility and authorization belong to services. */
public interface ExperienceRepository extends JpaRepository<Experience, UUID> {
    Optional<Experience> findByProfile_IdAndSlug(UUID profileId, String slug);

    Page<Experience> findByProfile_IdAndStatusOrderByDisplayOrderAscIdAsc(UUID profileId, ContentStatus status, Pageable pageable);
}
