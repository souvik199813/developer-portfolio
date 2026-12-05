package com.souvik.portfolio_backend.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.WebsiteSettings;

/** Internal persistence access; public visibility and authorization belong to services. */
public interface WebsiteSettingsRepository extends JpaRepository<WebsiteSettings, UUID> {
    Optional<WebsiteSettings> findByProfile_Id(UUID profileId);
}
