package com.souvik.portfolio_backend.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.PlainJWT;
import com.nimbusds.jwt.SignedJWT;
import com.souvik.portfolio_backend.config.JwtConfig;
import com.souvik.portfolio_backend.model.AdminStatus;
import com.souvik.portfolio_backend.model.AdminUser;
import com.souvik.portfolio_backend.repository.AdminUserRepository;
import com.souvik.portfolio_backend.repository.RefreshTokenRepository;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

class JwtValidationUnitTest {
    private final UUID id = UUID.randomUUID();
    private final UUID family = UUID.randomUUID();
    private final Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    private final JwtConfig configuration = new JwtConfig();
    private final AdminUser user = new AdminUser() {
        @Override
        public UUID getId() { return id; }
    };
    private final AdminUserRepository users = mock(AdminUserRepository.class);
    private final RefreshTokenRepository tokens = mock(RefreshTokenRepository.class);
    private JwtService issuer;
    private JwtEncoder encoder;
    private JwtDecoder decoder;
    private SecretKey key;

    @BeforeEach
    void configure() {
        key = syntheticKey();
        encoder = configuration.jwtEncoder(key);
        issuer = new JwtService(encoder);
        decoder = configuration.jwtDecoder(key, users, tokens);
        when(users.findById(id)).thenReturn(Optional.of(user));
        when(tokens.existsByAdminUser_IdAndFamilyIdAndRevokedAtIsNullAndExpiresAtAfter(
                eq(id), eq(family), any(Instant.class))).thenReturn(true);
    }

    @Test
    void issuesAndDecodesExpectedClaims() {
        var jwt = decoder.decode(issuer.issue(user, family, now, now.plusSeconds(1800)).getTokenValue());
        assertThat(jwt.getHeaders()).containsEntry("alg", "HS256").containsEntry("typ", "JWT");
        assertThat(jwt.getClaims().keySet()).containsExactlyInAnyOrder(
                "iss", "aud", "sub", "jti", "iat", "nbf", "exp", "role", "sid", "token_use");
        assertThat(jwt.getClaimAsString("iss")).isEqualTo("portfolio-backend");
        assertThat(jwt.getAudience()).containsExactly("portfolio-admin");
        assertThat(jwt.getSubject()).isEqualTo(id.toString());
        assertThat(jwt.getIssuedAt()).isEqualTo(now);
        assertThat(jwt.getNotBefore()).isEqualTo(now);
        assertThat(jwt.getExpiresAt()).isEqualTo(now.plusSeconds(900));
        assertThat(jwt.getClaimAsString("role")).isEqualTo("ADMIN");
        assertThat(jwt.getClaimAsString("sid")).isEqualTo(family.toString());
        assertThat(jwt.getClaimAsString("token_use")).isEqualTo("access");
        assertThat(UUID.fromString(jwt.getId())).isNotNull();
    }

    @Test
    void capsAccessExpiryAtSessionEnd() {
        var expiry = now.plusSeconds(120);
        assertThat(decoder.decode(issuer.issue(user, family, now, expiry).getTokenValue()).getExpiresAt())
                .isEqualTo(expiry);
    }

    @Test
    void rejectsInvalidAndExpiredAccessTokens() {
        var otherIssuer = new JwtService(configuration.jwtEncoder(syntheticKey()));
        var unrelatedToken = otherIssuer.issue(user, family, now, now.plusSeconds(60));
        var expiredToken = issuer.issue(user, family, now.minusSeconds(120), now.minusSeconds(1));
        assertThrows(JwtException.class, () -> decoder.decode(unrelatedToken.getTokenValue()));
        assertThrows(JwtException.class, () -> decoder.decode(expiredToken.getTokenValue()));
        assertThrows(JwtException.class, () -> decoder.decode("invalid"));
    }

    @Test
    void requiresActiveAccountAndSession() {
        String token = issuer.issue(user, family, now, now.plusSeconds(120)).getTokenValue();
        user.setStatus(AdminStatus.INACTIVE);
        assertThrows(JwtException.class, () -> decoder.decode(token));
        user.setStatus(AdminStatus.ACTIVE);
        when(users.findById(id)).thenReturn(Optional.empty());
        assertThrows(JwtException.class, () -> decoder.decode(token));
        when(users.findById(id)).thenReturn(Optional.of(user));
        when(tokens.existsByAdminUser_IdAndFamilyIdAndRevokedAtIsNullAndExpiresAtAfter(
                eq(id), eq(family), any(Instant.class))).thenReturn(false);
        assertThrows(JwtException.class, () -> decoder.decode(token));
    }

    @Test
    void rejectsIncorrectOrMissingClaims() {
        var original = issuer.issue(user, family, now, now.plusSeconds(120)).getClaims();
        var substitutions = Map.of("iss", "unrelated-issuer", "aud", List.of("unrelated-audience"),
                "token_use", "refresh", "sub", "invalid-identity", "sid", UUID.randomUUID().toString(),
                "role", "SUPER_ADMIN");
        substitutions.forEach((claim, value) -> {
            var fixture = new HashMap<>(original);
            fixture.put(claim, value);
            assertRejectedClaims(fixture, claim + " has an invalid value");
        });
        for (String claim : List.of("iss", "aud", "token_use", "sub", "sid", "role", "exp", "iat")) {
            var fixture = new HashMap<>(original);
            fixture.remove(claim);
            assertRejectedClaims(fixture, claim + " is absent");
        }
    }

    @Test
    void rejectsUnsignedUnsupportedAndCorruptedTokens() throws Exception {
        var valid = issuer.issue(user, family, now, now.plusSeconds(120)).getTokenValue();
        integrityFixtures(valid, key).forEach((scenario, token) ->
                assertThrows(JwtException.class, () -> decoder.decode(token), scenario));
    }

    @Test
    void rejectsNullAndMalformedIssuedAt() throws Exception {
        var valid = issuer.issue(user, family, now, now.plusSeconds(120)).getTokenValue();
        timestampFixtures(valid, key).forEach((scenario, token) ->
                assertThrows(JwtException.class, () -> decoder.decode(token), scenario));
    }

    // These fixtures use only tokens minted by the test's randomly keyed issuer.
    static Map<String, String> integrityFixtures(String valid, SecretKey key) throws Exception {
        var signed = SignedJWT.parse(valid);
        var claims = signed.getJWTClaimsSet();
        var wrongAlgorithm = new SignedJWT(new JWSHeader(JWSAlgorithm.HS384), claims);
        byte[] alternateKey = new byte[48];
        new SecureRandom().nextBytes(alternateKey);
        wrongAlgorithm.sign(new MACSigner(alternateKey));

        var different = new HashMap<>(claims.toJSONObject());
        different.put("jti", UUID.randomUUID().toString());
        var other = signFixture(new Payload(different), key);
        var originalParts = signed.getParsedParts();
        var replacementParts = JWSObject.parse(other).getParsedParts();
        return Map.of(
                "unsigned", new PlainJWT(claims).serialize(),
                "unsupported algorithm", wrongAlgorithm.serialize(),
                "modified payload", originalParts[0] + "." + replacementParts[1] + "." + originalParts[2],
                "modified signature", originalParts[0] + "." + originalParts[1] + "." + replacementParts[2]);
    }

    static Map<String, String> timestampFixtures(String valid, SecretKey key) throws Exception {
        var claims = SignedJWT.parse(valid).getJWTClaimsSet().toJSONObject();
        var fixtures = new LinkedHashMap<String, String>();
        for (String name : List.of("iat", "exp")) {
            var missing = new HashMap<>(claims);
            missing.remove(name);
            fixtures.put("missing " + name, signFixture(new Payload(missing), key));
        }
        var missingIssuedAt = new HashMap<>(claims);
        missingIssuedAt.remove("iat");
        String json = new Payload(missingIssuedAt).toString();
        var nullIssuedAt = new Payload("{\"iat\":null," + json.substring(1));
        fixtures.put("null iat", signFixture(nullIssuedAt, key));
        var malformed = new HashMap<>(claims);
        malformed.put("iat", "not-a-numeric-date");
        fixtures.put("malformed iat", signFixture(new Payload(malformed), key));
        return fixtures;
    }

    private static String signFixture(Payload payload, SecretKey key) throws Exception {
        var fixture = new JWSObject(new JWSHeader(JWSAlgorithm.HS256), payload);
        fixture.sign(new MACSigner(key));
        return fixture.serialize();
    }

    private void assertRejectedClaims(Map<String, Object> fixture, String description) {
        var claims = JwtClaimsSet.builder().claims(values -> values.putAll(fixture)).build();
        var header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        var token = encoder.encode(JwtEncoderParameters.from(header, claims));
        assertThrows(JwtException.class, () -> decoder.decode(token.getTokenValue()), description);
    }

    private static SecretKeySpec syntheticKey() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return new SecretKeySpec(bytes, "HmacSHA256");
    }
}
