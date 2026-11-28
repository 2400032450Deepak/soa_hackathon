package com.klef.sdp.urbanglide.gateway;

import com.klef.sdp.urbanglide.gateway.filter.JwtAuthInterceptor;
import com.klef.sdp.urbanglide.gateway.security.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for JwtAuthInterceptor.
 * Mocks HttpServletRequest/Response and JwtUtil — no Spring context needed.
 */
@ExtendWith(MockitoExtension.class)
class JwtAuthInterceptorTest {

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private JwtAuthInterceptor interceptor;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    private StringWriter responseBody;

    @BeforeEach
    void setUp() throws Exception {
        responseBody = new StringWriter();
        PrintWriter printWriter = new PrintWriter(responseBody);
        // Only stub getWriter if needed — done per-test
    }

    @Test
    void publicPath_register_allowsThrough() throws Exception {
        when(request.getServletPath()).thenReturn("/user/register");
        boolean result = interceptor.preHandle(request, response, new Object());
        assertTrue(result);
        verifyNoInteractions(jwtUtil);
    }

    @Test
    void publicPath_login_allowsThrough() throws Exception {
        when(request.getServletPath()).thenReturn("/user/login");
        boolean result = interceptor.preHandle(request, response, new Object());
        assertTrue(result);
        verifyNoInteractions(jwtUtil);
    }

    @Test
    void publicPath_actuator_allowsThrough() throws Exception {
        when(request.getServletPath()).thenReturn("/actuator/health");
        boolean result = interceptor.preHandle(request, response, new Object());
        assertTrue(result);
        verifyNoInteractions(jwtUtil);
    }

    @Test
    void missingAuthorizationHeader_returns401() throws Exception {
        when(request.getServletPath()).thenReturn("/api/rides/1");
        when(request.getHeader("Authorization")).thenReturn(null);
        when(response.getOutputStream()).thenReturn(new jakarta.servlet.ServletOutputStream() {
            @Override public boolean isReady() { return true; }
            @Override public void setWriteListener(jakarta.servlet.WriteListener l) {}
            @Override public void write(int b) {}
        });

        boolean result = interceptor.preHandle(request, response, new Object());
        assertFalse(result);
        verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    }

    @Test
    void malformedAuthorizationHeader_returns401() throws Exception {
        when(request.getServletPath()).thenReturn("/api/rides/1");
        when(request.getHeader("Authorization")).thenReturn("Basic dXNlcjpwYXNz");
        when(response.getOutputStream()).thenReturn(new jakarta.servlet.ServletOutputStream() {
            @Override public boolean isReady() { return true; }
            @Override public void setWriteListener(jakarta.servlet.WriteListener l) {}
            @Override public void write(int b) {}
        });

        boolean result = interceptor.preHandle(request, response, new Object());
        assertFalse(result);
        verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    }

    @Test
    void invalidToken_returns401() throws Exception {
        when(request.getServletPath()).thenReturn("/api/rides/1");
        when(request.getHeader("Authorization")).thenReturn("Bearer invalid.token.here");
        when(jwtUtil.validateToken("invalid.token.here")).thenReturn(false);
        when(response.getOutputStream()).thenReturn(new jakarta.servlet.ServletOutputStream() {
            @Override public boolean isReady() { return true; }
            @Override public void setWriteListener(jakarta.servlet.WriteListener l) {}
            @Override public void write(int b) {}
        });

        boolean result = interceptor.preHandle(request, response, new Object());
        assertFalse(result);
        verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    }

    @Test
    void validToken_allowsThrough() throws Exception {
        when(request.getServletPath()).thenReturn("/api/rides/1");
        when(request.getHeader("Authorization")).thenReturn("Bearer valid.jwt.token");
        when(jwtUtil.validateToken("valid.jwt.token")).thenReturn(true);

        boolean result = interceptor.preHandle(request, response, new Object());
        assertTrue(result);
        verify(response, never()).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    }
}
