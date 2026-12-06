package com.souvik.portfolio_backend.dto;
import com.souvik.portfolio_backend.model.*;
import java.time.LocalDate;
public record AnalyticsDailyResponse(LocalDate eventDate,AnalyticsEventType eventType,String path,long eventCount) {
    public static AnalyticsDailyResponse from(AnalyticsDaily e) { return new AnalyticsDailyResponse(e.getEventDate(),e.getEventType(),e.getPath(),e.getEventCount()); }
}
