package com.souvik.portfolio_backend.service;
import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.repository.*;
import com.souvik.portfolio_backend.exception.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class AnalyticsService {
    private final AnalyticsEventRepository events; private final AnalyticsDailyRepository daily;
    private final PublishedSnapshotRepository snapshots; private final BusinessSupport support;
    public AnalyticsService(AnalyticsEventRepository events,AnalyticsDailyRepository daily,PublishedSnapshotRepository snapshots,BusinessSupport support) { this.events=events;this.daily=daily;this.snapshots=snapshots;this.support=support; }
    @Transactional public void track(UUID id,AnalyticsTrackRequest r) {
        support.intakeLock(); var snapshot=snapshots.findByProfile_IdAndIsCurrentTrue(id).orElseThrow(ResourceNotFoundException::new);
        Instant now=Instant.now(); LocalDate date=LocalDate.ofInstant(now,ZoneOffset.UTC);
        if(events.countByProfile_IdAndOccurredAtGreaterThanEqualAndOccurredAtLessThan(id,now.minusSeconds(60),now.plusSeconds(1))>=120 || events.countByProfile_IdAndOccurredAtGreaterThanEqualAndOccurredAtLessThan(id,date.atStartOfDay(ZoneOffset.UTC).toInstant(),now.plusSeconds(1))>=10000) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
        AnalyticsEvent e=new AnalyticsEvent(); e.setProfile(snapshot.getProfile());e.setEventType(AnalyticsEventType.PAGE_VIEW);e.setPath(r.path());e.setOccurredAt(now);events.save(e);
        var d=daily.findByProfile_IdAndEventDateAndEventTypeAndPath(id,date,AnalyticsEventType.PAGE_VIEW,r.path()).orElseGet(AnalyticsDaily::new);
        d.setProfile(snapshot.getProfile()); d.setEventDate(date);d.setEventType(AnalyticsEventType.PAGE_VIEW);d.setPath(r.path());d.setEventCount(Math.addExact(d.getEventCount(),1));daily.saveAndFlush(d);
    }
    @Transactional(readOnly=true) public List<AnalyticsDailyResponse> report(UUID id,LocalDate from,LocalDate to) {
        if(from==null || to==null || to.isBefore(from) || ChronoUnit.DAYS.between(from,to)>90) throw new BadRequestException();
        support.reference(Profile.class,id,true);return daily.findByProfile_IdAndEventDateBetweenOrderByEventDateAscIdAsc(id,from,to).stream().map(AnalyticsDailyResponse::from).toList();
    }
}
