package com.souvik.portfolio_backend.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.Resume;

/** Internal persistence access; public visibility and authorization belong to services. */
public interface ResumeRepository extends JpaRepository<Resume, UUID> {
    List<Resume> findByProfile_Id(UUID profileId);

    Optional<Resume> findByProfile_IdAndIsCurrentTrue(UUID profileId);

    Optional<Resume> findByProfile_IdAndVersionLabel(UUID profileId, String versionLabel);
}
