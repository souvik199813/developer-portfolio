package com.souvik.portfolio_backend.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.ProjectContribution;

/** Internal persistence access; public visibility and authorization belong to services. */
public interface ProjectContributionRepository extends JpaRepository<ProjectContribution, UUID> {
    List<ProjectContribution> findByProject_IdOrderByDisplayOrderAscIdAsc(UUID projectId);
}
