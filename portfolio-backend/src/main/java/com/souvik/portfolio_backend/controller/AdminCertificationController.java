package com.souvik.portfolio_backend.controller;

import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.service.CertificationService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/certifications")
public class AdminCertificationController {
	private final CertificationService service;

	public AdminCertificationController(CertificationService service) {
		this.service = service;
	}

	@GetMapping
	public ApiResponse<PageResponse<CertificationResponse>> list(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return ApiResponse.ok("Records retrieved", service.list(page, size));
	}

	@GetMapping("/{id}")
	public ApiResponse<CertificationResponse> get(@PathVariable UUID id) {
		return ApiResponse.ok("Record retrieved", service.get(id));
	}

	@PostMapping
	public ResponseEntity<ApiResponse<CertificationResponse>> create(@Valid @RequestBody CertificationRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Created", service.create(request)));
	}

	@PutMapping("/{id}")
	public ApiResponse<CertificationResponse> update(@PathVariable UUID id,
			@Valid @RequestBody CertificationRequest request) {
		return ApiResponse.ok("Updated", service.update(id, request));
	}

	@PatchMapping("/{id}/status")
	public ApiResponse<CertificationResponse> status(@PathVariable UUID id,
			@Valid @RequestBody ContentStatusRequest request) {
		return ApiResponse.ok("Status updated", service.status(id, request));
	}

	@DeleteMapping("/{id}")
	public ApiResponse<Void> delete(@PathVariable UUID id, @RequestParam long version) {
		service.delete(id, version);
		return ApiResponse.ok("Deleted");
	}
}
