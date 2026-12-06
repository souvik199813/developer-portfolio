package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;

/** Administrator-only DTO. */
public record ProjectResponse(
    UUID id,
    Long version,
    Instant createdAt,
    Instant updatedAt,
    ContentStatus status,
    Instant publishedAt,
    UUID profileId,
    String slug,
    String title,
    String category,
    String shortDescription,
    String overview,
    UUID thumbnailId,
    String githubUrl,
    String demoUrl,
    LocalDate startDate,
    LocalDate endDate,
    Boolean featured,
    Integer displayOrder
) {
    public static ProjectResponse from(Project e) {
        return new ProjectResponse(
            e.getId(),
            e.getVersion(),
            e.getCreatedAt(),
            e.getUpdatedAt(),
            e.getStatus(),
            e.getPublishedAt(),
            e.getProfile() == null ? null : e.getProfile().getId(),
            e.getSlug(),
            e.getTitle(),
            e.getCategory(),
            e.getShortDescription(),
            e.getOverview(),
            e.getThumbnail() == null ? null : e.getThumbnail().getId(),
            e.getGithubUrl(),
            e.getDemoUrl(),
            e.getStartDate(),
            e.getEndDate(),
            e.isFeatured(),
            e.getDisplayOrder()
        );
    }
}
