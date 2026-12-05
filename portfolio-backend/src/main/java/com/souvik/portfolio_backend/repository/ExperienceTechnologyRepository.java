package com.souvik.portfolio_backend.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.ExperienceTechnology;

/** Internal persistence access; public visibility and authorization belong to services. */
public interface ExperienceTechnologyRepository extends JpaRepository<ExperienceTechnology, UUID> {
    List<ExperienceTechnology> findByExperience_IdOrderByDisplayOrderAscIdAsc(UUID experienceId);
}
