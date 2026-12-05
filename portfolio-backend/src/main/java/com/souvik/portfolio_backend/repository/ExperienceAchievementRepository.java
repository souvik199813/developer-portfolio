package com.souvik.portfolio_backend.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.ExperienceAchievement;

/** Internal persistence access; public visibility and authorization belong to services. */
public interface ExperienceAchievementRepository extends JpaRepository<ExperienceAchievement, UUID> {
    List<ExperienceAchievement> findByExperience_IdOrderByDisplayOrderAscIdAsc(UUID experienceId);
}
