package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.util.*;
import java.time.*;
import jakarta.validation.constraints.*;

/** Full replacement request; version required for updates. */
public record WebsiteSettingsRequest(
    @PositiveOrZero Long version,
    @NotNull UUID profileId,
    @Size(max = 300) String tagline,
    UUID logoId,
    UUID faviconId,
    @NotNull ThemePreference defaultTheme,
    @Size(max = 7) @Pattern(regexp = "#[0-9a-fA-F]{6}") String accentColor,
    @NotNull @Size(max = 100) List<Map<String, Object>> navigation,
    @NotNull @Size(max = 100) Map<String, Object> homepage,
    @Size(max = 254) @Email String contactEmail,
    @NotNull Boolean contactFormEnabled,
    @Size(max = 250) String seoTitle,
    @Size(max = 500) String metaDescription,
    @NotNull @Size(max = 100) List<String> seoKeywords,
    UUID socialImageId,
    @NotNull Boolean rememberSessions,
    @NotNull Boolean contactNotifications,
    @NotNull Boolean activityNotifications,
    @Size(max = 20000) String publishingNotes,
    @NotNull Boolean maintenanceMode
) {}
