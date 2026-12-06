package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;

/** Administrator-only DTO. */
public record ExperienceTechnologyResponse(
    UUID id,
    Long version,
    Instant createdAt,
    Instant updatedAt,
    UUID experienceId,
    String technologyName,
    Integer displayOrder
) {
    public static ExperienceTechnologyResponse from(ExperienceTechnology e) {
        return new ExperienceTechnologyResponse(
            e.getId(),
            e.getVersion(),
            e.getCreatedAt(),
            e.getUpdatedAt(),
            e.getExperience() == null ? null : e.getExperience().getId(),
            e.getTechnologyName(),
            e.getDisplayOrder()
        );
    }
}
