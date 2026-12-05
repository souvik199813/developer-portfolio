package com.souvik.portfolio_backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Persistence model for public.website_settings. Expose DTOs, not this entity, from controllers. */
@Entity
@Table(name = "website_settings", schema = "public")
public class WebsiteSettings extends AuditableEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id", nullable = false)
    private Profile profile;

    @Column(name = "tagline", nullable = true, length = 300)
    private String tagline;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "logo_id", nullable = true)
    private MediaAsset logo;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "favicon_id", nullable = true)
    private MediaAsset favicon;

    @Enumerated(EnumType.STRING)
    @Column(name = "default_theme", nullable = false, length = 10)
    private ThemePreference defaultTheme = ThemePreference.SYSTEM;

    @Column(name = "accent_color", nullable = true, length = 7)
    private String accentColor;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "navigation", nullable = false, columnDefinition = "jsonb")
    private List<Map<String, Object>> navigation = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "homepage", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> homepage = new LinkedHashMap<>();

    @Column(name = "contact_email", nullable = true, length = 254)
    private String contactEmail;

    @Column(name = "contact_form_enabled", nullable = false)
    private boolean contactFormEnabled = false;

    @Column(name = "seo_title", nullable = true, length = 250)
    private String seoTitle;

    @Column(name = "meta_description", nullable = true, length = 500)
    private String metaDescription;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "seo_keywords", nullable = false, columnDefinition = "jsonb")
    private List<String> seoKeywords = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "social_image_id", nullable = true)
    private MediaAsset socialImage;

    @Column(name = "remember_sessions", nullable = false)
    private boolean rememberSessions = false;

    @Column(name = "contact_notifications", nullable = false)
    private boolean contactNotifications = false;

    @Column(name = "activity_notifications", nullable = false)
    private boolean activityNotifications = false;

    @Column(name = "publishing_notes", nullable = true, columnDefinition = "text")
    private String publishingNotes;

    @Column(name = "maintenance_mode", nullable = false)
    private boolean maintenanceMode = false;

    public WebsiteSettings() {
    }

    public Profile getProfile() {
        return profile;
    }

    public void setProfile(Profile profile) {
        this.profile = profile;
    }

    public String getTagline() {
        return tagline;
    }

    public void setTagline(String tagline) {
        this.tagline = tagline;
    }

    public MediaAsset getLogo() {
        return logo;
    }

    public void setLogo(MediaAsset logo) {
        this.logo = logo;
    }

    public MediaAsset getFavicon() {
        return favicon;
    }

    public void setFavicon(MediaAsset favicon) {
        this.favicon = favicon;
    }

    public ThemePreference getDefaultTheme() {
        return defaultTheme;
    }

    public void setDefaultTheme(ThemePreference defaultTheme) {
        this.defaultTheme = defaultTheme;
    }

    public String getAccentColor() {
        return accentColor;
    }

    public void setAccentColor(String accentColor) {
        this.accentColor = accentColor;
    }

    public List<Map<String, Object>> getNavigation() {
        return navigation;
    }

    public void setNavigation(List<Map<String, Object>> navigation) {
        this.navigation = navigation;
    }

    public Map<String, Object> getHomepage() {
        return homepage;
    }

    public void setHomepage(Map<String, Object> homepage) {
        this.homepage = homepage;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public boolean isContactFormEnabled() {
        return contactFormEnabled;
    }

    public void setContactFormEnabled(boolean contactFormEnabled) {
        this.contactFormEnabled = contactFormEnabled;
    }

    public String getSeoTitle() {
        return seoTitle;
    }

    public void setSeoTitle(String seoTitle) {
        this.seoTitle = seoTitle;
    }

    public String getMetaDescription() {
        return metaDescription;
    }

    public void setMetaDescription(String metaDescription) {
        this.metaDescription = metaDescription;
    }

    public List<String> getSeoKeywords() {
        return seoKeywords;
    }

    public void setSeoKeywords(List<String> seoKeywords) {
        this.seoKeywords = seoKeywords;
    }

    public MediaAsset getSocialImage() {
        return socialImage;
    }

    public void setSocialImage(MediaAsset socialImage) {
        this.socialImage = socialImage;
    }

    public boolean isRememberSessions() {
        return rememberSessions;
    }

    public void setRememberSessions(boolean rememberSessions) {
        this.rememberSessions = rememberSessions;
    }

    public boolean isContactNotifications() {
        return contactNotifications;
    }

    public void setContactNotifications(boolean contactNotifications) {
        this.contactNotifications = contactNotifications;
    }

    public boolean isActivityNotifications() {
        return activityNotifications;
    }

    public void setActivityNotifications(boolean activityNotifications) {
        this.activityNotifications = activityNotifications;
    }

    public String getPublishingNotes() {
        return publishingNotes;
    }

    public void setPublishingNotes(String publishingNotes) {
        this.publishingNotes = publishingNotes;
    }

    public boolean isMaintenanceMode() {
        return maintenanceMode;
    }

    public void setMaintenanceMode(boolean maintenanceMode) {
        this.maintenanceMode = maintenanceMode;
    }
}
