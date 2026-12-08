package com.souvik.portfolio_backend.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

import com.souvik.portfolio_backend.support.IsolatedTestEnvironment;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.FlywayException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.core.JdbcTemplate;

class FlywayMigrationIT {
    private static final Map<String, Integer> SEED_COUNTS = Map.ofEntries(
            Map.entry("profiles", 1), Map.entry("social_links", 1), Map.entry("skill_groups", 7),
            Map.entry("skills", 39), Map.entry("experiences", 2), Map.entry("projects", 3),
            Map.entry("project_contributions", 13), Map.entry("project_technologies", 19),
            Map.entry("education", 2), Map.entry("certifications", 2), Map.entry("achievements", 1),
            Map.entry("blog_posts", 3), Map.entry("website_settings", 1));

    @TempDir
    Path syntheticMigrations;

    @Test
    void freshDatabaseMatchesMigrationContract() throws IOException {
        try (var isolated = IsolatedTestEnvironment.start()) {
            var jdbc = isolated.jdbc();
            assertThat(jdbc.queryForObject("select current_database()", String.class)).isEqualTo(isolated.databaseName());
            String serverVersion = jdbc.queryForObject("show server_version", String.class);
            assertThat(serverVersion).startsWith("18.7");
            System.out.println("Isolated PostgreSQL server: " + serverVersion);
            var flyway = isolated.flyway("18");
            assertThat(flyway.migrate().migrationsExecuted).isEqualTo(18);
            assertHistory(jdbc, flyway, 18);
            assertThat(applicationTableCount(jdbc)).isEqualTo(30);
            assertThat(tableCount(jdbc)).isEqualTo(31);
            assertCatalog(jdbc);
            seedSnapshot(jdbc);
            assertThat(jdbc.queryForObject("select count(*) from email_rate_limits", Integer.class)).isZero();
        }
    }

    @Test
    void upgradesFromV17WithoutChangingSeedData() {
        try (var isolated = IsolatedTestEnvironment.start()) {
            var jdbc = isolated.jdbc();
            var baseline = isolated.flyway("17");
            assertThat(baseline.migrate().migrationsExecuted).isEqualTo(17);
            assertHistory(jdbc, baseline, 17);
            assertThat(applicationTableCount(jdbc)).isEqualTo(29);
            assertThat(jdbc.queryForObject("select to_regclass('public.email_rate_limits')::text", String.class)).isNull();
            var before = seedSnapshot(jdbc);
            var upgrade = isolated.flyway("18");
            assertThat(upgrade.migrate().migrationsExecuted).isEqualTo(1);
            assertHistory(jdbc, upgrade, 18);
            assertThat(seedSnapshot(jdbc)).isEqualTo(before);
            assertThat(tableCount(jdbc)).isEqualTo(31);
            assertThat(jdbc.queryForObject("select count(*) from email_rate_limits", Integer.class)).isZero();
        }
    }

    @Test
    void invalidMigrationReportsFailureAndRollsBack() throws IOException {
        Files.writeString(syntheticMigrations.resolve("V19__synthetic_failure.sql"), """
                create table synthetic_failure_probe (id integer primary key);
                insert into synthetic_failure_probe values (1), (1);
                """);
        try (var isolated = IsolatedTestEnvironment.start()) {
            var flyway = isolated.flyway("19", "classpath:db/migration", "filesystem:" + syntheticMigrations);
            var failure = assertThrows(FlywayException.class, flyway::migrate);
            assertThat(failure).hasStackTraceContaining("V19__synthetic_failure.sql").hasStackTraceContaining("23505");
            var jdbc = isolated.jdbc();
            assertThat(jdbc.queryForObject("select to_regclass('public.synthetic_failure_probe')::text", String.class)).isNull();
            assertHistory(jdbc, isolated.flyway("18"), 18);
        }
    }

    private static void assertHistory(JdbcTemplate jdbc, Flyway flyway, int count) {
        assertThat(flyway.validateWithResult().validationSuccessful).isTrue();
        assertThat(jdbc.queryForList("select version from flyway_schema_history order by installed_rank", String.class))
                .containsExactlyElementsOf(IntStream.rangeClosed(1, count).mapToObj(Integer::toString).toList());
        assertThat(jdbc.queryForObject("""
                select count(*) from flyway_schema_history where not success or checksum is null
                """, Integer.class)).isZero();
        for (var migration : flyway.info().applied()) {
            assertThat(jdbc.queryForObject("select checksum from flyway_schema_history where version = ?",
                    Integer.class, migration.getVersion().getVersion())).isEqualTo(migration.getChecksum());
        }
    }

    private static int tableCount(JdbcTemplate jdbc) {
        return jdbc.queryForObject("""
                select count(*) from information_schema.tables
                where table_schema = 'public' and table_type = 'BASE TABLE'
                """, Integer.class);
    }

    private static int applicationTableCount(JdbcTemplate jdbc) {
        return tableCount(jdbc) - 1; // History membership is checked separately.
    }

    private static Map<String, String> seedSnapshot(JdbcTemplate jdbc) {
        var snapshot = new LinkedHashMap<String, String>();
        SEED_COUNTS.forEach((table, expected) -> {
            assertThat(jdbc.queryForObject("select count(*) from " + table, Integer.class))
                    .as("V17 seed count for %s", table).isEqualTo(expected);
            snapshot.put(table, jdbc.queryForObject(
                    "select jsonb_agg(to_jsonb(t) order by id)::text from " + table + " t", String.class));
        });
        assertThat(jdbc.queryForObject("select status from profiles where slug = 'souvik-dutta'", String.class))
                .isEqualTo("DRAFT");
        assertThat(jdbc.queryForObject("select count(*) from admin_users", Integer.class)).isZero();
        return snapshot;
    }

    private static void assertCatalog(JdbcTemplate jdbc) throws IOException {
        var tables = jdbc.queryForList("""
                select table_name from information_schema.tables
                where table_schema = 'public' and table_name <> 'flyway_schema_history'
                """, String.class);
        var constraints = jdbc.queryForList("""
                select conname from pg_constraint where connamespace = 'public'::regnamespace and convalidated
                """, String.class);
        var indexes = jdbc.queryForList("""
                select indexrelid::regclass::text from pg_index i join pg_class t on i.indrelid = t.oid
                where t.relnamespace = 'public'::regnamespace and i.indisvalid
                """, String.class);
        var migrations = new PathMatchingResourcePatternResolver().getResources("classpath:db/migration/V*.sql");
        assertThat(migrations).hasSize(18);
        var tableDdl = Pattern.compile("(?ims)^CREATE TABLE (?:public\\.)?(\\w+)\\s*\\((.*?)^\\);");
        var indexDdl = Pattern.compile("(?im)^CREATE (?:UNIQUE )?INDEX (\\w+)");
        var namedConstraintDdl = Pattern.compile("(?im)^\\s*CONSTRAINT (\\w+)");
        var declaredTables = new ArrayList<String>();
        for (var migration : migrations) {
            String sql = migration.getContentAsString(StandardCharsets.UTF_8);
            tableDdl.matcher(sql).results().forEach(table -> {
                declaredTables.add(table.group(1));
                assertTableConstraints(jdbc, table.group(1), table.group(2));
            });
            assertThat(indexes).containsAll(indexDdl.matcher(sql).results().map(match -> match.group(1)).toList());
            assertThat(constraints).containsAll(namedConstraintDdl.matcher(sql).results().map(match -> match.group(1)).toList());
        }
        assertThat(tables).containsExactlyInAnyOrderElementsOf(declaredTables);
        var primaryKeys = jdbc.queryForList("""
                select conrelid::regclass::text || ': ' || pg_get_constraintdef(oid)
                from pg_constraint where connamespace = 'public'::regnamespace and contype = 'p'
                """, String.class);
        assertThat(primaryKeys).containsAll(tables.stream().filter(table -> !table.equals("email_rate_limits"))
                .map(table -> table + ": PRIMARY KEY (id)").toList())
                .contains("email_rate_limits: PRIMARY KEY (bucket, window_start)");
        var uuidIds = jdbc.queryForList("""
                select table_name from information_schema.columns where table_schema = 'public'
                and column_name = 'id' and data_type = 'uuid' and is_nullable = 'NO'
                and column_default = 'gen_random_uuid()'
                """, String.class);
        assertThat(uuidIds).containsExactlyInAnyOrderElementsOf(tables.stream()
                .filter(table -> !table.equals("email_rate_limits")).toList());
        assertThat(jdbc.queryForList("""
                select distinct table_name from information_schema.columns
                where table_schema = 'public' and is_nullable = 'NO' and
                  ((column_name = 'version' and data_type = 'bigint' and column_default = '0')
                    or (column_name in ('created_at','updated_at') and data_type = 'timestamp with time zone'
                        and column_default = 'CURRENT_TIMESTAMP'))
                group by table_name having count(*) = 3
                """, String.class)).contains("profiles", "admin_users", "media_assets", "resumes", "analytics_daily");
        assertThat(jdbc.queryForList("""
                select table_name || '.' || column_name from information_schema.columns
                where table_schema = 'public' and data_type = 'jsonb'
                """, String.class)).contains("published_snapshots.payload");
        assertThat(jdbc.queryForList("""
                select indexrelid::regclass::text from pg_index i join pg_class t on i.indrelid = t.oid
                where t.relnamespace = 'public'::regnamespace and i.indisunique and i.indisvalid
                    and pg_get_expr(i.indpred, i.indrelid) = 'is_current'
                """, String.class)).containsExactlyInAnyOrder("uq_resumes_current", "uq_published_snapshots_current");
        assertThat(jdbc.queryForList("""
                select indexrelid::regclass::text from pg_index i join pg_class t on i.indrelid = t.oid
                where t.relnamespace = 'public'::regnamespace and i.indisunique and i.indisvalid
                    and pg_get_expr(i.indexprs, i.indrelid) like 'lower(btrim(%'
                """, String.class)).containsExactlyInAnyOrder(
                "uq_skills_group_name_ci", "uq_experience_technology_ci", "uq_project_technology_ci");
    }

    private static void assertTableConstraints(JdbcTemplate jdbc, String table, String ddl) {
        // The shipped DDL declares columns one per line and uses inline or named foreign keys.
        String definition = ddl.replaceAll("(?m)--[^\\r\\n]*", "");
        var inlineForeignKey = Pattern.compile(
                "(?im)^\\h*(\\w+) UUID[^\\r\\n]*? REFERENCES (\\w+)\\((\\w+)\\) ON DELETE (CASCADE|RESTRICT|SET NULL)");
        var namedForeignKey = Pattern.compile(
                "(?i)FOREIGN KEY \\((\\w+)\\)\\s+REFERENCES (\\w+)\\((\\w+)\\)\\s+ON DELETE (CASCADE|RESTRICT|SET NULL)");
        var expectedForeignKeys = List.of(inlineForeignKey, namedForeignKey).stream()
                .flatMap(pattern -> pattern.matcher(definition).results())
                .map(key -> "FOREIGN KEY (%s) REFERENCES %s(%s) ON DELETE %s"
                        .formatted(key.group(1), key.group(2), key.group(3), key.group(4)))
                .toList();
        assertThat(jdbc.queryForList("""
                select pg_get_constraintdef(oid) from pg_constraint where conrelid = ?::regclass and contype = 'f'
                """, String.class, "public." + table)).as("%s foreign keys", table)
                .containsExactlyInAnyOrderElementsOf(expectedForeignKeys);

        var unique = Pattern.compile("(?i)UNIQUE\\s*\\(\\s*([\\w,\\s]+?)\\s*\\)");
        var columnUnique = Pattern.compile("(?im)^\\h*(\\w+) UUID NOT NULL UNIQUE\\b");
        var expectedUnique = new ArrayList<>(unique.matcher(definition).results()
                .map(key -> "UNIQUE (" + key.group(1).replaceAll("\\s+", "") + ")").toList());
        columnUnique.matcher(definition).results().map(key -> "UNIQUE (" + key.group(1) + ")")
                .forEach(expectedUnique::add);
        assertThat(jdbc.queryForList("""
                select replace(pg_get_constraintdef(oid), ', ', ',') from pg_constraint
                where conrelid = ?::regclass and contype = 'u'
                """, String.class, "public." + table)).as("%s unique keys", table)
                .containsExactlyInAnyOrderElementsOf(expectedUnique);

        long checkCount = Pattern.compile("(?i)\\bCHECK\\s*\\(").matcher(definition).results().count();
        assertThat(jdbc.queryForObject("""
                select count(*) from pg_constraint where conrelid = ?::regclass and contype = 'c' and convalidated
                """, Long.class, "public." + table)).as("%s validated check constraints", table).isEqualTo(checkCount);
        var required = Pattern.compile("""
                (?im)^\\h*(\\w+)\\h+(?:UUID|VARCHAR\\(\\d+\\)|CHAR\\(\\d+\\)|TEXT|BIGINT|INTEGER|SMALLINT|BOOLEAN|TIMESTAMPTZ|DATE|JSONB)\\s+(?:NOT NULL|PRIMARY KEY)\\b
                """.strip());
        assertThat(jdbc.queryForList("""
                select column_name from information_schema.columns where table_schema = 'public'
                and table_name = ? and is_nullable = 'NO'
                """, String.class, table)).as("%s required columns", table)
                .containsExactlyInAnyOrderElementsOf(required.matcher(definition).results()
                        .map(column -> column.group(1)).toList());
    }
}
