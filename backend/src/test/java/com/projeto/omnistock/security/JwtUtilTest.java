package com.projeto.omnistock.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private final JwtUtil jwtUtil = new JwtUtil(
        "omnistock-secret-key-that-is-at-least-256-bits-long-for-hs256",
        86400000L
    );

    @Test
    void generateToken_thenExtractUsername_shouldMatch() {
        String token = jwtUtil.generateToken("admin");
        assertEquals("admin", jwtUtil.extractUsername(token));
    }

    @Test
    void validateToken_withValidToken_shouldReturnTrue() {
        String token = jwtUtil.generateToken("admin");
        assertTrue(jwtUtil.validateToken(token, "admin"));
    }

    @Test
    void validateToken_withWrongUsername_shouldReturnFalse() {
        String token = jwtUtil.generateToken("admin");
        assertFalse(jwtUtil.validateToken(token, "outro"));
    }
}
