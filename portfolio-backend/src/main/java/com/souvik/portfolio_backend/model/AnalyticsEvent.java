package com.souvik.portfolio_backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** Persistence model for public.analytics_events. Expose DTOs, not this entity, from controllers. */
@Entity
@Table(name = "analytics_events", schema = "public")
public class AnalyticsEvent extends UuidEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id", nullable = false)
    private Profile profile;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 30)
    private AnalyticsEventType eventType;

    @Column(name = "path", nullable = false, length = 500)
    private String path;

    @Column(name = "resource_id", nullable = true)
    private UUID resourceId;

    @Column(name = "referrer_host", nullable = true, length = 253)
    private String referrerHost;

    @Enumerated(EnumType.STRING)
    @Column(name = "device_type", nullable = true, length = 20)
    private DeviceType deviceType;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    public AnalyticsEvent() {
    }

    @PrePersist
    private void initializeRequiredTimestamps() {
        if (occurredAt == null) {
            occurredAt = Instant.now();
        }
    }

    public Profile getProfile() {
        return profile;
    }

    public void setProfile(Profile profile) {
        this.profile = profile;
    }

    public AnalyticsEventType getEventType() {
        return eventType;
    }

    public void setEventType(AnalyticsEventType eventType) {
        this.eventType = eventType;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public UUID getResourceId() {
        return resourceId;
    }

    public void setResourceId(UUID resourceId) {
        this.resourceId = resourceId;
    }

    public String getReferrerHost() {
        return referrerHost;
    }

    public void setReferrerHost(String referrerHost) {
        this.referrerHost = referrerHost;
    }

    public DeviceType getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(DeviceType deviceType) {
        this.deviceType = deviceType;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(Instant occurredAt) {
        this.occurredAt = occurredAt;
    }
}
