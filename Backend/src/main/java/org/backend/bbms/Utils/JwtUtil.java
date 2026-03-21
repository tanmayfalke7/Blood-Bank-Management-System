package org.backend.bbms.Utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.backend.bbms.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    // 🔥 NEW: Reset token expiry (5 min)
    private final long RESET_TOKEN_EXPIRATION = 5 * 60 * 1000;

    private Key getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    // =========================
    // 1. Normal Login Token
    // =========================
    public String generateToken(User user) {

        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("role", user.getRoles().name())
                .claim("type", "AUTH") // normal token
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getKey())
                .compact();
    }

    // =========================
    // 2. Password Reset Token
    // =========================
    public String generatePasswordResetToken(User user) {

        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("type", "PASSWORD_RESET") // 🔥 important
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + RESET_TOKEN_EXPIRATION))
                .signWith(getKey())
                .compact();
    }

    // =========================
    // 3. Extract Username
    // =========================
    public String extractUsername(String token) {

        return getClaims(token).getSubject();
    }

    // =========================
    // 4. Validate Token
    // =========================
    public boolean validateToken(String token) {

        try {
            getClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // =========================
    // 5. Check Reset Token
    // =========================
    public boolean isPasswordResetToken(String token) {

        Claims claims = getClaims(token);
        String type = claims.get("type", String.class);

        return "PASSWORD_RESET".equals(type);
    }

    // =========================
    // 6. Common Claims Method
    // =========================
    private Claims getClaims(String token) {

        return Jwts.parserBuilder()
                .setSigningKey(getKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}