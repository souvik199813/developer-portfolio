package com.souvik.portfolio_backend.service;

import com.souvik.portfolio_backend.dto.MediaMetadataResponse;
import com.souvik.portfolio_backend.exception.*;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.repository.*;
import jakarta.persistence.EntityManager;
import java.security.MessageDigest;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.slf4j.*;

@Service
public class MediaFileService {
	private static final Logger log = LoggerFactory.getLogger(MediaFileService.class);
	private final MediaAssetRepository media;
	private final PublishedSnapshotRepository snapshots;
	private final MediaStorageService storage;
	private final MediaFileValidator validator;
	private final BusinessSupport support;
	private final EntityManager em;

	public MediaFileService(MediaAssetRepository media, PublishedSnapshotRepository snapshots,
			MediaStorageService storage, MediaFileValidator validator, BusinessSupport support, EntityManager em) {
		this.media = media;
		this.snapshots = snapshots;
		this.storage = storage;
		this.validator = validator;
		this.support = support;
		this.em = em;
	}

	public record Download(byte[] bytes, String filename, String mime) {
	}

	@Transactional
	public MediaMetadataResponse upload(MultipartFile file, MediaPurpose purpose, String altText) {
		if (altText != null && altText.length() > 500)
			throw new BadRequestException();
		var v = validator.validate(file, purpose);
		support.lock();
		var actor = support.actor();
		String key = UUID.randomUUID() + switch (v.mime()) {
		case "image/png" -> ".png";
		case "image/jpeg" -> ".jpg";
		default -> ".pdf";
		};
		var provider = storage.provider();
		String namespace = storage.namespace();
		// Compensate a failed database transaction; orphan reconciliation remains
		// necessary after a process crash.
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCompletion(int status) {
				if (status == STATUS_ROLLED_BACK) {
					try {
						storage.delete(provider, namespace, key);
					} catch (RuntimeException e) {
						log.warn("Media rollback cleanup failed for object {}", key);
					}
				}
			}
		});
		storage.store(key, v.bytes(), v.mime());
		MediaAsset e = new MediaAsset();
		e.setOriginalFileName(v.fileName());
		e.setStorageProvider(provider);
		e.setStorageNamespace(namespace);
		e.setStorageKey(key);
		e.setMediaType(v.type());
		e.setMimeType(v.mime());
		e.setFileSizeBytes(v.bytes().length);
		e.setChecksumSha256(hash(v.bytes()));
		e.setWidth(v.width());
		e.setHeight(v.height());
		e.setAltText(support.text(altText));
		e.setUploadedBy(actor);
		e.setVisibility(MediaVisibility.PRIVATE);
		e.setStatus(MediaStatus.READY);
		e = media.saveAndFlush(e);
		support.audit("UPLOAD", "MediaAsset", e.getId());
		return MediaMetadataResponse.from(e);
	}

	@Transactional(readOnly = true)
	public Download adminDownload(UUID id) {
		var e = find(id);
		if (e.getStatus() != MediaStatus.READY)
			throw new ResourceNotFoundException();
		return download(e);
	}

	@Transactional(readOnly = true)
	public Download publicDownload(UUID profile, UUID id, boolean resume) {
		var snap = snapshots.findByProfile_IdAndIsCurrentTrue(profile).orElseThrow(ResourceNotFoundException::new);
		var e = find(id);
		if (e.getStatus() != MediaStatus.READY || e.getVisibility() != MediaVisibility.PUBLIC
				|| !referenced(snap.getPayload(), id.toString(), resume))
			throw new ResourceNotFoundException();
		if (resume && !"application/pdf".equals(e.getMimeType()))
			throw new ResourceNotFoundException();
		return download(e);
	}

	static boolean referenced(Map<String, Object> payload, String id, boolean resume) {
		Map<String, List<String>> fields = resume ? Map.of("resumes", List.of("documentId"))
				: Map.of("profile", List.of("profileImageId", "coverImageId"), "experiences", List.of("companyLogoId"),
						"projects", List.of("thumbnailId"), "project-media", List.of("mediaAssetId"), "certifications",
						List.of("imageId", "documentId"), "achievements", List.of("attachmentId"), "blog-posts",
						List.of("coverImageId"), "resumes", List.of("documentId"), "website-settings",
						List.of("logoId", "faviconId", "socialImageId"));
		for (var entry : fields.entrySet()) {
			Object row = payload.get(entry.getKey());
			if (row instanceof Map<?, ?> m && matches(m, entry.getValue(), id))
				return true;
			if (row instanceof List<?> list)
				for (Object item : list)
					if (item instanceof Map<?, ?> m && matches(m, entry.getValue(), id))
						return true;
		}
		return false;
	}

	private static boolean matches(Map<?, ?> row, List<String> fields, String id) {
		return fields.stream().anyMatch(field -> id.equals(row.get(field)));
	}

	private MediaAsset find(UUID id) {
		return media.findById(id).orElseThrow(ResourceNotFoundException::new);
	}

	private Download download(MediaAsset e) {
		if (!Set.of("image/png", "image/jpeg", "application/pdf").contains(e.getMimeType()))
			throw new ResourceNotFoundException();
		byte[] bytes = storage.read(e.getStorageProvider(), e.getStorageNamespace(), e.getStorageKey());
		if (bytes.length != e.getFileSizeBytes() || !hash(bytes).equals(e.getChecksumSha256()))
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Media integrity verification failed");
		return new Download(bytes, e.getOriginalFileName(), e.getMimeType());
	}

	@Transactional
	public void purge(UUID id, Long version) {
		support.lock();
		var e = find(id);
		BusinessSupport.version(e, version);
		if (e.getStatus() != MediaStatus.ARCHIVED)
			throw new ConflictException();
		// Check current foreign-key references explicitly; archived asset must be
		// detached first.
		String[][] refs = { { "profiles", "profile_image_id" }, { "profiles", "cover_image_id" },
				{ "experiences", "company_logo_id" }, { "projects", "thumbnail_id" },
				{ "project_media", "media_asset_id" }, { "certifications", "image_id" },
				{ "certifications", "document_id" }, { "achievements", "attachment_id" },
				{ "blog_posts", "cover_image_id" }, { "resumes", "document_id" }, { "website_settings", "logo_id" },
				{ "website_settings", "favicon_id" }, { "website_settings", "social_image_id" } };
		for (var ref : refs) {
			Number n = (Number) em
					.createNativeQuery("select count(*) from public." + ref[0] + " where " + ref[1] + "=:id")
					.setParameter("id", id).getSingleResult();
			if (n.longValue() > 0)
				throw new ConflictException();
		}
		// Keep archived metadata on failure. A successful object deletion followed by
		// DB failure is retryable.
		storage.delete(e.getStorageProvider(), e.getStorageNamespace(), e.getStorageKey());
		media.delete(e);
		media.flush();
		support.audit("PURGE", "MediaAsset", id);
	}

	private static String hash(byte[] bytes) {
		try {
			return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
		} catch (java.security.NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
