package com.souvik.portfolio_backend.service;

import com.souvik.portfolio_backend.exception.*;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.repository.*;
import jakarta.persistence.EntityManager;
import java.net.URI;
import java.time.Instant;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class BusinessSupport {
    private final EntityManager em;
    private final AdminUserRepository users;
    private final AuditLogRepository logs;
    public BusinessSupport(EntityManager em, AdminUserRepository users, AuditLogRepository logs) {
        this.em = em; this.users = users; this.logs = logs;
    }
    // All content writes and publishing use this same transaction-scoped lock.
    // A small, single-portfolio application deliberately serializes these writes.
    public void lock() { em.createNativeQuery("select 1 from pg_advisory_xact_lock(8151601)").getSingleResult(); }
    public void intakeLock() { em.createNativeQuery("select 1 from pg_advisory_xact_lock(8151602)").getSingleResult(); }
    public <E> E reference(Class<E> type, UUID id, boolean required) {
        if (id == null) { if (required) throw new BadRequestException(); return null; }
        E e = em.find(type, id);
        if (e == null) throw new ResourceNotFoundException();
        return e;
    }
    public MediaAsset media(UUID id,boolean required,MediaType... allowed){
        MediaAsset e=reference(MediaAsset.class,id,required);
        if(e!=null&&(e.getStatus()!=MediaStatus.READY||!Arrays.asList(allowed).contains(e.getMediaType())||!("image/png".equals(e.getMimeType())||"image/jpeg".equals(e.getMimeType())||"application/pdf".equals(e.getMimeType()))))throw new BadRequestException();
        return e;
    }
    public AdminUser actor() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) throw new AuthenticationFailedException();
        return users.findById(UUID.fromString(jwt.getSubject())).orElseThrow(ResourceNotFoundException::new);
    }
    public void audit(String action, String type, UUID id) {
        AuditLog log = new AuditLog(); log.setAdminUser(actor()); log.setAction(action);
        log.setEntityType(type); log.setEntityId(id); log.setOutcome(AuditOutcome.SUCCESS);
        log.setOccurredAt(Instant.now()); logs.save(log);
    }
    public static Pageable page(int page, int size, String... properties) {
        if (page < 0 || page > 100000 || size < 1 || size > 100) throw new BadRequestException();
        return PageRequest.of(page, size, Sort.by(properties));
    }
    public static void version(AuditableEntity e, Long expected) {
        if (expected == null || expected < 0) throw new BadRequestException();
        if (!Objects.equals(e.getVersion(), expected)) throw new ConflictException();
    }
    public String text(String s) { return s == null || s.isBlank() ? null : s.strip(); }
    public String email(String s) { s = text(s); return s == null ? null : s.toLowerCase(Locale.ROOT); }
    public String https(String s) {
        s = text(s); if (s == null) return null;
        try {
            URI uri = URI.create(s);
            if (!"https".equals(uri.getScheme()) || uri.getHost() == null || uri.getUserInfo() != null) throw new BadRequestException();
            return s;
        } catch (IllegalArgumentException e) { throw new BadRequestException(); }
    }
    public <T extends Comparable<? super T>> void ordered(T start, T end) {
        if (start != null && end != null && start.compareTo(end) > 0) throw new BadRequestException();
    }
    public <T> T boundedJson(T value) { json(value, 0, new int[]{0}); return value; }
    private void json(Object value, int depth, int[] count) {
        if (depth > 8 || ++count[0] > 2000) throw new BadRequestException();
        if (value instanceof Map<?,?> map) {
            if (map.size() > 100) throw new BadRequestException();
            for (var entry : map.entrySet()) {
                if (!(entry.getKey() instanceof String key) || key.length() > 100) throw new BadRequestException();
                json(entry.getValue(), depth+1, count);
            }
        } else if (value instanceof List<?> list) {
            if (list.size() > 100) throw new BadRequestException();
            for (Object item : list) json(item, depth+1, count);
        } else if (value instanceof String s && s.length() > 2000) throw new BadRequestException();
        else if (value != null && !(value instanceof String || value instanceof Boolean || value instanceof Number)) throw new BadRequestException();
    }
    public static UUID id(UuidEntity e) { return e == null ? null : e.getId(); }
}
