package com.souvik.portfolio_backend.service;

import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.dto.PortfolioSnapshotResponse;
import com.souvik.portfolio_backend.exception.*;
import com.souvik.portfolio_backend.repository.PublishedSnapshotRepository;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PublishingService {
	private final PublishedSnapshotRepository snapshots;
	private final BusinessSupport support;
	private final SnapshotProjection projection;
	private final EntityManager em;
	private final ApplicationEventPublisher events;

	public PublishingService(PublishedSnapshotRepository snapshots, BusinessSupport support,
			SnapshotProjection projection, EntityManager em, ApplicationEventPublisher events) {
		this.snapshots = snapshots;
		this.support = support;
		this.projection = projection;
		this.em = em;
		this.events = events;
	}

	@Transactional
	public PortfolioSnapshotResponse publish(UUID id) {
		support.lock();
		Profile profile = support.reference(Profile.class, id, true);
		if (profile.getStatus() != ContentStatus.PUBLISHED)
			throw new BadRequestException();
		long revision = em
				.createQuery("select coalesce(max(s.revision),0) from PublishedSnapshot s where s.profile.id = :id",
						Long.class)
				.setParameter("id", id).getSingleResult() + 1;
		var payload = projection.build(profile);
		snapshots.findByProfile_IdAndIsCurrentTrue(id).ifPresent(old -> {
			old.setIsCurrent(false);
			snapshots.saveAndFlush(old);
			events.publishEvent(new PublicSnapshotCacheService.SnapshotRetired(id, old.getId()));
		});
		PublishedSnapshot next = new PublishedSnapshot();
		next.setProfile(profile);
		next.setRevision(revision);
		next.setSchemaVersion(1);
		next.setPayload(payload);
		next.setPublishedAt(Instant.now());
		next.setPublishedBy(support.actor());
		next.setIsCurrent(true);
		next = snapshots.saveAndFlush(next);
		support.audit("PUBLISH", "Profile", id);
		return response(next);
	}

	@Transactional
	public void unpublish(UUID id) {
		support.lock();
		support.reference(Profile.class, id, true);
		snapshots.findByProfile_IdAndIsCurrentTrue(id).ifPresent(old -> {
			old.setIsCurrent(false);
			snapshots.saveAndFlush(old);
			events.publishEvent(new PublicSnapshotCacheService.SnapshotRetired(id, old.getId()));
		});
		support.audit("UNPUBLISH", "Profile", id);
	}

	@Transactional(readOnly = true)
	public PortfolioSnapshotResponse current(UUID id) {
		return response(snapshots.findByProfile_IdAndIsCurrentTrue(id).orElseThrow(ResourceNotFoundException::new));
	}

	private PortfolioSnapshotResponse response(PublishedSnapshot s) {
		return new PortfolioSnapshotResponse(s.getProfile().getId(), s.getRevision(), s.getSchemaVersion(),
				s.getPublishedAt(), s.getPayload());
	}
}
