package com.souvik.portfolio_backend.controller;

import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.service.ResumeSelectionService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/resumes")
public class AdminResumeSelectionController {
	private final ResumeSelectionService service;

	public AdminResumeSelectionController(ResumeSelectionService service) {
		this.service = service;
	}

	@PatchMapping("/{id}/current")
	public ApiResponse<ResumeResponse> select(@PathVariable UUID id, @Valid @RequestBody VersionRequest r) {
		return ApiResponse.ok("Current resume selected", service.select(id, r.version()));
	}
}
