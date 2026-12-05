package com.souvik.portfolio_backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.MappedSuperclass;
import java.time.Instant;

/** Only for tables containing both status and published_at with the content lifecycle. */
@MappedSuperclass
public abstract class PublishableEntity extends AuditableEntity {
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ContentStatus status = ContentStatus.DRAFT;

    @Column(name = "published_at")
    private Instant publishedAt;

    public ContentStatus getStatus() { return status; }
    public Instant getPublishedAt() { return publishedAt; }

    /** Call only within an authorized publishing transaction. Snapshot creation is separate. */
    public void publish(Instant publicationTime) {
        if (publicationTime == null || getCreatedAt() == null || publicationTime.isBefore(getCreatedAt())) {
            throw new IllegalArgumentException("Publication time must not precede creation");
        }
        status = ContentStatus.PUBLISHED;
        publishedAt = publicationTime;
    }
    public void archive() { status = ContentStatus.ARCHIVED; }
    public void moveToDraft() { status = ContentStatus.DRAFT; }
}
