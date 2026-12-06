package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;

/** Administrator-only DTO. */
public record SkillGroupResponse(
    UUID id,
    Long version,
    Instant createdAt,
    Instant updatedAt,
    ContentStatus status,
    Instant publishedAt,
    UUID profileId,
    String slug,
    String name,
    String category,
    String categoryLabel,
    String description,
    Integer displayOrder
) {
    public static SkillGroupResponse from(SkillGroup e) {
        return new SkillGroupResponse(
            e.getId(),
            e.getVersion(),
            e.getCreatedAt(),
            e.getUpdatedAt(),
            e.getStatus(),
            e.getPublishedAt(),
            e.getProfile() == null ? null : e.getProfile().getId(),
            e.getSlug(),
            e.getName(),
            e.getCategory(),
            e.getCategoryLabel(),
            e.getDescription(),
            e.getDisplayOrder()
        );
    }
}
