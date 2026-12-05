package com.souvik.portfolio_backend.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.ProjectMedia;

/** Internal persistence access; public visibility and authorization belong to services. */
public interface ProjectMediaRepository extends JpaRepository<ProjectMedia, UUID> {
    List<ProjectMedia> findByProject_IdOrderByDisplayOrderAscIdAsc(UUID projectId);
}
