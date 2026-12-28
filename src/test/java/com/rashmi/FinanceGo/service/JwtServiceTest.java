package com.rashmi.FinanceGo.service;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

class JwtServiceTest {
    private static final String SECRET = "0123456789abcdef0123456789abcdef";
    private final JwtService jwtService = new JwtService(SECRET, 3600000);
    @Test
    void generateToken_returnsThreePartToken() {
        String token = jwtService.generateToken("a@example.com", "s1");
        assertEquals(3, token.split("\\.").length);
    }

    @Test
    void generateToken_hasCorrectSubject() {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        String token = jwtService.generateToken("a@example.com", "s1");
        String subject = Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload().getSubject();
        assertEquals("a@example.com", subject);
    }

    @Test
    void extractEmail_returnsSubject() {
        String token = jwtService.generateToken("a@example.com", "s1");
        assertEquals("a@example.com", jwtService.extractEmail(token));
    }

    @Test
    void extractSessionId_returnsSessionId() {
        String token = jwtService.generateToken("a@example.com", "s1");
        assertEquals("s1", jwtService.extractSessionId(token));
    }

    @Test
    void extractEmail_throws_whenTokenTampered() {
        String token = jwtService.generateToken("a@example.com", "s1");
        int signatureStart = token.lastIndexOf('.') + 1;
        char original = token.charAt(signatureStart);
        char replacement = original == 'A' ? 'B' : 'A';
        String tampered = token.substring(0, signatureStart) + replacement
                + token.substring(signatureStart + 1);
        assertThrows(JwtException.class, () -> jwtService.extractEmail(tampered));
    }
}