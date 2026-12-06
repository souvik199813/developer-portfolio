package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;

/** Administrator-only DTO. */
public record BlogPostResponse(
    UUID id,
    Long version,
    Instant createdAt,
    Instant updatedAt,
    ContentStatus status,
    Instant publishedAt,
    UUID profileId,
    String slug,
    String title,
    String category,
    String summary,
    String bodyMarkdown,
    UUID coverImageId,
    String seoTitle,
    String metaDescription,
    Boolean featured,
    Integer displayOrder
) {
    public static BlogPostResponse from(BlogPost e) {
        return new BlogPostResponse(
            e.getId(),
            e.getVersion(),
            e.getCreatedAt(),
            e.getUpdatedAt(),
            e.getStatus(),
            e.getPublishedAt(),
            e.getProfile() == null ? null : e.getProfile().getId(),
            e.getSlug(),
            e.getTitle(),
            e.getCategory(),
            e.getSummary(),
            e.getBodyMarkdown(),
            e.getCoverImage() == null ? null : e.getCoverImage().getId(),
            e.getSeoTitle(),
            e.getMetaDescription(),
            e.isFeatured(),
            e.getDisplayOrder()
        );
    }
}
