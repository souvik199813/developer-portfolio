package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;

/** Administrator-only DTO. */
public record SkillResponse(
    UUID id,
    Long version,
    Instant createdAt,
    Instant updatedAt,
    ContentStatus status,
    Instant publishedAt,
    UUID skillGroupId,
    String name,
    KnowledgeLevel knowledgeLevel,
    String description,
    Boolean featured,
    Integer displayOrder
) {
    public static SkillResponse from(Skill e) {
        return new SkillResponse(
            e.getId(),
            e.getVersion(),
            e.getCreatedAt(),
            e.getUpdatedAt(),
            e.getStatus(),
            e.getPublishedAt(),
            e.getSkillGroup() == null ? null : e.getSkillGroup().getId(),
            e.getName(),
            e.getKnowledgeLevel(),
            e.getDescription(),
            e.isFeatured(),
            e.getDisplayOrder()
        );
    }
}
