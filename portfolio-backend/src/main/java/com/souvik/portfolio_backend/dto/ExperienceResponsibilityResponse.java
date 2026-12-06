package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;

/** Administrator-only DTO. */
public record ExperienceResponsibilityResponse(
    UUID id,
    Long version,
    Instant createdAt,
    Instant updatedAt,
    UUID experienceId,
    String responsibility,
    Integer displayOrder
) {
    public static ExperienceResponsibilityResponse from(ExperienceResponsibility e) {
        return new ExperienceResponsibilityResponse(
            e.getId(),
            e.getVersion(),
            e.getCreatedAt(),
            e.getUpdatedAt(),
            e.getExperience() == null ? null : e.getExperience().getId(),
            e.getResponsibility(),
            e.getDisplayOrder()
        );
    }
}
