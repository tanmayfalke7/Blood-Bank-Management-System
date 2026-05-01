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

    // Password reset token expiry (5 minutes)
    private static final long RESET_TOKEN_EXPIRATION = 30 * 60 * 1000;
    private static final long EMAIL_VERIFICATION_TOKEN_EXPIRATION = 24 * 60 * 60 * 1000;

    private Key getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    /**
     * Generate authentication token for user login
     */
    public String generateToken(User user) {
        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("role", user.getRoles().name())
                .claim("email", user.getEmail())
                .claim("type", "AUTH") // Authentication token
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getKey())
                .compact();
    }

    /**
     * Generate password reset token
     * Valid for 5 minutes only
     */
    public String generatePasswordResetToken(User user) {
        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("type", "PASSWORD_RESET") // Password reset token
                .claim("resetVersion", user.getPasswordResetVersion())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + RESET_TOKEN_EXPIRATION))
                .signWith(getKey())
                .compact();
    }

    /**
     * Generate email verification token
     * Valid for 24 hours
     */
    public String generateEmailVerificationToken(User user) {
        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("email", user.getEmail())
                .claim("type", "EMAIL_VERIFICATION")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EMAIL_VERIFICATION_TOKEN_EXPIRATION))
                .signWith(getKey())
                .compact();
    }

    /**
     * Extract username from token
     */
    public String extractUsername(String token) {
        return getClaims(token).getSubject();
    }

    /**
     * Extract password reset version from token
     */
    public Integer extractPasswordResetVersion(String token) {
        return getClaims(token).get("resetVersion", Integer.class);
    }

    /**
     * Validate token (check signature and expiration)
     */
    public boolean validateToken(String token) {
        try {
            getClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Check if token is a password reset token
     */
    public boolean isPasswordResetToken(String token) {
        try {
            Claims claims = getClaims(token);
            String type = claims.get("type", String.class);
            return "PASSWORD_RESET".equals(type);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Check if token is an email verification token
     */
    public boolean isEmailVerificationToken(String token) {
        try {
            Claims claims = getClaims(token);
            String type = claims.get("type", String.class);
            return "EMAIL_VERIFICATION".equals(type);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Check if token is an authentication token
     */
    public boolean isAuthToken(String token) {
        try {
            Claims claims = getClaims(token);
            String type = claims.get("type", String.class);
            return "AUTH".equals(type) || type == null; // null for backward compatibility
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get claims from token
     */
    private Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
