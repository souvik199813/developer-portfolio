package com.souvik.portfolio_backend.controller;

import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.service.ResumeService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/resumes")
public class AdminResumeController {
	private final ResumeService service;

	public AdminResumeController(ResumeService service) {
		this.service = service;
	}

	@GetMapping
	public ApiResponse<PageResponse<ResumeResponse>> list(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return ApiResponse.ok("Records retrieved", service.list(page, size));
	}

	@GetMapping("/{id}")
	public ApiResponse<ResumeResponse> get(@PathVariable UUID id) {
		return ApiResponse.ok("Record retrieved", service.get(id));
	}

	@PostMapping
	public ResponseEntity<ApiResponse<ResumeResponse>> create(@Valid @RequestBody ResumeRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Created", service.create(request)));
	}

	@PutMapping("/{id}")
	public ApiResponse<ResumeResponse> update(@PathVariable UUID id, @Valid @RequestBody ResumeRequest request) {
		return ApiResponse.ok("Updated", service.update(id, request));
	}

	@PatchMapping("/{id}/status")
	public ApiResponse<ResumeResponse> status(@PathVariable UUID id, @Valid @RequestBody ContentStatusRequest request) {
		return ApiResponse.ok("Status updated", service.status(id, request));
	}

	@DeleteMapping("/{id}")
	public ApiResponse<Void> delete(@PathVariable UUID id, @RequestParam long version) {
		service.delete(id, version);
		return ApiResponse.ok("Deleted");
	}
}
