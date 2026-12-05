package com.souvik.portfolio_backend.repository;


import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.ContentStatus;
import com.souvik.portfolio_backend.model.Skill;

/** Internal persistence access; public visibility and authorization belong to services. */
public interface SkillRepository extends JpaRepository<Skill, UUID> {
    List<Skill> findBySkillGroup_IdOrderByDisplayOrderAscIdAsc(UUID skillGroupId);

    List<Skill> findBySkillGroup_IdAndStatusOrderByDisplayOrderAscIdAsc(UUID skillGroupId, ContentStatus status);
}
