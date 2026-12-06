package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;

/** Administrator-only DTO. */
public record ExperienceAchievementResponse(
    UUID id,
    Long version,
    Instant createdAt,
    Instant updatedAt,
    UUID experienceId,
    String achievement,
    Integer displayOrder
) {
    public static ExperienceAchievementResponse from(ExperienceAchievement e) {
        return new ExperienceAchievementResponse(
            e.getId(),
            e.getVersion(),
            e.getCreatedAt(),
            e.getUpdatedAt(),
            e.getExperience() == null ? null : e.getExperience().getId(),
            e.getAchievement(),
            e.getDisplayOrder()
        );
    }
}
