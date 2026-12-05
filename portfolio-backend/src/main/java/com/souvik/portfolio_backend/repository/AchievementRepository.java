package com.souvik.portfolio_backend.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.Achievement;
import com.souvik.portfolio_backend.model.ContentStatus;


/** Internal persistence access; public visibility and authorization belong to services. */
public interface AchievementRepository extends JpaRepository<Achievement, UUID> {
    Optional<Achievement> findByProfile_IdAndSlug(UUID profileId, String slug);

    Page<Achievement> findByProfile_IdAndStatusOrderByDisplayOrderAscIdAsc(UUID profileId, ContentStatus status, Pageable pageable);
}
