package com.souvik.portfolio_backend.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.PublishedSnapshot;

/** Internal persistence access; public visibility and authorization belong to services. */
public interface PublishedSnapshotRepository extends JpaRepository<PublishedSnapshot, UUID> {
    Optional<PublishedSnapshot> findByProfile_IdAndIsCurrentTrue(UUID profileId);

    Optional<PublishedSnapshot> findByProfile_IdAndRevision(UUID profileId, long revision);
}
