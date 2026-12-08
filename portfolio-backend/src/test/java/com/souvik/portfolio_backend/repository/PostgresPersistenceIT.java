package com.souvik.portfolio_backend.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.souvik.portfolio_backend.config.JpaAuditingConfig;
import com.souvik.portfolio_backend.model.ContentStatus;
import com.souvik.portfolio_backend.model.LanguageProficiency;
import com.souvik.portfolio_backend.model.Profile;
import com.souvik.portfolio_backend.model.ProfileLanguage;
import com.souvik.portfolio_backend.model.PublishedSnapshot;
import com.souvik.portfolio_backend.support.IsolatedTestEnvironment;
import jakarta.persistence.EntityManagerFactory;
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
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PostgresPersistenceIT {
    private static final LocalDate START_DATE = LocalDate.of(2020, 2, 29);
    private IsolatedTestEnvironment isolated;
    private ConfigurableApplicationContext context;
    private ProfileRepository profiles;
    private ProfileLanguageRepository languages;
    private PublishedSnapshotRepository snapshots;
    private EntityManagerFactory entityManagerFactory;
    private JdbcTemplate jdbc;
    private TransactionTemplate write;
    private TransactionTemplate independent;

    @BeforeAll
    void startPersistenceContext(@TempDir Path mediaDirectory) {
        isolated = IsolatedTestEnvironment.start();
        context = isolated.persistenceContext(PersistenceConfiguration.class, mediaDirectory);
        profiles = context.getBean(ProfileRepository.class);
        languages = context.getBean(ProfileLanguageRepository.class);
        snapshots = context.getBean(PublishedSnapshotRepository.class);
        entityManagerFactory = context.getBean(EntityManagerFactory.class);
        jdbc = context.getBean(JdbcTemplate.class);
        var manager = context.getBean(PlatformTransactionManager.class);
        write = new TransactionTemplate(manager);
        write.setTimeout(10);
        independent = new TransactionTemplate(manager);
        independent.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        independent.setTimeout(10);
        assertThat(jdbc.queryForObject("select current_database()", String.class)).isEqualTo(isolated.databaseName());
    }

    @AfterAll
    void closePersistenceContext() {
        try {
            if (context != null) {
                context.close();
            }
        } finally {
            if (isolated != null) {
                isolated.close();
            }
        }
    }

    @Test
    void commitsRepositoryLifecycleWithAuditingAndQueries() {
        var first = write.execute(transaction -> profiles.saveAndFlush(profile("aaa-commit")));
        assertThat(first).isNotNull();
        assertThat(first.getId()).isNotNull();
        var loaded = profiles.findBySlugAndStatus("aaa-commit", ContentStatus.DRAFT).orElseThrow();
        assertThat(profiles.findBySlugAndStatus("aaa-commit", ContentStatus.PUBLISHED)).isEmpty();
        assertThat(loaded.getExperienceStartDate()).isEqualTo(START_DATE);
        assertThat(loaded.getCreatedAt()).isNotNull().isEqualTo(loaded.getUpdatedAt());

        var second = profiles.saveAndFlush(profile("aab-commit"));
        var page = profiles.findAll(PageRequest.of(0, 2, Sort.by("slug")));
        assertThat(page.hasNext()).isTrue();
        assertThat(page.getContent()).extracting(Profile::getId).containsExactly(first.getId(), second.getId());

        write.executeWithoutResult(transaction -> profiles.findById(first.getId()).orElseThrow()
                .setHeadline("Updated integration test headline"));
        var updated = profiles.findById(first.getId()).orElseThrow();
        assertThat(updated.getHeadline()).isEqualTo("Updated integration test headline");
        assertThat(updated.getCreatedAt()).isEqualTo(loaded.getCreatedAt());
        assertThat(updated.getUpdatedAt()).isAfter(loaded.getUpdatedAt());
        assertThat(updated.getVersion()).isEqualTo(loaded.getVersion() + 1);
        profiles.deleteById(first.getId());
        profiles.deleteById(second.getId());
        assertThat(profiles.findById(first.getId())).isEmpty();
        assertThat(profiles.findById(second.getId())).isEmpty();
    }

    @Test
    void loadsLazyRelationshipsAndRoundTripsJsonb() {
        var parent = profiles.saveAndFlush(profile("relationships"));
        var payload = Map.<String, Object>of("heading", "Synthetic", "items", List.of(1, 2), "visible", true);
        var snapshot = new PublishedSnapshot();
        snapshot.setProfile(parent);
        snapshot.setRevision(1);
        snapshot.setPayload(payload);
        snapshot.setIsCurrent(true);
        var saved = snapshots.saveAndFlush(snapshot);
        var id = saved.getId();

        write.executeWithoutResult(transaction -> {
            var loaded = snapshots.findById(id).orElseThrow();
            assertThat(entityManagerFactory.getPersistenceUnitUtil().isLoaded(loaded, "profile")).isFalse();
            assertThat(loaded.getProfile().getSlug()).isEqualTo("relationships");
            assertThat(entityManagerFactory.getPersistenceUnitUtil().isLoaded(loaded, "profile")).isTrue();
            assertThat(loaded.getPayload()).isEqualTo(payload);
            var publishedAt = jdbc.queryForObject("select published_at from published_snapshots where id = ?",
                    (row, index) -> row.getTimestamp(1).toInstant(), id);
            assertThat(loaded.getPublishedAt()).isEqualTo(publishedAt);
        });
        assertThat(jdbc.queryForObject("select payload ->> 'heading' from published_snapshots where id = ?",
                String.class, id)).isEqualTo("Synthetic");
        assertThat(snapshots.findByProfile_IdAndIsCurrentTrue(parent.getId())).isPresent();
        assertSqlState("23001", () -> profiles.deleteById(parent.getId()));
        assertSqlState("23505", () -> jdbc.update("""
                insert into published_snapshots(profile_id, revision, payload, is_current)
                values (?, 2, '{}'::jsonb, true)
                """, parent.getId()));
    }

    @Test
    void rollsBackApplicationAndConstraintFailures() {
        assertThatThrownBy(() -> write.executeWithoutResult(transaction -> {
            profiles.saveAndFlush(profile("application-rollback"));
            independent.executeWithoutResult(other -> {
                assertThat(profiles.findBySlug("application-rollback")).isEmpty();
                profiles.saveAndFlush(profile("independent-commit"));
            });
            throw new IllegalStateException("Intentional application failure");
        })).isInstanceOf(IllegalStateException.class).hasMessage("Intentional application failure");
        assertThat(profiles.findBySlug("application-rollback")).isEmpty();
        assertThat(profiles.findBySlug("independent-commit")).isPresent();

        assertSqlState("23505", () -> write.executeWithoutResult(transaction -> {
            profiles.saveAndFlush(profile("constraint-rollback"));
            profiles.saveAndFlush(profile("independent-commit"));
        }));
        assertThat(profiles.findBySlug("constraint-rollback")).isEmpty();
        assertThat(profiles.findBySlug("independent-commit")).isPresent();
    }

    @Test
    void rejectsStaleUpdatesAndIncrementsVersion() {
        var parent = profiles.saveAndFlush(profile("optimistic-lock"));
        long startingVersion = parent.getVersion();
        assertThatThrownBy(() -> write.executeWithoutResult(transaction -> {
            var stale = profiles.findById(parent.getId()).orElseThrow();
            independent.executeWithoutResult(other -> {
                var winner = profiles.findById(parent.getId()).orElseThrow();
                winner.setHeadline("Committed winner");
                profiles.flush();
            });
            stale.setHeadline("Stale update");
            profiles.flush();
        })).isInstanceOf(OptimisticLockingFailureException.class);
        var committed = profiles.findById(parent.getId()).orElseThrow();
        assertThat(committed.getHeadline()).isEqualTo("Committed winner");
        assertThat(committed.getVersion()).isEqualTo(startingVersion + 1);
    }

    @Test
    void enforcesRelationshipsAndCompositeKeys() {
        var parent = profiles.saveAndFlush(profile("cascade-parent"));
        var child = new ProfileLanguage();
        child.setProfile(parent);
        child.setLanguageCode("en");
        child.setLanguageName("English");
        child.setProficiency(LanguageProficiency.FLUENT);
        languages.saveAndFlush(child);
        assertThat(languages.findByProfile_IdOrderByDisplayOrderAscIdAsc(parent.getId()))
                .extracting(ProfileLanguage::getId).containsExactly(child.getId());
        var group = jdbc.queryForObject("""
                insert into skill_groups(profile_id, slug, name, category)
                values (?, 'synthetic', 'Synthetic', 'Test') returning id
                """, UUID.class, parent.getId());
        jdbc.update("insert into skills(skill_group_id, name) values (?, 'Sample')", group);
        assertSqlState("23505", () ->
                jdbc.update("insert into skills(skill_group_id, name) values (?, ' SAMPLE ')", group));
        profiles.deleteById(parent.getId());
        assertThat(languages.findById(child.getId())).isEmpty();
        assertThat(jdbc.queryForObject("select count(*) from skills where skill_group_id = ?", Integer.class, group))
                .isZero();
        assertSqlState("23503", () -> jdbc.update("""
                insert into profile_languages(profile_id, language_code, language_name, proficiency)
                values (?, 'en', 'English', 'FLUENT')
                """, UUID.randomUUID()));

        String insert = "insert into email_rate_limits(bucket, window_start, expires_epoch, requests) values (?, ?, ?, ?)";
        assertThat(jdbc.update(insert, "synthetic", 1L, 50L, 1)).isEqualTo(1);
        assertThat(jdbc.update(insert, "synthetic", 2L, 50L, 1)).isEqualTo(1);
        assertThat(jdbc.update(insert, "other", 1L, 50L, 1)).isEqualTo(1);
        assertSqlState("23505", () -> jdbc.update(insert, "synthetic", 1L, 60L, 2));
        assertSqlState("23514", () -> jdbc.update(insert, "synthetic", 3L, 50L, 0));
        assertSqlState("23502", () -> jdbc.update(insert, null, 3L, 50L, 1));
    }

    @Test
    void advisoryLockIsExclusiveUntilTransactionEnds() {
        // BusinessSupport uses this transaction-scoped advisory lock.
        String acquire = "select pg_try_advisory_xact_lock(8151601)";
        write.executeWithoutResult(transaction -> {
            assertThat(jdbc.queryForObject(acquire, Boolean.class)).isTrue();
            independent.executeWithoutResult(other ->
                    assertThat(jdbc.queryForObject(acquire, Boolean.class)).isFalse());
        });
        independent.executeWithoutResult(transaction ->
                assertThat(jdbc.queryForObject(acquire, Boolean.class)).isTrue());
    }

    private static Profile profile(String slug) {
        var profile = new Profile();
        profile.setSlug(slug);
        profile.setFullName("Synthetic Profile");
        profile.setProfessionalTitle("Persistence Test");
        profile.setHeadline("Integration test headline");
        profile.setExperienceStartDate(START_DATE);
        return profile;
    }

    private static void assertSqlState(String state, Runnable operation) {
        assertThatThrownBy(operation::run).isInstanceOf(DataIntegrityViolationException.class)
                .satisfies(error -> {
                    Throwable cause = error;
                    while (cause != null && !(cause instanceof SQLException)) {
                        cause = cause.getCause();
                    }
                    assertThat(cause).isInstanceOfSatisfying(SQLException.class,
                            sqlError -> assertThat(sqlError.getSQLState()).isEqualTo(state));
                });
    }

    @Configuration(proxyBeanMethods = false)
    @ImportAutoConfiguration({DataSourceAutoConfiguration.class, JdbcTemplateAutoConfiguration.class,
            HibernateJpaAutoConfiguration.class, FlywayAutoConfiguration.class})
    @Import(JpaAuditingConfig.class)
    @EntityScan(basePackageClasses = Profile.class)
    @EnableJpaRepositories(basePackageClasses = ProfileRepository.class)
    static class PersistenceConfiguration {
    }
}
