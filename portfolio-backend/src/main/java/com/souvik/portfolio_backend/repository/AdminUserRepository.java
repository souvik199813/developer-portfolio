package com.souvik.portfolio_backend.repository;

import com.souvik.portfolio_backend.model.AdminUser;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AdminUserRepository extends JpaRepository<AdminUser, UUID> {
	Optional<AdminUser> findByEmail(String email);

	boolean existsByEmail(String email);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select a from AdminUser a where a.email = :email")
	Optional<AdminUser> lockByEmail(@Param("email") String email);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select a from AdminUser a where a.id = :id")
	Optional<AdminUser> lockById(@Param("id") UUID id);
}
