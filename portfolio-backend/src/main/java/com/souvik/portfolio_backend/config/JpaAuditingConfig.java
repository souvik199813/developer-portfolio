package com.souvik.portfolio_backend.config;

import java.time.Instant;
import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration(proxyBeanMethods = false)
@EnableJpaAuditing(dateTimeProviderRef = "portfolioAuditTimeProvider", modifyOnCreate = true)
public class JpaAuditingConfig {
    @Bean
    public DateTimeProvider portfolioAuditTimeProvider() {
        return () -> Optional.of(Instant.now());
    }
}
