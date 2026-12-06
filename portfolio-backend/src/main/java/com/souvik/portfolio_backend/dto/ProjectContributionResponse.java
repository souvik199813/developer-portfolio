package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;

/** Administrator-only DTO. */
public record ProjectContributionResponse(
    UUID id,
    Long version,
    Instant createdAt,
    Instant updatedAt,
    UUID projectId,
    String contribution,
    Integer displayOrder
) {
    public static ProjectContributionResponse from(ProjectContribution e) {
        return new ProjectContributionResponse(
            e.getId(),
            e.getVersion(),
            e.getCreatedAt(),
            e.getUpdatedAt(),
            e.getProject() == null ? null : e.getProject().getId(),
            e.getContribution(),
            e.getDisplayOrder()
        );
    }
}
