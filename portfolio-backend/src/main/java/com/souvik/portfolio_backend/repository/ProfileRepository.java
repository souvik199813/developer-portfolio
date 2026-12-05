package com.souvik.portfolio_backend.repository;


import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.ContentStatus;
import com.souvik.portfolio_backend.model.Profile;

/** Internal persistence access; public visibility and authorization belong to services. */
public interface ProfileRepository extends JpaRepository<Profile, UUID> {
    Optional<Profile> findBySlug(String slug);

    Optional<Profile> findBySlugAndStatus(String slug, ContentStatus status);
}
