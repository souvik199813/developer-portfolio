package com.souvik.portfolio_backend.controller;

import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.service.AuthService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
	private final AuthService auth;

	public AuthController(AuthService auth) {
		this.auth = auth;
	}

	@PostMapping("/login")
	public ResponseEntity<ApiResponse<TokenResponse>> login(@Valid @RequestBody LoginRequest request) {
		return response(ApiResponse.ok("Login successful", auth.login(request)));
	}

	@PostMapping("/refresh")
	public ResponseEntity<ApiResponse<TokenResponse>> refresh(@Valid @RequestBody RefreshRequest request) {
		return response(ApiResponse.ok("Tokens refreshed", auth.refresh(request)));
	}

	@PostMapping("/logout")
	public ResponseEntity<ApiResponse<Void>> logout(@Valid @RequestBody RefreshRequest request) {
		auth.logout(request);
		return response(ApiResponse.ok("Logged out"));
	}

	@GetMapping("/me")
	public ResponseEntity<ApiResponse<AdminResponse>> me(@AuthenticationPrincipal Jwt jwt) {
		return response(ApiResponse.ok("Administrator retrieved", auth.me(UUID.fromString(jwt.getSubject()))));
	}

	@PostMapping("/change-password")
	public ResponseEntity<ApiResponse<Void>> changePassword(@AuthenticationPrincipal Jwt jwt,
			@Valid @RequestBody ChangePasswordRequest request) {
		auth.changePassword(UUID.fromString(jwt.getSubject()), request);
		return response(ApiResponse.ok("Password changed. Sign in again."));
	}

	private static <T> ResponseEntity<T> response(T body) {
		return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(body);
	}
}
