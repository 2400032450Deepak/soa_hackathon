package com.klef.sdp.urbanglide.gateway;

import com.klef.sdp.urbanglide.gateway.security.JwtUtil;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.security.Key;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for api-gateway JwtUtil.
 * No Spring context — secret injected via ReflectionTestUtils.
 */
class JwtUtilTest {

    private static final String TEST_SECRET =
            "testSecretKeyForJWTThatIsAtLeast256BitsLong!!";

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", TEST_SECRET);
    }

    private String buildToken(String subject, long expiryMs) {
        Key key = Keys.hmacShaKeyFor(TEST_SECRET.getBytes());
        return Jwts.builder()
                .setSubject(subject)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiryMs))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    @Test
    void validateToken_validToken_returnsTrue() {
        String token = buildToken("user@example.com", 60_000);
        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    void validateToken_expiredToken_returnsFalse() {
        String token = buildToken("user@example.com", -1_000); // already expired
        assertFalse(jwtUtil.validateToken(token));
    }

    @Test
    void validateToken_invalidToken_returnsFalse() {
        assertFalse(jwtUtil.validateToken("this.is.not.a.jwt"));
    }

    @Test
    void extractUsername_returnsCorrectSubject() {
        String token = buildToken("driver@example.com", 60_000);
        assertEquals("driver@example.com", jwtUtil.extractUsername(token));
    }

    @Test
    void getClaims_returnsCorrectSubject() {
        String token = buildToken("admin@example.com", 60_000);
        assertEquals("admin@example.com", jwtUtil.getClaims(token).getSubject());
    }
}
