package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;

/** Administrator-only DTO. */
public record CertificationResponse(
    UUID id,
    Long version,
    Instant createdAt,
    Instant updatedAt,
    ContentStatus status,
    Instant publishedAt,
    UUID profileId,
    String slug,
    String title,
    String issuer,
    LocalDate issuedOn,
    LocalDate expiresOn,
    String completionLabel,
    String credentialId,
    String verificationUrl,
    UUID imageId,
    UUID documentId,
    Boolean featured,
    Integer displayOrder
) {
    public static CertificationResponse from(Certification e) {
        return new CertificationResponse(
            e.getId(),
            e.getVersion(),
            e.getCreatedAt(),
            e.getUpdatedAt(),
            e.getStatus(),
            e.getPublishedAt(),
            e.getProfile() == null ? null : e.getProfile().getId(),
            e.getSlug(),
            e.getTitle(),
            e.getIssuer(),
            e.getIssuedOn(),
            e.getExpiresOn(),
            e.getCompletionLabel(),
            e.getCredentialId(),
            e.getVerificationUrl(),
            e.getImage() == null ? null : e.getImage().getId(),
            e.getDocument() == null ? null : e.getDocument().getId(),
            e.isFeatured(),
            e.getDisplayOrder()
        );
    }
}
