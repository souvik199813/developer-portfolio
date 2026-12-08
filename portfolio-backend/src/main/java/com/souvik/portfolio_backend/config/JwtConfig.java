package com.souvik.portfolio_backend.config;
import com.souvik.portfolio_backend.model.AdminStatus;
import com.souvik.portfolio_backend.repository.AdminUserRepository;
import com.souvik.portfolio_backend.repository.RefreshTokenRepository;
import com.souvik.portfolio_backend.security.JwtService;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Map;
import java.util.UUID;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
@Configuration
public class JwtConfig {
    @Bean
    public SecretKey jwtKey(@Value("${PORTFOLIO_JWT_SECRET:}") String encoded) {
        byte[] bytes;
        try { bytes = Base64.getDecoder().decode(encoded); }
        catch (IllegalArgumentException e) { throw new IllegalStateException("PORTFOLIO_JWT_SECRET must be Base64"); }
        if (bytes.length < 32) throw new IllegalStateException("PORTFOLIO_JWT_SECRET needs at least 32 random bytes encoded in Base64");
        return new SecretKeySpec(bytes,"HmacSHA256");
    }
    @Bean public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(12); }
    @Bean public JwtEncoder jwtEncoder(SecretKey jwtKey) {
        return NimbusJwtEncoder.withSecretKey(jwtKey).algorithm(MacAlgorithm.HS256).build();
    }
    @Bean public JwtDecoder jwtDecoder(SecretKey jwtKey, AdminUserRepository users, RefreshTokenRepository tokens) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtKey).macAlgorithm(MacAlgorithm.HS256).build();
        var defaultClaims = MappedJwtClaimSetConverter.withDefaults(Map.of());
        decoder.setClaimSetConverter(claims -> {
            // Nimbus has verified the signature and parsed NumericDate into Date.
            // Spring's default converter can infer iat from exp when iat is absent.
            if (!(claims.get(JwtClaimNames.IAT) instanceof Date)) {
                throw new BadJwtException("Invalid issued-at claim");
            }
            return defaultClaims.convert(claims);
        });
        var defaults = JwtValidators.createDefaultWithIssuer(JwtService.ISSUER);
        decoder.setJwtValidator(jwt -> {
            var result = defaults.validate(jwt);
            if (result.hasErrors()) return result;
            if (jwt.getExpiresAt() == null || !jwt.getExpiresAt().isAfter(Instant.now()) || jwt.getIssuedAt() == null
                    || jwt.getAudience() == null || !jwt.getAudience().contains(JwtService.AUDIENCE)
                    || !"access".equals(jwt.getClaimAsString("token_use"))) return invalid();
            UUID id, family;
            try { id = UUID.fromString(jwt.getSubject()); family = UUID.fromString(jwt.getClaimAsString("sid")); }
            catch (IllegalArgumentException | NullPointerException e) { return invalid(); }
            boolean active = users.findById(id).filter(u -> u.getStatus() == AdminStatus.ACTIVE
                    && u.getRole().name().equals(jwt.getClaimAsString("role"))).isPresent();
            return active && tokens.existsByAdminUser_IdAndFamilyIdAndRevokedAtIsNullAndExpiresAtAfter(id,family,Instant.now())
                    ? OAuth2TokenValidatorResult.success() : invalid();
        });
        return decoder;
    }
    private static OAuth2TokenValidatorResult invalid() {
        return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token","Invalid access token",null));
    }
}
