package com.souvik.portfolio_backend.repository;

import java.time.Instant;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.AnalyticsEvent;

/** Internal persistence access; public visibility and authorization belong to services. */
public interface AnalyticsEventRepository extends JpaRepository<AnalyticsEvent, UUID> {
    long countByProfile_IdAndOccurredAtGreaterThanEqualAndOccurredAtLessThan(UUID profileId, Instant fromInclusive, Instant toExclusive);
}
