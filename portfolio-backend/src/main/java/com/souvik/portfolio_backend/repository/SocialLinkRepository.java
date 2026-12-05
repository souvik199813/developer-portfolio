package com.souvik.portfolio_backend.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.SocialLink;

/** Internal persistence access; public visibility and authorization belong to services. */
public interface SocialLinkRepository extends JpaRepository<SocialLink, UUID> {
    List<SocialLink> findByProfile_IdOrderByDisplayOrderAscIdAsc(UUID profileId);
}
