package com.souvik.portfolio_backend.repository;


import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.ContentStatus;
import com.souvik.portfolio_backend.model.Project;

/** Internal persistence access; public visibility and authorization belong to services. */
public interface ProjectRepository extends JpaRepository<Project, UUID> {
    Optional<Project> findByProfile_IdAndSlug(UUID profileId, String slug);

    Page<Project> findByProfile_IdAndStatusOrderByDisplayOrderAscIdAsc(UUID profileId, ContentStatus status, Pageable pageable);
}
