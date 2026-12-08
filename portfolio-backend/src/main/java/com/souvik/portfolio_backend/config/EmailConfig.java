package com.souvik.portfolio_backend.config;

import java.net.http.HttpClient;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration(proxyBeanMethods = false)
public class EmailConfig {

    @Bean("portfolioEmailRestClient")
    public RestClient portfolioEmailRestClient(
            @Value("${portfolio.email.enabled:false}") boolean enabled,
            @Value("${portfolio.email.brevo.api-key:}") String apiKey) {

        if (enabled && apiKey.isBlank()) {
            throw new IllegalStateException("Brevo API key is required when email is enabled");
        }

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();

        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofSeconds(10));

        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://api.brevo.com")
                .requestFactory(factory)
                .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE);

        if (enabled) {
            builder.defaultHeader("api-key", apiKey.strip());
        }

        return builder.build();
    }
}
