package com.souvik.portfolio_backend.config;
import com.souvik.portfolio_backend.service.AdminBootstrapService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
@Configuration
public class AdminBootstrapConfig {
    @Bean ApplicationRunner adminBootstrap(AdminBootstrapService service,Environment env) {
        return args -> {
            if (Boolean.parseBoolean(env.getProperty("PORTFOLIO_ADMIN_BOOTSTRAP_ENABLED","false"))) {
                service.initialize(env.getRequiredProperty("PORTFOLIO_ADMIN_NAME"),env.getRequiredProperty("PORTFOLIO_ADMIN_EMAIL"),env.getRequiredProperty("PORTFOLIO_ADMIN_PASSWORD"));
            }
        };
    }
}
