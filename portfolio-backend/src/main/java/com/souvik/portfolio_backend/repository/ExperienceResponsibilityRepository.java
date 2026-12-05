package com.souvik.portfolio_backend.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.ExperienceResponsibility;

/** Internal persistence access; public visibility and authorization belong to services. */
public interface ExperienceResponsibilityRepository extends JpaRepository<ExperienceResponsibility, UUID> {
    List<ExperienceResponsibility> findByExperience_IdOrderByDisplayOrderAscIdAsc(UUID experienceId);
}
