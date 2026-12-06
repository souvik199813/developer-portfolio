package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;

/** Administrator-only DTO. */
public record EducationResponse(
    UUID id,
    Long version,
    Instant createdAt,
    Instant updatedAt,
    ContentStatus status,
    Instant publishedAt,
    UUID profileId,
    String slug,
    String qualification,
    String institution,
    String specialization,
    String boardOrUniversity,
    Short startYear,
    Short endYear,
    String timelineLabel,
    String grade,
    String location,
    String description,
    Integer displayOrder
) {
    public static EducationResponse from(Education e) {
        return new EducationResponse(
            e.getId(),
            e.getVersion(),
            e.getCreatedAt(),
            e.getUpdatedAt(),
            e.getStatus(),
            e.getPublishedAt(),
            e.getProfile() == null ? null : e.getProfile().getId(),
            e.getSlug(),
            e.getQualification(),
            e.getInstitution(),
            e.getSpecialization(),
            e.getBoardOrUniversity(),
            e.getStartYear(),
            e.getEndYear(),
            e.getTimelineLabel(),
            e.getGrade(),
            e.getLocation(),
            e.getDescription(),
            e.getDisplayOrder()
        );
    }
}
