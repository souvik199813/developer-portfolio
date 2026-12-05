//package com.souvik.portfolio_backend.service;
//
//import com.souvik.portfolio_backend.model.*;
//import com.souvik.portfolio_backend.repository.AdminUserRepository;
//import com.souvik.portfolio_backend.security.TokenSecrets;
//import java.time.Instant;
//import java.util.Locale;
//import jakarta.persistence.EntityManager;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//@Service
//public class AdminBootstrapService {
//	private final AdminUserRepository users;
//	private final PasswordEncoder encoder;
//	private final EntityManager entityManager;
//
//	public AdminBootstrapService(AdminUserRepository users, PasswordEncoder encoder, EntityManager entityManager) {
//		this.users = users;
//		this.encoder = encoder;
//		this.entityManager = entityManager;
//	}
//
//	@Transactional
//	public void initialize(String name, String email, String password) {
//		// Serialize initial account creation across instances of this application.
//		entityManager.createNativeQuery("select 1 from pg_advisory_xact_lock(8151501)").getSingleResult();
//		if (users.count() != 0)
//			return; // Never reset an existing account on restart.
//		email = email.strip().toLowerCase(Locale.ROOT);
//		name = name.strip();
//		if (name.isEmpty() || name.length() > 150 || email.length() > 254
//				|| !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+") || password.length() < 15 || password.isBlank()
//				|| !TokenSecrets.validPasswordBytes(password))
//			throw new IllegalStateException("Invalid administrator bootstrap configuration");
//		AdminUser user = new AdminUser();
//		user.setFullName(name);
//		user.setEmail(email);
//		user.setPasswordHash(encoder.encode(password));
//		user.setRole(AdminRole.SUPER_ADMIN);
//		user.setStatus(AdminStatus.ACTIVE);
//		user.setPasswordChangedAt(Instant.now());
//		users.saveAndFlush(user);
//	}
//}
package com.souvik.portfolio_backend.service;

import com.souvik.portfolio_backend.model.AdminRole;
import com.souvik.portfolio_backend.model.AdminStatus;
import com.souvik.portfolio_backend.model.AdminUser;
import com.souvik.portfolio_backend.repository.AdminUserRepository;
import com.souvik.portfolio_backend.security.TokenSecrets;

import java.time.Instant;
import java.util.Locale;

import jakarta.persistence.EntityManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminBootstrapService {

    private static final Logger log =
            LoggerFactory.getLogger(AdminBootstrapService.class);

    private static final int MIN_PASSWORD_LENGTH = 15;
    private static final int MAX_NAME_LENGTH = 150;
    private static final int MAX_EMAIL_LENGTH = 254;

    private static final String EMAIL_REGEX =
            "[^\\s@]+@[^\\s@]+\\.[^\\s@]+";

    private final AdminUserRepository users;
    private final PasswordEncoder encoder;
    private final EntityManager entityManager;

    public AdminBootstrapService(
            AdminUserRepository users,
            PasswordEncoder encoder,
            EntityManager entityManager) {

        this.users = users;
        this.encoder = encoder;
        this.entityManager = entityManager;
    }

    @Transactional
    public void initialize(
            String name,
            String email,
            String password) {

        log.info("Starting administrator bootstrap process");

        // Prevent concurrent administrator creation
        // across multiple application instances.
        entityManager.createNativeQuery(
                "select 1 from pg_advisory_xact_lock(8151501)"
        ).getSingleResult();

        // Never recreate or reset an existing administrator.
        if (users.count() != 0) {
            log.info(
                "Administrator account already exists. Bootstrap skipped."
            );
            return;
        }

        // Normalize administrator details.
        name = name == null ? "" : name.strip();

        email = email == null
                ? ""
                : email.strip().toLowerCase(Locale.ROOT);

        // Validate bootstrap configuration.
        validateConfiguration(name, email, password);

        // Create initial SUPER_ADMIN account.
        AdminUser user = new AdminUser();

        user.setFullName(name);
        user.setEmail(email);
        user.setPasswordHash(encoder.encode(password));
        user.setRole(AdminRole.SUPER_ADMIN);
        user.setStatus(AdminStatus.ACTIVE);
        user.setPasswordChangedAt(Instant.now());

        users.saveAndFlush(user);

        log.info(
            "Initial SUPER_ADMIN account created successfully"
        );
    }

    private void validateConfiguration(
            String name,
            String email,
            String password) {

        // Validate administrator name.
        if (name.isBlank()) {
            throw new IllegalStateException(
                "PORTFOLIO_ADMIN_NAME must not be empty"
            );
        }

        if (name.length() > MAX_NAME_LENGTH) {
            throw new IllegalStateException(
                "PORTFOLIO_ADMIN_NAME must not exceed 150 characters"
            );
        }

        // Validate administrator email.
        if (email.isBlank()) {
            throw new IllegalStateException(
                "PORTFOLIO_ADMIN_EMAIL must not be empty"
            );
        }

        if (email.length() > MAX_EMAIL_LENGTH) {
            throw new IllegalStateException(
                "PORTFOLIO_ADMIN_EMAIL must not exceed 254 characters"
            );
        }

        if (!email.matches(EMAIL_REGEX)) {
            throw new IllegalStateException(
                "PORTFOLIO_ADMIN_EMAIL must be a valid email address"
            );
        }

        // Validate administrator password.
        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                "PORTFOLIO_ADMIN_PASSWORD must not be empty"
            );
        }

        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalStateException(
                "PORTFOLIO_ADMIN_PASSWORD must contain at least 15 characters"
            );
        }

        if (!TokenSecrets.validPasswordBytes(password)) {
            throw new IllegalStateException(
                "PORTFOLIO_ADMIN_PASSWORD must not exceed 72 UTF-8 bytes"
            );
        }

        log.info(
            "Administrator bootstrap configuration validated successfully"
        );
    }
}
