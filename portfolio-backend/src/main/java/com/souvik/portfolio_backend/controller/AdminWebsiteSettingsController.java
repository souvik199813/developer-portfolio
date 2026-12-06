package com.souvik.portfolio_backend.controller;

import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.service.WebsiteSettingsService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/website-settings")
public class AdminWebsiteSettingsController {
	private final WebsiteSettingsService service;

	public AdminWebsiteSettingsController(WebsiteSettingsService service) {
		this.service = service;
	}

	@GetMapping
	public ApiResponse<PageResponse<WebsiteSettingsResponse>> list(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return ApiResponse.ok("Records retrieved", service.list(page, size));
	}

	@GetMapping("/{id}")
	public ApiResponse<WebsiteSettingsResponse> get(@PathVariable UUID id) {
		return ApiResponse.ok("Record retrieved", service.get(id));
	}

	@PostMapping
	public ResponseEntity<ApiResponse<WebsiteSettingsResponse>> create(
			@Valid @RequestBody WebsiteSettingsRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Created", service.create(request)));
	}

	@PutMapping("/{id}")
	public ApiResponse<WebsiteSettingsResponse> update(@PathVariable UUID id,
			@Valid @RequestBody WebsiteSettingsRequest request) {
		return ApiResponse.ok("Updated", service.update(id, request));
	}

	@DeleteMapping("/{id}")
	public ApiResponse<Void> delete(@PathVariable UUID id, @RequestParam long version) {
		service.delete(id, version);
		return ApiResponse.ok("Deleted");
	}
}
