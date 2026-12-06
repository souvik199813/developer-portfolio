package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;

/** Administrator-only DTO. */
public record BlogTagResponse(
    UUID id,
    Long version,
    Instant createdAt,
    Instant updatedAt,
    UUID blogPostId,
    String tagName,
    String tagSlug,
    Integer displayOrder
) {
    public static BlogTagResponse from(BlogTag e) {
        return new BlogTagResponse(
            e.getId(),
            e.getVersion(),
            e.getCreatedAt(),
            e.getUpdatedAt(),
            e.getBlogPost() == null ? null : e.getBlogPost().getId(),
            e.getTagName(),
            e.getTagSlug(),
            e.getDisplayOrder()
        );
    }
}
