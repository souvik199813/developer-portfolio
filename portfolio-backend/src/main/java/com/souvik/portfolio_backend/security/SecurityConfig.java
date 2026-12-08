package com.souvik.portfolio_backend.security;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    @Bean SecurityFilterChain securityFilterChain(HttpSecurity http, @Qualifier("corsConfigurationSource") CorsConfigurationSource corsConfigurationSource) throws Exception {
        AuthenticationEntryPoint unauthorized = (request,response,error) -> {
            response.setHeader("WWW-Authenticate", "Bearer");
            writeError(response,401,"UNAUTHORIZED","Authentication required.");
        };
        AccessDeniedHandler forbidden = (request,response,error) -> writeError(response,403,"FORBIDDEN","Access denied.");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> List.of(new SimpleGrantedAuthority("ROLE_" + jwt.getClaimAsString("role"))));
        http.cors(cors -> cors.configurationSource(corsConfigurationSource))
            // No cookie-based credentials. Revisit CSRF before introducing cookies.
            .csrf(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable).httpBasic(AbstractHttpConfigurer::disable)
            .logout(AbstractHttpConfigurer::disable).requestCache(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET,"/actuator/health").permitAll()
                .requestMatchers(HttpMethod.POST,"/api/v1/auth/login","/api/v1/auth/refresh","/api/v1/auth/logout","/api/v1/auth/forgot-password","/api/v1/auth/reset-password").permitAll()
                .requestMatchers("/api/v1/auth/me","/api/v1/auth/change-password").hasAnyRole("ADMIN","SUPER_ADMIN")
                .requestMatchers(HttpMethod.GET,"/api/v1/public/portfolio/*","/api/v1/public/portfolio/*/sections/*","/api/v1/public/portfolio/*/media/*","/api/v1/public/portfolio/*/resume/*").permitAll()
                .requestMatchers(HttpMethod.POST,"/api/v1/public/portfolio/*/contact","/api/v1/public/portfolio/*/analytics").permitAll()
                .requestMatchers("/api/v1/admin/super/**").hasRole("SUPER_ADMIN")
                .requestMatchers("/api/v1/admin/**").hasAnyRole("ADMIN","SUPER_ADMIN")
                .anyRequest().denyAll())
            .exceptionHandling(errors -> errors.authenticationEntryPoint(unauthorized).accessDeniedHandler(forbidden))
            .oauth2ResourceServer(oauth -> oauth.authenticationEntryPoint(unauthorized).accessDeniedHandler(forbidden)
                .jwt(jwt -> jwt.jwtAuthenticationConverter(converter)));
        return http.build();
    }
    @Bean CorsConfigurationSource corsConfigurationSource(@Value("${PORTFOLIO_CORS_ORIGINS:http://localhost:4200,http://127.0.0.1:4200}") String origins) {
        CorsConfiguration cors = new CorsConfiguration();
        var allowed = Arrays.stream(origins.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
        if (allowed.stream().anyMatch(s -> s.contains("*"))) throw new IllegalStateException("CORS requires explicit origins");
        cors.setAllowedOrigins(allowed); cors.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization","Content-Type")); cors.setAllowCredentials(false); cors.setMaxAge(600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**",cors); return source;
    }
    private static void writeError(HttpServletResponse response,int status,String code,String message) throws IOException {
        response.setStatus(status); response.setContentType("application/json"); response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control","no-store");
        response.getWriter().write("{\"success\":false,\"status\":"+status+",\"code\":\""+code+"\",\"message\":\""+message+"\",\"errors\":[],\"timestamp\":\""+Instant.now()+"\"}");
    }
}
