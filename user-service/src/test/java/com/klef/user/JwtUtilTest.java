package com.klef.user;

import com.klef.user.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 unit tests for user-service JwtUtil.
 * No Spring context — values injected via ReflectionTestUtils.
 */
class JwtUtilTest {

    private static final String SECRET =
            "testSecretKeyForJWTThatIsAtLeast256BitsLong!!";
    private static final long EXPIRATION_SECONDS = 3600L;

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "SECRET", SECRET);
        ReflectionTestUtils.setField(jwtUtil, "expiration", EXPIRATION_SECONDS);
    }

    private UserDetails buildUserDetails(String email, String role) {
        return new User(email, "pwd",
                Collections.singletonList(new SimpleGrantedAuthority(role)));
    }

    @Test
    void generateToken_returnsNonNullToken() {
        UserDetails ud = buildUserDetails("user@example.com", "ROLE_USER");
        String token = jwtUtil.generateToken(ud);
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void extractUsername_returnsCorrectEmail() {
        UserDetails ud = buildUserDetails("alice@example.com", "ROLE_USER");
        String token = jwtUtil.generateToken(ud);
        assertEquals("alice@example.com", jwtUtil.extractUsername(token));
    }

    @Test
    void validateToken_validToken_returnsTrue() {
        UserDetails ud = buildUserDetails("bob@example.com", "ROLE_USER");
        String token = jwtUtil.generateToken(ud);
        assertTrue(jwtUtil.validateToken(token, ud));
    }

    @Test
    void validateToken_wrongUser_returnsFalse() {
        UserDetails ud1 = buildUserDetails("alice@example.com", "ROLE_USER");
        UserDetails ud2 = buildUserDetails("bob@example.com", "ROLE_USER");
        String token = jwtUtil.generateToken(ud1);
        // Token was generated for ud1 but validated against ud2 — should fail
        assertFalse(jwtUtil.validateToken(token, ud2));
    }
}
