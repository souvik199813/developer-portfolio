package com.souvik.portfolio_backend.repository;


import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.ContentStatus;
import com.souvik.portfolio_backend.model.SkillGroup;

/** Internal persistence access; public visibility and authorization belong to services. */
public interface SkillGroupRepository extends JpaRepository<SkillGroup, UUID> {
    Optional<SkillGroup> findByProfile_IdAndSlug(UUID profileId, String slug);

    List<SkillGroup> findByProfile_IdAndStatusOrderByDisplayOrderAscIdAsc(UUID profileId, ContentStatus status);
}
