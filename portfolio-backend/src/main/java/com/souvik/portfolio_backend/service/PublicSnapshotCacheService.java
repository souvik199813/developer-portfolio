package com.souvik.portfolio_backend.service;

import com.souvik.portfolio_backend.dto.PortfolioSnapshotResponse;
import com.souvik.portfolio_backend.exception.ResourceNotFoundException;
import com.souvik.portfolio_backend.model.PublishedSnapshot;
import com.souvik.portfolio_backend.repository.PublishedSnapshotRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * Redis caches immutable published payloads, never the current-publication
 * pointer.
 */
@Service
public class PublicSnapshotCacheService {
	private static final Logger log = LoggerFactory.getLogger(PublicSnapshotCacheService.class);
	private static final String PREFIX = "portfolio::public-snapshot:v1:";
	private static final int MAX_PAYLOAD_BYTES = 512 * 1024;
	private static final TypeReference<Map<String, Object>> PAYLOAD_TYPE = new TypeReference<>() {
	};

	private final EntityManager em;
	private final PublishedSnapshotRepository snapshots;
	private final StringRedisTemplate redis;
	// Isolated mapper: plain JSON only, no Java serialization or polymorphic type
	// metadata.
	private final JsonMapper mapper = JsonMapper.builder().build();
	private final boolean enabled;
	private final Duration ttl;

	public PublicSnapshotCacheService(EntityManager em, PublishedSnapshotRepository snapshots,
			StringRedisTemplate redis, @Value("${portfolio.cache.snapshot.enabled:true}") boolean enabled,
			@Value("${portfolio.cache.snapshot.ttl-seconds:300}") long ttlSeconds) {
		if (ttlSeconds < 1 || ttlSeconds > 3600) {
			throw new IllegalArgumentException("portfolio.cache.snapshot.ttl-seconds must be between 1 and 3600");
		}
		this.em = em;
		this.snapshots = snapshots;
		this.redis = redis;
		this.enabled = enabled;
		this.ttl = Duration.ofSeconds(ttlSeconds);
	}

	@Transactional(readOnly = true)
	public PortfolioSnapshotResponse current(UUID profileId) {
		// Always check the authoritative current pointer. Do not cache misses or this
		// query.
		// Selecting scalar columns avoids fetching the large JSONB payload on a cache
		// hit.
		Tuple pointer = em.createQuery("""
				select s.id as id, s.revision as revision, s.schemaVersion as schemaVersion,
				       s.publishedAt as publishedAt
				from PublishedSnapshot s
				where s.profile.id = :profileId and s.isCurrent = true
				""", Tuple.class).setParameter("profileId", profileId).getResultList().stream().findFirst()
				.orElseThrow(ResourceNotFoundException::new);
		UUID snapshotId = pointer.get("id", UUID.class);
		String key = key(profileId, snapshotId);
		CacheLookup lookup = enabled ? read(key) : new CacheLookup(null, false);
		Map<String, Object> payload = lookup.payload();
		if (payload == null) {
			// A snapshot is immutable after publication except for its current flag.
			// The pointer read defines which revision this in-flight request may return.
			PublishedSnapshot snapshot = snapshots.findById(snapshotId).orElseThrow(ResourceNotFoundException::new);
			payload = snapshot.getPayload();
			if (lookup.canWrite())
				write(key, payload);
		}
		return new PortfolioSnapshotResponse(profileId, pointer.get("revision", Long.class),
				pointer.get("schemaVersion", Integer.class), pointer.get("publishedAt", Instant.class), payload);
	}

	private CacheLookup read(String key) {
		try {
			String raw = redis.opsForValue().get(key);
			if (raw == null) {
				log.debug("Public snapshot cache MISS: {}", key);
				return new CacheLookup(null, true);
			}
			if (raw.length() > MAX_PAYLOAD_BYTES || raw.getBytes(StandardCharsets.UTF_8).length > MAX_PAYLOAD_BYTES) {
				log.warn("Public snapshot cache entry exceeds size limit; using PostgreSQL");
				return new CacheLookup(null, true);
			}
			Map<String, Object> payload = mapper.readValue(raw, PAYLOAD_TYPE);
			if (payload == null || !(payload.get("profile") instanceof Map<?, ?>)) {
				log.warn("Invalid public snapshot cache entry; using PostgreSQL");
				return new CacheLookup(null, true);
			}
			log.debug("Public snapshot cache HIT: {}", key);
			return new CacheLookup(payload, false);
		} catch (DataAccessException ex) {
			log.warn("Public snapshot cache read failed ({}); using PostgreSQL", ex.getClass().getSimpleName());
			return new CacheLookup(null, false);
		} catch (JacksonException ex) {
			log.warn("Public snapshot cache JSON is invalid; using PostgreSQL");
			return new CacheLookup(null, true);
		}
	}

	private void write(String key, Map<String, Object> payload) {
		try {
			String json = mapper.writeValueAsString(payload);
			if (json.getBytes(StandardCharsets.UTF_8).length <= MAX_PAYLOAD_BYTES) {
				redis.opsForValue().set(key, json, ttl);
				log.debug("Public snapshot cache STORED: {}", key);
			} else {
				log.debug("Public snapshot exceeds cache size limit; not cached");
			}
		} catch (DataAccessException | JacksonException ex) {
			log.warn("Public snapshot cache write failed ({}); continuing without cache",
					ex.getClass().getSimpleName());
		}
	}

	// Eviction is best-effort cleanup, not an authorization mechanism. A
	// rolled-back
	// publication must never evict its old current entry. Old keys cannot be found
	// by
	// new requests after commit, even if cleanup fails or an in-flight read
	// recreates one.
	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void evict(SnapshotRetired event) {
		if (!enabled)
			return;
		try {
			redis.delete(key(event.profileId(), event.snapshotId()));
			log.debug("Public snapshot cache EVICTED: {}", event.snapshotId());
		} catch (DataAccessException ex) {
			log.warn("Public snapshot cache eviction failed ({}); entry will expire", ex.getClass().getSimpleName());
		}
	}

	private static String key(UUID profileId, UUID snapshotId) {
		return PREFIX + profileId + ":" + snapshotId;
	}

	private record CacheLookup(Map<String, Object> payload, boolean canWrite) {
	}

	public record SnapshotRetired(UUID profileId, UUID snapshotId) {
	}
}
