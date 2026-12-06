package com.souvik.portfolio_backend.controller;

import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.service.AdministratorManagementService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/super/administrators")
public class AdministratorManagementController {
	private final AdministratorManagementService service;

	public AdministratorManagementController(AdministratorManagementService service) {
		this.service = service;
	}

	@GetMapping
	public ApiResponse<PageResponse<AdministratorManagementResponse>> list(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return ApiResponse.ok("Administrators retrieved", service.list(page, size));
	}

	@PostMapping
	public ResponseEntity<ApiResponse<AdministratorManagementResponse>> create(
			@Valid @RequestBody AdministratorCreateRequest r) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.ok("Administrator created", service.create(r)));
	}

	@PatchMapping("/{id}/access")
	public ApiResponse<AdministratorManagementResponse> access(@PathVariable UUID id,
			@Valid @RequestBody AdministratorAccessRequest r) {
		return ApiResponse.ok("Administrator access updated", service.access(id, r));
	}
}
