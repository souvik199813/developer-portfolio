package com.souvik.portfolio_backend.support;

import static org.mockito.Mockito.mock;
import java.time.Duration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.testcontainers.containers.GenericContainer;
import com.github.dockerjava.api.model.ExposedPort;

public final class RedisTestEnvironment implements AutoCloseable {
    private GenericContainer<?> container;
    private LettuceConnectionFactory factory;

    public RedisTestEnvironment(boolean enabled) {
        if (!enabled) return;
        container = new GenericContainer<>("redis:7.4-alpine").withExposedPorts(6379);
        try {
            container.start();
            var bindings = container.getCurrentContainerInfo().getNetworkSettings().getPorts()
                    .getBindings().get(ExposedPort.tcp(6379));
            int port = container.getMappedPort(6379);
            if (bindings.length != 1 || !"127.0.0.1".equals(bindings[0].getHostIp())
                    || port == 6379 || !Integer.toString(port).equals(bindings[0].getHostPortSpec())) {
                throw new IllegalStateException("Unsafe Redis binding");
            }
            factory = new LettuceConnectionFactory(new RedisStandaloneConfiguration("127.0.0.1", port),
                    LettuceClientConfiguration.builder().commandTimeout(Duration.ofSeconds(2)).build());
            factory.afterPropertiesSet();
        } catch (RuntimeException | Error failure) {
            close();
            throw failure;
        }
    }

    public StringRedisTemplate template() {
        return factory == null ? mock(StringRedisTemplate.class) : new StringRedisTemplate(factory);
    }

    @Override public void close() {
        try {
            if (factory != null) factory.destroy();
        } finally {
            if (container != null) container.close();
        }
    }
}
