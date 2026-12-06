package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;

/** Administrator-only DTO. */
public record ResumeResponse(
    UUID id,
    Long version,
    Instant createdAt,
    Instant updatedAt,
    ContentStatus status,
    Instant publishedAt,
    boolean isCurrent,
    UUID profileId,
    String title,
    String versionLabel,
    UUID documentId,
    String description
) {
    public static ResumeResponse from(Resume e) {
        return new ResumeResponse(
            e.getId(),
            e.getVersion(),
            e.getCreatedAt(),
            e.getUpdatedAt(),
            e.getStatus(),
            e.getPublishedAt(),
            e.getIsCurrent(),
            e.getProfile() == null ? null : e.getProfile().getId(),
            e.getTitle(),
            e.getVersionLabel(),
            e.getDocument() == null ? null : e.getDocument().getId(),
            e.getDescription()
        );
    }
}
