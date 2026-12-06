package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;

/** Administrator-only DTO. */
public record WebsiteSettingsResponse(
    UUID id,
    Long version,
    Instant createdAt,
    Instant updatedAt,
    UUID profileId,
    String tagline,
    UUID logoId,
    UUID faviconId,
    ThemePreference defaultTheme,
    String accentColor,
    List<Map<String, Object>> navigation,
    Map<String, Object> homepage,
    String contactEmail,
    Boolean contactFormEnabled,
    String seoTitle,
    String metaDescription,
    List<String> seoKeywords,
    UUID socialImageId,
    Boolean rememberSessions,
    Boolean contactNotifications,
    Boolean activityNotifications,
    String publishingNotes,
    Boolean maintenanceMode
) {
    public static WebsiteSettingsResponse from(WebsiteSettings e) {
        return new WebsiteSettingsResponse(
            e.getId(),
            e.getVersion(),
            e.getCreatedAt(),
            e.getUpdatedAt(),
            e.getProfile() == null ? null : e.getProfile().getId(),
            e.getTagline(),
            e.getLogo() == null ? null : e.getLogo().getId(),
            e.getFavicon() == null ? null : e.getFavicon().getId(),
            e.getDefaultTheme(),
            e.getAccentColor(),
            e.getNavigation(),
            e.getHomepage(),
            e.getContactEmail(),
            e.isContactFormEnabled(),
            e.getSeoTitle(),
            e.getMetaDescription(),
            e.getSeoKeywords(),
            e.getSocialImage() == null ? null : e.getSocialImage().getId(),
            e.isRememberSessions(),
            e.isContactNotifications(),
            e.isActivityNotifications(),
            e.getPublishingNotes(),
            e.isMaintenanceMode()
        );
    }
}
