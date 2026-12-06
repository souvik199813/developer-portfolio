package com.souvik.portfolio_backend.controller;

import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.service.ProfileService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/profiles")
public class AdminProfileController {
	private final ProfileService service;

	public AdminProfileController(ProfileService service) {
		this.service = service;
	}

	@GetMapping
	public ApiResponse<PageResponse<ProfileResponse>> list(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return ApiResponse.ok("Records retrieved", service.list(page, size));
	}

	@GetMapping("/{id}")
	public ApiResponse<ProfileResponse> get(@PathVariable UUID id) {
		return ApiResponse.ok("Record retrieved", service.get(id));
	}

	@PostMapping
	public ResponseEntity<ApiResponse<ProfileResponse>> create(@Valid @RequestBody ProfileRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Created", service.create(request)));
	}

	@PutMapping("/{id}")
	public ApiResponse<ProfileResponse> update(@PathVariable UUID id, @Valid @RequestBody ProfileRequest request) {
		return ApiResponse.ok("Updated", service.update(id, request));
	}

	@PatchMapping("/{id}/status")
	public ApiResponse<ProfileResponse> status(@PathVariable UUID id,
			@Valid @RequestBody ContentStatusRequest request) {
		return ApiResponse.ok("Status updated", service.status(id, request));
	}
}
