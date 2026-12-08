package com.souvik.portfolio_backend.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.souvik.portfolio_backend.config.JpaAuditingConfig;
import com.souvik.portfolio_backend.config.JwtConfig;
import com.souvik.portfolio_backend.controller.AdminAuditController;
import com.souvik.portfolio_backend.controller.AdminProfileController;
import com.souvik.portfolio_backend.controller.AuthController;
import com.souvik.portfolio_backend.controller.PublicPortfolioController;
import com.souvik.portfolio_backend.dto.ChangePasswordRequest;
import com.souvik.portfolio_backend.exception.GlobalExceptionHandler;
import com.souvik.portfolio_backend.model.AdminRole;
import com.souvik.portfolio_backend.model.AdminStatus;
import com.souvik.portfolio_backend.model.AdminUser;
import com.souvik.portfolio_backend.model.EmailTemplateType;
import com.souvik.portfolio_backend.model.PasswordResetToken;
import com.souvik.portfolio_backend.model.RefreshToken;
import com.souvik.portfolio_backend.repository.AdminUserRepository;
import com.souvik.portfolio_backend.repository.PasswordResetTokenRepository;
import com.souvik.portfolio_backend.repository.RefreshTokenRepository;
import com.souvik.portfolio_backend.service.AuthService;
import com.souvik.portfolio_backend.service.AuditReadService;
import com.souvik.portfolio_backend.service.EmailNotifications;
import com.souvik.portfolio_backend.service.PasswordResetService;
import com.souvik.portfolio_backend.service.ProfileService;
import com.souvik.portfolio_backend.service.PublicSnapshotCacheService;
import com.souvik.portfolio_backend.support.IsolatedTestEnvironment;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.JdbcTemplateAutoConfiguration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockServletContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import tools.jackson.databind.json.JsonMapper;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AuthenticationIT {
    private static final String AUTH = "/api/v1/auth";
    private static final String ADMIN_ROUTE = "/api/v1/admin/profiles";
    private static final String SUPER_ROUTE = "/api/v1/admin/super/audit-logs";
    private static final String PASSWORD = "Synthetic fixture password";
    private static final String REPLACEMENT = "Replacement fixture password";
    private static final String WRONG = "Incorrect fixture password";
    private static final JsonMapper JSON = JsonMapper.builder().build();

    private IsolatedTestEnvironment isolated;
    private ConfigurableApplicationContext persistence;
    private AnnotationConfigWebApplicationContext web;
    private MockMvc mvc;
    private AdminUserRepository users;
    private RefreshTokenRepository tokens;
    private JdbcTemplate jdbc;
    private PasswordEncoder encoder;
    private String fixtureHash;

    @BeforeAll
    void start(@TempDir Path media) {
        isolated = IsolatedTestEnvironment.startAuthentication();
        persistence = isolated.persistenceContext(PersistenceConfiguration.class, media);
        users = persistence.getBean(AdminUserRepository.class);
        tokens = persistence.getBean(RefreshTokenRepository.class);
        jdbc = persistence.getBean(JdbcTemplate.class);
        encoder = persistence.getBean(PasswordEncoder.class);
        fixtureHash = encoder.encode(PASSWORD);
        assertThat(jdbc.queryForObject("select current_database()", String.class)).isEqualTo(isolated.databaseName());

        web = new AnnotationConfigWebApplicationContext();
        web.setEnvironment(persistence.getEnvironment());
        web.setParent(persistence);
        web.setServletContext(new MockServletContext());
        web.register(WebConfiguration.class);
        web.refresh();
        mvc = MockMvcBuilders.webAppContextSetup(web).apply(springSecurity()).build();
    }

    @AfterAll
    void close() {
        try (var environment = isolated; var database = persistence; var servlet = web) {
            // Resources close in dependency order.
        }
    }

    @Test
    void logsInAndStoresOnlyRefreshDigest() throws Exception {
        var user = administrator(AdminRole.ADMIN);
        user.setFailedLoginAttempts(2);
        users.saveAndFlush(user);
        var result = login(user.getEmail().toUpperCase(Locale.ROOT), PASSWORD);
        var session = session(result);
        result.andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.user.id").value(user.getId().toString()))
                .andExpect(jsonPath("$.data.user.role").value("ADMIN"))
                .andExpect(jsonPath("$.data.user.email").value(user.getEmail()));
        var jwt = persistence.getBean(JwtDecoder.class).decode(session.access());
        var stored = stored(session);
        assertThat(stored.getFamilyId().toString()).isEqualTo(jwt.getClaimAsString("sid"));
        assertThat(stored.getTokenHash()).isEqualTo(TokenSecrets.hash(session.refresh()));
        assertThat(stored.getExpiresAt()).isBetween(session.refreshExpiry().minusNanos(1000),
                session.refreshExpiry().plusNanos(1000));
        assertThat(jwt.getExpiresAt().getEpochSecond()).isEqualTo(session.accessExpiry().getEpochSecond());
        assertThat(Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt())).isEqualTo(Duration.ofMinutes(15));
        assertThat(Duration.between(jwt.getIssuedAt(), session.refreshExpiry()).toSeconds()).isEqualTo(604800);
        assertThat(reload(user).getFailedLoginAttempts()).isZero();
        assertThat(reload(user).getLastLoginAt()).isNotNull();
        me(session).andExpect(status().isOk()).andExpect(jsonPath("$.data.id").value(user.getId().toString()));
    }

    @Test
    void rejectsInvalidCredentialsAndBodies() throws Exception {
        var user = administrator(AdminRole.ADMIN);
        denied(login("unknown@example.test", WRONG));
        denied(login(user.getEmail(), WRONG));
        for (var state : List.of(AdminStatus.INACTIVE, AdminStatus.DISABLED)) {
            user = reload(user);
            user.setStatus(state);
            users.saveAndFlush(user);
            denied(login(user.getEmail(), PASSWORD));
        }
        for (var fields : List.of(Map.of("email", user.getEmail()), Map.of("password", PASSWORD),
                Map.of("email", "", "password", ""), Map.of("email", "invalid", "password", PASSWORD))) {
            invalid(body("/login", fields, null));
        }
        mvc.perform(post(AUTH + "/login").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("HTTP_400"));
        mvc.perform(post(AUTH + "/login").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("HTTP_400"));
        mvc.perform(post(AUTH + "/login").contentType(MediaType.TEXT_PLAIN).content("fixture"))
                .andExpect(status().isUnsupportedMediaType()).andExpect(jsonPath("$.code").value("HTTP_415"));
        for (String endpoint : List.of("/refresh", "/logout")) {
            invalid(body(endpoint, Map.of(), null));
            invalid(body(endpoint, Map.of("refreshToken", ""), null));
            invalid(body(endpoint, Map.of("refreshToken", "invalid"), null));
            mvc.perform(post(AUTH + endpoint).contentType(MediaType.APPLICATION_JSON).content("{"))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("HTTP_400"));
            mvc.perform(post(AUTH + endpoint).contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("HTTP_400"));
        }
    }

    @Test
    void locksAccountAndPersistsConcurrentFailures() throws Exception {
        var user = administrator(AdminRole.ADMIN);
        assertThat(concurrently(() -> code(login(user.getEmail(), WRONG)))).containsExactly(401, 401);
        assertThat(reload(user).getFailedLoginAttempts()).isEqualTo(2);
        for (int count = 3; count <= 4; count++) {
            denied(login(user.getEmail(), WRONG));
            assertThat(reload(user).getFailedLoginAttempts()).isEqualTo(count);
            assertThat(reload(user).getLockedUntil()).isNull();
        }
        var before = Instant.now();
        denied(login(user.getEmail(), WRONG));
        var locked = reload(user);
        assertThat(locked.getFailedLoginAttempts()).isEqualTo(5);
        assertThat(locked.getLockedUntil()).isBetween(before.plusSeconds(899), Instant.now().plusSeconds(901));
        denied(login(user.getEmail(), PASSWORD));
        assertThat(reload(user).getFailedLoginAttempts()).isEqualTo(5);
        locked.setLockedUntil(Instant.now().minusSeconds(1));
        users.saveAndFlush(locked);
        session(login(user.getEmail(), PASSWORD));
        assertThat(reload(user).getFailedLoginAttempts()).isZero();
        assertThat(reload(user).getLockedUntil()).isNull();
    }

    @Test
    void rotatesRefreshTokensAndRetainsAbsoluteExpiry() throws Exception {
        var user = administrator(AdminRole.ADMIN);
        var original = session(login(user.getEmail(), PASSWORD));
        var rotated = session(refresh("/refresh", original.refresh()));
        var prior = stored(original);
        var current = stored(rotated);
        assertThat(prior.getRevocationReason()).isEqualTo("ROTATED");
        assertThat(prior.getRevokedAt()).isNotNull();
        assertThat(current.getRevokedAt()).isNull();
        assertThat(current.getFamilyId()).isEqualTo(prior.getFamilyId());
        assertThat(current.getExpiresAt()).isEqualTo(prior.getExpiresAt());
        assertThat(current.getId()).isNotEqualTo(prior.getId());
        me(rotated).andExpect(status().isOk());
        denied(refresh("/refresh", TokenSecrets.generate()));
        var inactive = reload(user);
        inactive.setStatus(AdminStatus.INACTIVE);
        users.saveAndFlush(inactive);
        denied(refresh("/refresh", rotated.refresh()));
        inactive = reload(user);
        inactive.setStatus(AdminStatus.ACTIVE);
        users.saveAndFlush(inactive);
        jdbc.update("""
                update refresh_tokens set created_at = now() - interval '2 days',
                expires_at = now() - interval '1 day' where id = ?
                """, current.getId());
        denied(refresh("/refresh", rotated.refresh()));
        me(rotated).andExpect(status().isUnauthorized());
    }

    @Test
    void revokesFamilyAfterReuseAndConcurrentRotation() throws Exception {
        var user = administrator(AdminRole.ADMIN);
        var original = session(login(user.getEmail(), PASSWORD));
        var rotated = session(refresh("/refresh", original.refresh()));
        denied(refresh("/refresh", original.refresh()));
        assertThat(stored(rotated).getRevocationReason()).isEqualTo("REUSE_DETECTED");
        denied(refresh("/refresh", rotated.refresh()));
        me(original).andExpect(status().isUnauthorized());
        me(rotated).andExpect(status().isUnauthorized());

        var simultaneous = session(login(user.getEmail(), PASSWORD));
        var winner = new AtomicReference<Session>();
        assertThat(concurrently(() -> {
            var response = refresh("/refresh", simultaneous.refresh());
            if (code(response) == 200) {
                winner.set(session(response));
            }
            return code(response);
        }))
                .containsExactlyInAnyOrder(200, 401);
        var family = tokens.findByFamilyId(stored(simultaneous).getFamilyId());
        assertThat(family).extracting(RefreshToken::getRevocationReason)
                .containsExactlyInAnyOrder("ROTATED", "REUSE_DETECTED");
        assertThat(family).allMatch(token -> token.getRevokedAt() != null);
        me(simultaneous).andExpect(status().isUnauthorized());
        assertThat(winner.get()).isNotNull();
        assertThat(stored(winner.get()).getRevocationReason()).isEqualTo("REUSE_DETECTED");
        me(winner.get()).andExpect(status().isUnauthorized());
        denied(refresh("/refresh", winner.get().refresh()));
    }

    @Test
    void logsOutIdempotentlyAndRevokesAccess() throws Exception {
        var user = administrator(AdminRole.ADMIN);
        var session = session(login(user.getEmail(), PASSWORD));
        refresh("/logout", session.refresh()).andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        var revoked = stored(session);
        assertThat(revoked.getRevocationReason()).isEqualTo("LOGOUT");
        refresh("/logout", session.refresh()).andExpect(status().isOk());
        refresh("/logout", TokenSecrets.generate()).andExpect(status().isOk());
        assertThat(stored(session).getRevokedAt()).isEqualTo(revoked.getRevokedAt());
        denied(refresh("/refresh", session.refresh()));
        me(session).andExpect(status().isUnauthorized());
    }

    @Test
    void changesPasswordAndRollsBackOnUnexpectedFailure() throws Exception {
        var user = administrator(AdminRole.ADMIN);
        var session = session(login(user.getEmail(), PASSWORD));
        var second = session(login(user.getEmail(), PASSWORD));
        var reset = new PasswordResetToken();
        reset.setAdminUser(user);
        reset.setTokenHash(TokenSecrets.hash(TokenSecrets.generate()));
        reset.setExpiresAt(Instant.now().plusSeconds(120));
        var resets = persistence.getBean(PasswordResetTokenRepository.class);
        reset = resets.saveAndFlush(reset);
        denied(change(session, WRONG, REPLACEMENT));
        invalid(body("/change-password", Map.of("currentPassword", PASSWORD), session));
        mvc.perform(post(AUTH + "/change-password").header("Authorization", authorization(session))
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("HTTP_400"));
        mvc.perform(post(AUTH + "/change-password").header("Authorization", authorization(session))
                .contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("HTTP_400"));
        mvc.perform(post(AUTH + "/change-password").header("Authorization", authorization(session))
                .contentType(MediaType.TEXT_PLAIN).content("fixture"))
                .andExpect(status().isUnsupportedMediaType()).andExpect(jsonPath("$.code").value("HTTP_415"));
        invalid(change(session, PASSWORD, ""));
        invalid(change(session, PASSWORD, "short"));
        invalid(change(session, PASSWORD, "a".repeat(73)));
        change(session, PASSWORD, "é".repeat(37)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));

        var notifications = persistence.getBean(EmailNotifications.class);
        doThrow(new IllegalStateException("Synthetic notification boundary failure")).when(notifications)
                .afterCommit(eq(EmailTemplateType.PASSWORD_CHANGED), eq(user.getEmail()), anyString(), anyMap(), isNull());
        try {
            var service = persistence.getBean(AuthService.class);
            assertThrows(IllegalStateException.class, () -> service.changePassword(user.getId(),
                    new ChangePasswordRequest(PASSWORD, REPLACEMENT)));
            assertThat(encoder.matches(PASSWORD, reload(user).getPasswordHash())).isTrue();
            assertThat(stored(session).getRevokedAt()).isNull();
            assertThat(resets.findById(reset.getId()).orElseThrow().getRevokedAt()).isNull();
        } finally {
            reset(notifications);
        }

        String boundaryPassword = "é".repeat(36);
        change(session, PASSWORD, boundaryPassword).andExpect(status().isOk());
        assertThat(encoder.matches(boundaryPassword, reload(user).getPasswordHash())).isTrue();
        assertThat(reload(user).getPasswordChangedAt()).isAfter(user.getPasswordChangedAt());
        assertThat(stored(session).getRevocationReason()).isEqualTo("PASSWORD_CHANGED");
        assertThat(stored(second).getRevocationReason()).isEqualTo("PASSWORD_CHANGED");
        assertThat(resets.findById(reset.getId()).orElseThrow().getRevokedAt()).isNotNull();
        verify(notifications).afterCommit(eq(EmailTemplateType.PASSWORD_CHANGED),
                eq(user.getEmail()), anyString(), anyMap(), isNull());
        me(second).andExpect(status().isUnauthorized());
        denied(refresh("/refresh", session.refresh()));
        denied(login(user.getEmail(), PASSWORD));
        session(login(user.getEmail(), boundaryPassword));
    }

    @Test
    void enforcesAuthenticationAndCurrentRole() throws Exception {
        mvc.perform(get("/api/v1/public/portfolio/" + UUID.randomUUID())).andExpect(status().isOk());
        mvc.perform(get(ADMIN_ROUTE)).andExpect(status().isUnauthorized());
        mvc.perform(get(SUPER_ROUTE)).andExpect(status().isUnauthorized());
        mvc.perform(get(AUTH + "/me")).andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", "Bearer"))
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
        body("/change-password", Map.of("currentPassword", PASSWORD, "newPassword", REPLACEMENT), null)
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
        for (String header : List.of("", "Bearer invalid", "Basic fixture")) {
            mvc.perform(get(AUTH + "/me").header("Authorization", header))
                    .andExpect(status().isUnauthorized());
        }
        var admin = administrator(AdminRole.ADMIN);
        var regular = session(login(admin.getEmail(), PASSWORD));
        me(regular).andExpect(status().isOk());
        mvc.perform(get(ADMIN_ROUTE).header("Authorization", authorization(regular))).andExpect(status().isOk());
        var now = Instant.now();
        var expired = persistence.getBean(JwtService.class)
                .issue(admin, stored(regular).getFamilyId(), now.minusSeconds(120), now.minusSeconds(1));
        mvc.perform(get(AUTH + "/me").header("Authorization", "Bearer " + expired.getTokenValue()))
                .andExpect(status().isUnauthorized());
        mvc.perform(get(SUPER_ROUTE).header("Authorization", authorization(regular)))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("FORBIDDEN"));
        var superAdmin = administrator(AdminRole.SUPER_ADMIN);
        var privileged = session(login(superAdmin.getEmail(), PASSWORD));
        mvc.perform(get(ADMIN_ROUTE).header("Authorization", authorization(privileged))).andExpect(status().isOk());
        mvc.perform(get(SUPER_ROUTE).header("Authorization", authorization(privileged))).andExpect(status().isOk());
        superAdmin = reload(superAdmin);
        superAdmin.setRole(AdminRole.ADMIN);
        users.saveAndFlush(superAdmin);
        me(privileged).andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsInvalidJwtFixturesThroughSecurityFilter() throws Exception {
        var user = administrator(AdminRole.ADMIN);
        var valid = session(login(user.getEmail(), PASSWORD));
        var key = persistence.getBean(SecretKey.class);
        me(valid).andExpect(status().isOk());
        var fixtures = new java.util.LinkedHashMap<>(JwtValidationUnitTest.integrityFixtures(valid.access(), key));
        fixtures.putAll(JwtValidationUnitTest.timestampFixtures(valid.access(), key));
        for (var scenario : fixtures.entrySet()) {
            var result = mvc.perform(get(AUTH + "/me").header("Authorization", "Bearer " + scenario.getValue()));
            assertThat(code(result)).as("%s HTTP status", scenario.getKey()).isEqualTo(401);
            result.andExpect(header().string("WWW-Authenticate", "Bearer"))
                    .andExpect(header().string("Cache-Control", "no-store"))
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.code").value("UNAUTHORIZED"))
                    .andExpect(jsonPath("$.message").value("Authentication required."))
                    .andExpect(jsonPath("$.errors").isEmpty());
            String body = result.andReturn().getResponse().getContentAsString();
            assertThat(body.contains(scenario.getValue()) || body.contains(PASSWORD))
                    .as("%s response contains sensitive input", scenario.getKey()).isFalse();
        }
        me(valid).andExpect(status().isOk());
    }

    private AdminUser administrator(AdminRole role) {
        var user = new AdminUser();
        user.setEmail(UUID.randomUUID() + "@example.test");
        user.setFullName("Synthetic administrator");
        user.setPasswordHash(fixtureHash);
        user.setRole(role);
        return users.saveAndFlush(user);
    }

    private AdminUser reload(AdminUser user) {
        return users.findById(user.getId()).orElseThrow();
    }

    private RefreshToken stored(Session session) {
        return tokens.findByTokenHash(TokenSecrets.hash(session.refresh())).orElseThrow();
    }

    private ResultActions login(String email, String password) throws Exception {
        return body("/login", Map.of("email", email, "password", password), null);
    }

    private ResultActions refresh(String path, String refreshToken) throws Exception {
        return body(path, Map.of("refreshToken", refreshToken), null);
    }

    private ResultActions change(Session session, String current, String replacement) throws Exception {
        return body("/change-password", Map.of("currentPassword", current, "newPassword", replacement), session);
    }

    private ResultActions body(String path, Map<String, String> fields, Session session) throws Exception {
        var request = post(AUTH + path).contentType(MediaType.APPLICATION_JSON).content(JSON.writeValueAsBytes(fields));
        if (session != null) {
            request.header("Authorization", authorization(session));
        }
        return mvc.perform(request);
    }

    private ResultActions me(Session session) throws Exception {
        return mvc.perform(get(AUTH + "/me").header("Authorization", authorization(session)));
    }

    private static String authorization(Session session) {
        return "Bearer " + session.access();
    }

    private static Session session(ResultActions result) throws Exception {
        var body = result.andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true))
                .andReturn().getResponse().getContentAsString();
        // Missing fields fail without including the complete response or token values in reports.
        var data = JSON.readTree(body).path("data");
        return new Session(data.path("accessToken").asText(), data.path("refreshToken").asText(),
                Instant.parse(data.path("accessExpiresAt").asText()), Instant.parse(data.path("refreshExpiresAt").asText()));
    }

    private static void denied(ResultActions result) throws Exception {
        result.andExpect(status().isUnauthorized()).andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.message").value("Authentication failed."))
                .andExpect(jsonPath("$.errors").isEmpty());
    }

    private static void invalid(ResultActions result) throws Exception {
        result.andExpect(status().isBadRequest()).andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[0].message").value("Invalid value."));
    }

    private static int code(ResultActions action) {
        return action.andReturn().getResponse().getStatus();
    }

    private static List<Integer> concurrently(Callable<Integer> task) throws Exception {
        var executor = Executors.newFixedThreadPool(2);
        var ready = new CountDownLatch(2);
        var start = new CountDownLatch(1);
        Callable<Integer> request = () -> {
            ready.countDown();
            if (!start.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Concurrent request did not start");
            }
            return task.call();
        };
        try {
            var first = executor.submit(request);
            var second = executor.submit(request);
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            return List.of(first.get(15, TimeUnit.SECONDS), second.get(15, TimeUnit.SECONDS));
        } finally {
            executor.shutdownNow();
        }
    }

    private record Session(String access, String refresh, Instant accessExpiry, Instant refreshExpiry) {
        @Override
        public String toString() { return "Session[REDACTED]"; }
    }

    @Configuration(proxyBeanMethods = false)
    @ImportAutoConfiguration({DataSourceAutoConfiguration.class, JdbcTemplateAutoConfiguration.class,
            HibernateJpaAutoConfiguration.class, FlywayAutoConfiguration.class})
    @Import({JpaAuditingConfig.class, JwtConfig.class, JwtService.class, AuthService.class})
    @EntityScan(basePackageClasses = AdminUser.class)
    @EnableJpaRepositories(basePackageClasses = AdminUserRepository.class)
    @EnableTransactionManagement
    static class PersistenceConfiguration {
        @Bean EmailNotifications notifications() { return mock(EmailNotifications.class); }
    }

    @Configuration(proxyBeanMethods = false)
    @EnableWebMvc
    @Import({SecurityConfig.class, AuthController.class, GlobalExceptionHandler.class,
            AdminAuditController.class, AdminProfileController.class, PublicPortfolioController.class})
    static class WebConfiguration {
        @Bean PasswordResetService recovery() { return mock(PasswordResetService.class); }
        @Bean AuditReadService audit() { return mock(AuditReadService.class); }
        @Bean ProfileService profiles() { return mock(ProfileService.class); }
        @Bean PublicSnapshotCacheService snapshots() { return mock(PublicSnapshotCacheService.class); }
    }
}
