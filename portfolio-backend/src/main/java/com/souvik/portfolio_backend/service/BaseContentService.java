package com.souvik.portfolio_backend.service;

import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.exception.*;
import java.time.Instant;
import java.util.UUID;
import java.util.function.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Shared transactional workflow. Concrete services explicitly map every
 * writable field.
 */
public abstract class BaseContentService<E extends AuditableEntity, Q, R> implements ContentService<Q, R> {
	protected final JpaRepository<E, UUID> repository;
	protected final BusinessSupport support;
	private final Class<E> type;
	private final Supplier<E> factory;
	private final Function<E, R> response;
	private final Function<Q, Long> requestVersion;

	protected BaseContentService(JpaRepository<E, UUID> repository, BusinessSupport support, Class<E> type,
			Supplier<E> factory, Function<E, R> response, Function<Q, Long> requestVersion) {
		this.repository = repository;
		this.support = support;
		this.type = type;
		this.factory = factory;
		this.response = response;
		this.requestVersion = requestVersion;
	}

	protected abstract void apply(E entity, Q request);

	private E find(UUID id) {
		return repository.findById(id).orElseThrow(ResourceNotFoundException::new);
	}

	@Override
	@Transactional(readOnly = true)
	public PageResponse<R> list(int page, int size) {
		return PageResponse.from(repository.findAll(BusinessSupport.page(page, size, "id")).map(response));
	}

	@Override
	@Transactional(readOnly = true)
	public R get(UUID id) {
		return response.apply(find(id));
	}

	@Override
	@Transactional
	public R create(Q request) {
		support.lock();
		if (requestVersion.apply(request) != null)
			throw new BadRequestException();
		E e = factory.get();
		apply(e, request);
		e = repository.saveAndFlush(e);
		support.audit("CREATE", type.getSimpleName(), e.getId());
		return response.apply(e);
	}

	@Override
	@Transactional
	public R update(UUID id, Q request) {
		support.lock();
		E e = find(id);
		BusinessSupport.version(e, requestVersion.apply(request));
		apply(e, request);
		e = repository.saveAndFlush(e);
		support.audit("UPDATE", type.getSimpleName(), id);
		return response.apply(e);
	}

	@Override
	@Transactional
	public R status(UUID id, ContentStatusRequest request) {
		support.lock();
		E e = find(id);
		BusinessSupport.version(e, request.version());
		if (!(e instanceof PublishableEntity content))
			throw new BadRequestException();
		switch (request.status()) {
		case PUBLISHED -> content.publish(Instant.now());
		case DRAFT -> content.moveToDraft();
		case ARCHIVED -> content.archive();
		}
		if (e instanceof Resume resume && request.status() != ContentStatus.PUBLISHED)
			resume.setIsCurrent(false);
		e = repository.saveAndFlush(e);
		support.audit("STATUS_" + request.status().name(), type.getSimpleName(), id);
		return response.apply(e);
	}

	@Override
	@Transactional
	public void delete(UUID id, long version) {
		support.lock();
		E e = find(id);
		BusinessSupport.version(e, version);
		if (e instanceof Profile)
			throw new BadRequestException();
		repository.delete(e);
		repository.flush();
		support.audit("DELETE", type.getSimpleName(), id);
	}
}
