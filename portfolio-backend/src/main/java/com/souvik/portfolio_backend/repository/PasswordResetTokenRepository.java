package com.souvik.portfolio_backend.repository;

import com.souvik.portfolio_backend.model.PasswordResetToken;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Internal persistence access; public visibility and authorization belong to services. */
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, UUID> {
    @org.springframework.data.jpa.repository.Query("select t.adminUser.id from PasswordResetToken t where t.tokenHash = :hash")
    Optional<UUID> findOwnerId(@org.springframework.data.repository.query.Param("hash") String hash);
    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    List<PasswordResetToken> findByAdminUser_IdAndUsedAtIsNullAndRevokedAtIsNull(UUID adminUserId);
}
