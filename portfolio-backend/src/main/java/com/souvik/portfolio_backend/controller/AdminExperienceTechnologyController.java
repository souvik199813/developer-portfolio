package com.souvik.portfolio_backend.controller;

import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.service.ExperienceTechnologyService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/experience-technologies")
public class AdminExperienceTechnologyController {
	private final ExperienceTechnologyService service;

	public AdminExperienceTechnologyController(ExperienceTechnologyService service) {
		this.service = service;
	}

	@GetMapping
	public ApiResponse<PageResponse<ExperienceTechnologyResponse>> list(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return ApiResponse.ok("Records retrieved", service.list(page, size));
	}

	@GetMapping("/{id}")
	public ApiResponse<ExperienceTechnologyResponse> get(@PathVariable UUID id) {
		return ApiResponse.ok("Record retrieved", service.get(id));
	}

	@PostMapping
	public ResponseEntity<ApiResponse<ExperienceTechnologyResponse>> create(
			@Valid @RequestBody ExperienceTechnologyRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Created", service.create(request)));
	}

	@PutMapping("/{id}")
	public ApiResponse<ExperienceTechnologyResponse> update(@PathVariable UUID id,
			@Valid @RequestBody ExperienceTechnologyRequest request) {
		return ApiResponse.ok("Updated", service.update(id, request));
	}

	@DeleteMapping("/{id}")
	public ApiResponse<Void> delete(@PathVariable UUID id, @RequestParam long version) {
		service.delete(id, version);
		return ApiResponse.ok("Deleted");
	}
}
