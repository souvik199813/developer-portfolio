package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;

/** Administrator-only DTO. */
public record ProfileLanguageResponse(
    UUID id,
    Long version,
    Instant createdAt,
    Instant updatedAt,
    UUID profileId,
    String languageCode,
    String languageName,
    LanguageProficiency proficiency,
    Integer displayOrder,
    Boolean isVisible
) {
    public static ProfileLanguageResponse from(ProfileLanguage e) {
        return new ProfileLanguageResponse(
            e.getId(),
            e.getVersion(),
            e.getCreatedAt(),
            e.getUpdatedAt(),
            e.getProfile() == null ? null : e.getProfile().getId(),
            e.getLanguageCode(),
            e.getLanguageName(),
            e.getProficiency(),
            e.getDisplayOrder(),
            e.getIsVisible()
        );
    }
}
