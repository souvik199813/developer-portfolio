package com.souvik.portfolio_backend.security;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class TokenSecretsTests {
    @Test void randomTokensHaveExpectedFormat() {
        String a=TokenSecrets.generate(), b=TokenSecrets.generate();
        assertTrue(a.matches("[A-Za-z0-9_-]{43}")); assertNotEquals(a,b);
    }
    @Test void hashMatchesKnownSha256() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",TokenSecrets.hash("abc"));
    }
    @Test void bcryptByteLimitNotCharacterLimit() {
        assertTrue(TokenSecrets.validPasswordBytes("a".repeat(72)));
        assertFalse(TokenSecrets.validPasswordBytes("é".repeat(37)));
    }
}
