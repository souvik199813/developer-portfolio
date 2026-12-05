package com.souvik.portfolio_backend.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.souvik.portfolio_backend.model.PasswordResetToken;

/**
 * Internal persistence access; public visibility and authorization belong to
 * services.
 */
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, UUID> {
	Optional<PasswordResetToken> findByTokenHash(String tokenHash);

	List<PasswordResetToken> findByAdminUser_IdAndUsedAtIsNullAndRevokedAtIsNull(UUID adminUserId);
}
