package com.souvik.portfolio_backend.repository;

import com.souvik.portfolio_backend.model.RefreshToken;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
	Optional<RefreshToken> findByTokenHash(String tokenHash);

	List<RefreshToken> findByAdminUser_IdAndRevokedAtIsNull(UUID adminUserId);

	List<RefreshToken> findByFamilyId(UUID familyId);

	@Query("select r.adminUser.id from RefreshToken r where r.tokenHash = :hash")
	Optional<UUID> findOwnerId(@Param("hash") String hash);

	boolean existsByAdminUser_IdAndFamilyIdAndRevokedAtIsNullAndExpiresAtAfter(UUID adminUserId, UUID familyId,
			Instant now);
}
