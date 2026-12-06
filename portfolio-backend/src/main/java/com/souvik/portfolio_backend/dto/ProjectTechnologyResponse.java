package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;

/** Administrator-only DTO. */
public record ProjectTechnologyResponse(
    UUID id,
    Long version,
    Instant createdAt,
    Instant updatedAt,
    UUID projectId,
    String technologyName,
    Integer displayOrder
) {
    public static ProjectTechnologyResponse from(ProjectTechnology e) {
        return new ProjectTechnologyResponse(
            e.getId(),
            e.getVersion(),
            e.getCreatedAt(),
            e.getUpdatedAt(),
            e.getProject() == null ? null : e.getProject().getId(),
            e.getTechnologyName(),
            e.getDisplayOrder()
        );
    }
}
