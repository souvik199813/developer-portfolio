package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;

/** Administrator-only DTO. */
public record ExperienceResponse(
    UUID id,
    Long version,
    Instant createdAt,
    Instant updatedAt,
    ContentStatus status,
    Instant publishedAt,
    UUID profileId,
    String slug,
    String companyName,
    String jobTitle,
    UUID companyLogoId,
    EmploymentType employmentType,
    String location,
    LocalDate startDate,
    LocalDate endDate,
    Boolean isCurrent,
    String timelineLabel,
    String description,
    Integer displayOrder
) {
    public static ExperienceResponse from(Experience e) {
        return new ExperienceResponse(
            e.getId(),
            e.getVersion(),
            e.getCreatedAt(),
            e.getUpdatedAt(),
            e.getStatus(),
            e.getPublishedAt(),
            e.getProfile() == null ? null : e.getProfile().getId(),
            e.getSlug(),
            e.getCompanyName(),
            e.getJobTitle(),
            e.getCompanyLogo() == null ? null : e.getCompanyLogo().getId(),
            e.getEmploymentType(),
            e.getLocation(),
            e.getStartDate(),
            e.getEndDate(),
            e.getIsCurrent(),
            e.getTimelineLabel(),
            e.getDescription(),
            e.getDisplayOrder()
        );
    }
}
