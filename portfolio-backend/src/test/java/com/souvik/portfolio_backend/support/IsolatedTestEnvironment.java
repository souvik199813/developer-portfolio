package com.souvik.portfolio_backend.support;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.UUID;

import org.flywaydb.core.Flyway;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.core.CreateContainerCmdModifier;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import com.github.dockerjava.api.command.CreateContainerCmd;
import com.github.dockerjava.api.model.ExposedPort;
import com.github.dockerjava.api.model.Ports;

public final class IsolatedTestEnvironment implements AutoCloseable {
    public static final String IMAGE = "postgres:18.7";
    public static final String LABEL = "com.souvik.portfolio.approved-phase";
    private static final String LOOPBACK = "127.0.0.1";
    private final PostgreSQLContainer postgres;

    // Registered on the test classpath so Ryuk receives the same policy before its first start.
    public static final class LoopbackPorts implements CreateContainerCmdModifier {
        @Override
        public CreateContainerCmd modify(CreateContainerCmd command) {
            var host = command.getHostConfig();
            if (host == null || Boolean.TRUE.equals(host.getPublishAllPorts())) {
                throw new IllegalStateException("Expected explicit test port mappings");
            }
            var ports = host.getPortBindings();
            if (ports != null) {
                for (var bindings : ports.getBindings().values()) {
                    if (bindings == null || bindings.length == 0) {
                        throw new IllegalStateException("Missing test port binding");
                    }
                    for (int i = 0; i < bindings.length; i++) {
                        String port = bindings[i].getHostPortSpec();
                        if (port != null && !port.isEmpty() && !"0".equals(port)) {
                            throw new IllegalStateException("Fixed test host ports are forbidden");
                        }
                        // Retain the container port, protocol and mapping count. Docker chooses the host port.
                        bindings[i] = Ports.Binding.bindIp(LOOPBACK);
                    }
                }
            }
            return command;
        }
    }

    private IsolatedTestEnvironment(String phase) {
        String suffix = UUID.randomUUID().toString().replace("-", "");
        postgres = new PostgreSQLContainer(DockerImageName.parse(IMAGE))
                .withDatabaseName("phase_" + phase.replace('.', '_') + "_" + suffix)
                .withUsername("test_" + suffix)
                .withPassword(UUID.randomUUID().toString())
                .withLabel(LABEL, phase)
                .withStartupTimeout(Duration.ofMinutes(2));
    }

    public static IsolatedTestEnvironment start() {
        return start("11.21.2");
    }

    public static IsolatedTestEnvironment startAuthentication() {
        return start("11.21.3");
    }

    public static IsolatedTestEnvironment start(String phase) {
        if (!phase.matches("11\\.21\\.(?:[2-9]|1[0-8])")) {
            throw new IllegalArgumentException("Unknown approved phase");
        }
        if (ServiceLoader.load(CreateContainerCmdModifier.class).stream()
                .noneMatch(provider -> provider.type() == LoopbackPorts.class)) {
            throw new IllegalStateException("Missing Testcontainers loopback port modifier");
        }
        var environment = new IsolatedTestEnvironment(phase);
        try {
            environment.postgres.start();
            var ports = environment.postgres.getCurrentContainerInfo().getNetworkSettings().getPorts();
            var bindings = ports.getBindings().get(ExposedPort.tcp(5432));
            if (bindings == null || bindings.length != 1 || !LOOPBACK.equals(bindings[0].getHostIp())
                    || !String.valueOf(environment.postgres.getMappedPort(5432)).equals(bindings[0].getHostPortSpec())) {
                throw new IllegalStateException("Expected PostgreSQL published only on IPv4 loopback");
            }
            environment.jdbcUrl();
            return environment;
        } catch (RuntimeException | Error failure) {
            try {
                environment.close();
            } catch (RuntimeException cleanupFailure) {
                failure.addSuppressed(cleanupFailure);
            }
            throw failure;
        }
    }

    private String jdbcUrl() {
        if (!postgres.isRunning()) {
            throw new IllegalStateException("The test PostgreSQL container must be running");
        }
        String url = postgres.getJdbcUrl();
        URI address = URI.create(url.substring("jdbc:".length()));
        if (!"postgresql".equals(address.getScheme())
                || !("localhost".equals(address.getHost()) || "127.0.0.1".equals(address.getHost()))
                || address.getPort() == 5432 || address.getPort() != postgres.getMappedPort(5432)
                || !address.getPath().equals("/" + postgres.getDatabaseName())
                || !address.getPath().matches("/phase_11_21_(?:[2-9]|1[0-8])_[a-f0-9]{32}")) {
            throw new IllegalStateException("Expected a dynamically mapped, local PostgreSQL test database");
        }
        return url + (url.contains("?") ? "&" : "?") + "connectTimeout=5&socketTimeout=15";
    }

    public String databaseName() {
        return postgres.getDatabaseName();
    }

    public JdbcTemplate jdbc() {
        return new JdbcTemplate(new DriverManagerDataSource(jdbcUrl(), postgres.getUsername(), postgres.getPassword()));
    }

    public Flyway flyway(String target) {
        return flyway(target, "classpath:db/migration");
    }

    public Flyway flyway(String target, String... locations) {
        return Flyway.configure().dataSource(jdbcUrl(), postgres.getUsername(), postgres.getPassword())
                .locations(locations).target(target).cleanDisabled(true)
                .validateOnMigrate(true).load();
    }

    public ConfigurableApplicationContext persistenceContext(Class<?> configuration, Path mediaDirectory) {
        if (!Files.isDirectory(mediaDirectory)) {
            throw new IllegalStateException("Expected a temporary media directory");
        }
        String url = jdbcUrl();
        var environment = new StandardEnvironment();
        var sources = environment.getPropertySources();
        sources.remove(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME);
        sources.remove(StandardEnvironment.SYSTEM_PROPERTIES_PROPERTY_SOURCE_NAME);
        byte[] signingKey = new byte[32];
        new SecureRandom().nextBytes(signingKey);
        String syntheticSecret = Base64.getEncoder().encodeToString(signingKey);
        sources.addFirst(new MapPropertySource("isolatedPostgres", Map.of(
                "spring.config.location", "classpath:/application-test.yaml",
                "PORTFOLIO_JWT_SECRET", syntheticSecret,
                "portfolio.cache.snapshot.enabled", Boolean.toString(databaseName().matches("phase_11_21_(7|16|17)_.*")),
                "portfolio.cache.snapshot.ttl-seconds", "5",
                "isolated.postgres.url", url,
                "isolated.postgres.username", postgres.getUsername(),
                "isolated.postgres.password", postgres.getPassword(),
                "isolated.media.directory", mediaDirectory.toString())));
        environment.setActiveProfiles("test");

        // Start only the explicitly supplied persistence configuration. No application component scan.
        var app = new SpringApplication(configuration);
        app.setEnvironment(environment);
        app.setWebApplicationType(WebApplicationType.NONE);
        app.addInitializers(context -> {
            var effective = context.getEnvironment();
            if (!Arrays.equals(effective.getActiveProfiles(), new String[] {"test"})
                    || !url.equals(effective.getProperty("spring.datasource.url"))
                    || !url.equals(effective.getProperty("spring.flyway.url"))
                    || !postgres.getUsername().equals(effective.getProperty("spring.datasource.username"))
                    || !postgres.getUsername().equals(effective.getProperty("spring.flyway.user"))
                    || !postgres.getPassword().equals(effective.getProperty("spring.datasource.password"))
                    || !postgres.getPassword().equals(effective.getProperty("spring.flyway.password"))
                    || !syntheticSecret.equals(effective.getProperty("PORTFOLIO_JWT_SECRET"))
                    || !"true".equals(effective.getProperty("spring.flyway.clean-disabled"))
                    || !"validate".equals(effective.getProperty("spring.jpa.hibernate.ddl-auto"))
                    || !"false".equals(effective.getProperty("portfolio.email.enabled"))
                    || !"".equals(effective.getProperty("portfolio.email.brevo.api-key"))
                    || !"false".equals(effective.getProperty("PORTFOLIO_ADMIN_BOOTSTRAP_ENABLED"))
                    || !"none".equals(effective.getProperty("spring.cache.type"))
                    || !"LOCAL".equals(effective.getProperty("portfolio.media.provider"))
                    || !"".equals(effective.getProperty("portfolio.media.supabase.url"))
                    || !"".equals(effective.getProperty("portfolio.media.supabase.service-role-key"))
                    || !mediaDirectory.toString().equals(effective.getProperty("portfolio.media.local-directory"))) {
                throw new IllegalStateException("Persistence context has unsafe test configuration");
            }
        });
        return app.run();
    }

    @Override
    public void close() {
        postgres.close();
    }
}
