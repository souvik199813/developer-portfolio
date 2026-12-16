package com.souvik.portfolio_backend.controller;

import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.model.MediaPurpose;
import com.souvik.portfolio_backend.service.MediaFileService;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class MediaFileController {
	private final MediaFileService files;

	public MediaFileController(MediaFileService files) {
		this.files = files;
	}

	@PostMapping(value = "/api/v1/admin/media/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ApiResponse<MediaMetadataResponse>> upload(@RequestParam MultipartFile file,
			@RequestParam MediaPurpose purpose, @RequestParam(required = false) String altText) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.ok("Media uploaded", files.upload(file, purpose, altText)));
	}

	@GetMapping("/api/v1/admin/media/{id}/file")
	public ResponseEntity<byte[]> admin(@PathVariable UUID id) {
		return response(files.adminDownload(id));
	}

	@DeleteMapping("/api/v1/admin/media/{id}")
	public ApiResponse<Void> purge(@PathVariable UUID id, @RequestParam Long version) {
		files.purge(id, version);
		return ApiResponse.ok("Archived media deleted");
	}

	@GetMapping("/api/v1/public/portfolio/{profileId}/media/{id}")
	public ResponseEntity<byte[]> publicFile(@PathVariable UUID profileId, @PathVariable UUID id) {
		return response(files.publicDownload(profileId, id, false));
	}

	@GetMapping("/api/v1/public/portfolio/{profileId}/resume/{id}")
	public ResponseEntity<byte[]> resume(@PathVariable UUID profileId, @PathVariable UUID id) {
		return response(files.publicDownload(profileId, id, true));
	}

	private static ResponseEntity<byte[]> response(MediaFileService.Download file) {
		boolean pdf = "application/pdf".equals(file.mime());
		return ResponseEntity.ok().contentType(MediaType.parseMediaType(file.mime())).contentLength(file.bytes().length)
				.cacheControl(CacheControl.noStore()).header("X-Content-Type-Options", "nosniff")
				.header("Content-Security-Policy", "default-src 'none'; sandbox")
				.header(HttpHeaders.CONTENT_DISPOSITION,
						(pdf ? ContentDisposition.attachment() : ContentDisposition.inline())
								.filename(file.filename(), java.nio.charset.StandardCharsets.UTF_8).build().toString())
				.body(file.bytes());
	}
}
