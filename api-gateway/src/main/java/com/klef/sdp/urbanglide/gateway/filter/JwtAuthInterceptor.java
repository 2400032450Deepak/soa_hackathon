package com.klef.sdp.urbanglide.gateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.klef.sdp.urbanglide.gateway.security.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.HashMap;
import java.util.Map;

/**
 * Gateway-level JWT interceptor.
 *
 * Uses Spring MVC HandlerInterceptor (NOT a reactive WebFilter) because this
 * gateway uses spring-cloud-starter-gateway-server-webmvc (servlet-based).
 *
 * Public paths are allowed through without a token.
 * All other requests must carry a valid "Authorization: Bearer <token>" header.
 * The original header is left intact so downstream services can re-validate it.
 *
 * Load balancing is handled automatically by the lb:// URIs in application.properties
 * together with Spring Cloud LoadBalancer + Eureka.
 */
@Component
public class JwtAuthInterceptor implements HandlerInterceptor
{
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    // Paths that do NOT require a token at the gateway level
    private static final String[] PUBLIC_PATH_PREFIXES = {
        "/user/register",
        "/user/login",
        "/user/test",
        "/user/validate",
        "/swagger-ui",
        "/v3/api-docs",
        "/actuator"
    };

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request,
                              HttpServletResponse response,
                              Object handler) throws Exception
    {
        String path = request.getServletPath();

        // ── Allow public endpoints ──────────────────────────────────────────
        for (String prefix : PUBLIC_PATH_PREFIXES)
        {
            if (path.startsWith(prefix))
            {
                return true;   // let request through
            }
        }

        // ── Validate Bearer token ───────────────────────────────────────────
        String authHeader = request.getHeader(AUTHORIZATION_HEADER);

        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX))
        {
            sendUnauthorized(response, "Authorization header is missing or malformed");
            return false;
        }

        String token = authHeader.substring(BEARER_PREFIX.length()).trim();

        if (!jwtUtil.validateToken(token))
        {
            sendUnauthorized(response, "JWT token is invalid or expired");
            return false;
        }

        // Token is valid — forward request with the Authorization header intact
        // so downstream services can also validate it.
        return true;
    }

    // ── Helper ──────────────────────────────────────────────────────────────
    private void sendUnauthorized(HttpServletResponse response, String message)
            throws Exception
    {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        Map<String, String> body = new HashMap<>();
        body.put("error", "Unauthorized");
        body.put("message", message);

        new ObjectMapper().writeValue(response.getOutputStream(), body);
    }
}
