package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;

/** Administrator-only DTO. */
public record ProjectMediaResponse(
    UUID id,
    Long version,
    Instant createdAt,
    Instant updatedAt,
    UUID projectId,
    UUID mediaAssetId,
    String caption,
    Integer displayOrder
) {
    public static ProjectMediaResponse from(ProjectMedia e) {
        return new ProjectMediaResponse(
            e.getId(),
            e.getVersion(),
            e.getCreatedAt(),
            e.getUpdatedAt(),
            e.getProject() == null ? null : e.getProject().getId(),
            e.getMediaAsset() == null ? null : e.getMediaAsset().getId(),
            e.getCaption(),
            e.getDisplayOrder()
        );
    }
}
