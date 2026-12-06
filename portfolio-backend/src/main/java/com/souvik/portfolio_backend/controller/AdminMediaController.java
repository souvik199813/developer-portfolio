package com.souvik.portfolio_backend.controller;

import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.service.MediaMetadataService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/media")
public class AdminMediaController {
	private final MediaMetadataService service;

	public AdminMediaController(MediaMetadataService service) {
		this.service = service;
	}

	@GetMapping
	public ApiResponse<PageResponse<MediaMetadataResponse>> list(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return ApiResponse.ok("Media retrieved", service.list(page, size));
	}

	@GetMapping("/{id}")
	public ApiResponse<MediaMetadataResponse> get(@PathVariable UUID id) {
		return ApiResponse.ok("Media retrieved", service.get(id));
	}

	@PatchMapping("/{id}")
	public ApiResponse<MediaMetadataResponse> update(@PathVariable UUID id,
			@Valid @RequestBody MediaMetadataRequest r) {
		return ApiResponse.ok("Media updated", service.update(id, r));
	}
}
