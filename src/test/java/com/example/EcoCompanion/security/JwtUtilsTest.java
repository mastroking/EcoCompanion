package com.example.EcoCompanion.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilsTest {

    private static final String SECRET =
            "dGVzdC1zZWNyZXQtdGVzdC1zZWNyZXQtdGVzdC1zZWNyZXQtdGVzdA==";

    @Test
    void generatedTokenIsValidAndCarriesUsername() {
        JwtUtils jwtUtils = new JwtUtils(SECRET);
        String token = jwtUtils.generateToken("ambra");
        assertTrue(jwtUtils.validateToken(token));
        assertEquals("ambra", jwtUtils.extractUsername(token));
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() {
        String token = new JwtUtils(SECRET).generateToken("ambra");
        JwtUtils other = new JwtUtils(
                "YWx0cmEtY2hpYXZlLWFsdHJhLWNoaWF2ZS1hbHRyYS1jaGlhdmU=");
        assertFalse(other.validateToken(token));
    }

    @Test
    void missingSecretFailsFast() {
        assertThrows(IllegalStateException.class, () -> new JwtUtils(""));
    }
}
