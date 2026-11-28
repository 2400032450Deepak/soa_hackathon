package com.klef.sdp.urbanglide.gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

/**
 * Stateless JWT utility for the API Gateway.
 * Validates tokens issued by user-service using the shared secret.
 * No DB lookup — pure signature + expiry check so the gateway stays lightweight.
 */
@Component
public class JwtUtil
{
    @Value("${jwt.secret}")
    private String secret;

    // =========================================================
    // SIGNING KEY
    // =========================================================
    private Key getSigningKey()
    {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    // =========================================================
    // EXTRACT CLAIMS
    // =========================================================
    public Claims getClaims(String token)
    {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .setAllowedClockSkewSeconds(30)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // =========================================================
    // EXTRACT SUBJECT (email)
    // =========================================================
    public String extractUsername(String token)
    {
        return getClaims(token).getSubject();
    }

    // =========================================================
    // VALIDATE — signature + expiry
    // =========================================================
    public boolean validateToken(String token)
    {
        try
        {
            Claims claims = getClaims(token);
            return !claims.getExpiration().before(new Date());
        }
        catch (Exception e)
        {
            return false;
        }
    }
}
