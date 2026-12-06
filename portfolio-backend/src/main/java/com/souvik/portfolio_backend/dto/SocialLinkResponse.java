package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;

/** Administrator-only DTO. */
public record SocialLinkResponse(
    UUID id,
    Long version,
    Instant createdAt,
    Instant updatedAt,
    UUID profileId,
    String platform,
    String label,
    String url,
    String iconName,
    Integer displayOrder,
    Boolean isVisible
) {
    public static SocialLinkResponse from(SocialLink e) {
        return new SocialLinkResponse(
            e.getId(),
            e.getVersion(),
            e.getCreatedAt(),
            e.getUpdatedAt(),
            e.getProfile() == null ? null : e.getProfile().getId(),
            e.getPlatform(),
            e.getLabel(),
            e.getUrl(),
            e.getIconName(),
            e.getDisplayOrder(),
            e.getIsVisible()
        );
    }
}
