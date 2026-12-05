package com.souvik.portfolio_backend.repository;


import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.AnalyticsDaily;
import com.souvik.portfolio_backend.model.AnalyticsEventType;

/** Internal persistence access; public visibility and authorization belong to services. */
public interface AnalyticsDailyRepository extends JpaRepository<AnalyticsDaily, UUID> {
    List<AnalyticsDaily> findByProfile_IdAndEventDateBetweenOrderByEventDateAscIdAsc(UUID profileId, LocalDate fromInclusive, LocalDate toInclusive);

    Optional<AnalyticsDaily> findByProfile_IdAndEventDateAndEventTypeAndPath(UUID profileId, LocalDate eventDate, AnalyticsEventType eventType, String path);
}
