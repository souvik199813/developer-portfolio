package com.souvik.portfolio_backend.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.ProfileLanguage;

/** Internal persistence access; public visibility and authorization belong to services. */
public interface ProfileLanguageRepository extends JpaRepository<ProfileLanguage, UUID> {
    List<ProfileLanguage> findByProfile_IdOrderByDisplayOrderAscIdAsc(UUID profileId);
}
