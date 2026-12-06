package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;

/** Administrator-only DTO. */
public record AchievementResponse(
    UUID id,
    Long version,
    Instant createdAt,
    Instant updatedAt,
    ContentStatus status,
    Instant publishedAt,
    UUID profileId,
    String slug,
    String title,
    String organization,
    LocalDate achievedOn,
    String description,
    AchievementCategory category,
    UUID attachmentId,
    Boolean featured,
    Integer displayOrder
) {
    public static AchievementResponse from(Achievement e) {
        return new AchievementResponse(
            e.getId(),
            e.getVersion(),
            e.getCreatedAt(),
            e.getUpdatedAt(),
            e.getStatus(),
            e.getPublishedAt(),
            e.getProfile() == null ? null : e.getProfile().getId(),
            e.getSlug(),
            e.getTitle(),
            e.getOrganization(),
            e.getAchievedOn(),
            e.getDescription(),
            e.getCategory(),
            e.getAttachment() == null ? null : e.getAttachment().getId(),
            e.isFeatured(),
            e.getDisplayOrder()
        );
    }
}
