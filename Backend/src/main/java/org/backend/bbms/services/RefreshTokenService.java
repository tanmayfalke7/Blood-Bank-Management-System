package org.backend.bbms.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.entity.RefreshToken;
import org.backend.bbms.entity.User;
import org.backend.bbms.exception.BadRequestException;
import org.backend.bbms.exception.ResourceNotFoundException;
import org.backend.bbms.repositories.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Refresh Token Service
 * Phase 10: Security Enhancement - Token Refresh Mechanism
 * 
 * Manages refresh tokens for JWT token renewal
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final AuditService auditService;

    @Value("${jwt.refresh.expiration:604800000}") // 7 days default
    private long refreshTokenExpiration;

    @Value("${jwt.refresh.max-tokens-per-user:5}")
    private int maxTokensPerUser;

    /**
     * Create a new refresh token for a user
     */
    @Transactional
    public RefreshToken createRefreshToken(User user, String ipAddress, String userAgent) {
        log.info("Creating refresh token for user: {}", user.getUsername());

        // Check if user has too many active tokens
        long activeTokenCount = refreshTokenRepository.countValidTokensByUser(user, LocalDateTime.now());
        if (activeTokenCount >= maxTokensPerUser) {
            log.warn("User {} has reached maximum number of active tokens ({})", user.getUsername(), maxTokensPerUser);
            // Revoke oldest token
            revokeOldestToken(user);
        }

        // Generate unique token
        String token = generateUniqueToken();

        // Create refresh token entity
        RefreshToken refreshToken = RefreshToken.builder()
                .token(token)
                .user(user)
                .expiryDate(LocalDateTime.now().plusSeconds(refreshTokenExpiration / 1000))
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .revoked(false)
                .build();

        RefreshToken saved = refreshTokenRepository.save(refreshToken);
        
        auditService.logSecurityEvent("REFRESH_TOKEN_CREATED", user.getUsername(), 
                "Refresh token created from IP: " + ipAddress, "INFO");

        return saved;
    }

    /**
     * Verify and get refresh token
     */
    @Transactional(readOnly = true)
    public RefreshToken verifyRefreshToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Refresh token not found"));

        if (!refreshToken.getUser().isActive()) {
            log.warn("Refresh token used for inactive user: {}", refreshToken.getUser().getUsername());
            auditService.logSecurityEvent("REFRESH_TOKEN_INACTIVE_USER",
                    refreshToken.getUser().getUsername(),
                    "Attempted to refresh token for inactive account", "WARN");
            throw new BadRequestException("Account is inactive. Please contact support.");
        }

        if (refreshToken.isExpired()) {
            log.warn("Refresh token expired for user: {}", refreshToken.getUser().getUsername());
            auditService.logSecurityEvent("REFRESH_TOKEN_EXPIRED", 
                    refreshToken.getUser().getUsername(), 
                    "Attempted to use expired refresh token", "WARN");
            throw new BadRequestException("Refresh token expired. Please login again.");
        }

        if (refreshToken.getRevoked()) {
            log.warn("Revoked refresh token used for user: {}", refreshToken.getUser().getUsername());
            auditService.logSuspiciousActivity(
                    refreshToken.getUser().getUsername(),
                    refreshToken.getIpAddress(),
                    "REVOKED_TOKEN_USAGE",
                    "Attempted to use revoked refresh token"
            );
            throw new BadRequestException("Refresh token has been revoked. Please login again.");
        }

        return refreshToken;
    }

    /**
     * Revoke a refresh token
     */
    @Transactional
    public void revokeToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Refresh token not found"));

        refreshToken.revoke();
        refreshTokenRepository.save(refreshToken);

        auditService.logSecurityEvent("REFRESH_TOKEN_REVOKED", 
                refreshToken.getUser().getUsername(), 
                "Refresh token revoked", "INFO");

        log.info("Refresh token revoked for user: {}", refreshToken.getUser().getUsername());
    }

    /**
     * Revoke all tokens for a user (logout from all devices)
     */
    @Transactional
    public void revokeAllUserTokens(User user) {
        int revokedCount = refreshTokenRepository.revokeAllUserTokens(user, LocalDateTime.now());
        
        auditService.logSecurityEvent("ALL_TOKENS_REVOKED", 
                user.getUsername(), 
                "All refresh tokens revoked. Count: " + revokedCount, "INFO");

        log.info("Revoked {} refresh tokens for user: {}", revokedCount, user.getUsername());
    }

    /**
     * Get all valid tokens for a user
     */
    @Transactional(readOnly = true)
    public List<RefreshToken> getUserValidTokens(User user) {
        return refreshTokenRepository.findValidTokensByUser(user, LocalDateTime.now());
    }

    /**
     * Revoke oldest token for a user
     */
    @Transactional
    protected void revokeOldestToken(User user) {
        List<RefreshToken> tokens = refreshTokenRepository.findValidTokensByUser(user, LocalDateTime.now());
        if (!tokens.isEmpty()) {
            // Sort by creation date and revoke oldest
            tokens.sort((t1, t2) -> t1.getCreatedAt().compareTo(t2.getCreatedAt()));
            RefreshToken oldest = tokens.get(0);
            oldest.revoke();
            refreshTokenRepository.save(oldest);
            
            log.info("Revoked oldest refresh token for user: {}", user.getUsername());
        }
    }

    /**
     * Generate unique token string
     */
    private String generateUniqueToken() {
        String token;
        do {
            token = UUID.randomUUID().toString() + "-" + UUID.randomUUID().toString();
        } while (refreshTokenRepository.findByToken(token).isPresent());
        return token;
    }

    /**
     * Scheduled job to clean up expired tokens
     * Runs daily at 2 AM
     */
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void cleanupExpiredTokens() {
        log.info("Starting cleanup of expired refresh tokens");
        
        int deletedCount = refreshTokenRepository.deleteExpiredTokens(LocalDateTime.now());
        
        auditService.logSystemEvent("TOKEN_CLEANUP", 
                "Deleted " + deletedCount + " expired refresh tokens");
        
        log.info("Cleaned up {} expired refresh tokens", deletedCount);
    }

    /**
     * Scheduled job to clean up old revoked tokens
     * Runs weekly on Sunday at 3 AM
     */
    @Scheduled(cron = "0 0 3 * * SUN")
    @Transactional
    public void cleanupOldRevokedTokens() {
        log.info("Starting cleanup of old revoked refresh tokens");
        
        // Delete revoked tokens older than 30 days
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(30);
        int deletedCount = refreshTokenRepository.deleteRevokedTokensOlderThan(cutoffDate);
        
        auditService.logSystemEvent("REVOKED_TOKEN_CLEANUP", 
                "Deleted " + deletedCount + " old revoked refresh tokens");
        
        log.info("Cleaned up {} old revoked refresh tokens", deletedCount);
    }
}
