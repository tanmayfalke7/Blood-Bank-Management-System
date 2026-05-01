package org.backend.bbms.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.ApiResponse;
import org.backend.bbms.DTO.AuthResponse;
import org.backend.bbms.DTO.LoginRequest;
import org.backend.bbms.DTO.PasswordResetRequest;
import org.backend.bbms.DTO.RegisterRequest;
import org.backend.bbms.DTO.TokenRefreshRequest;
import org.backend.bbms.DTO.TokenRefreshResponse;
import org.backend.bbms.entity.RefreshToken;
import org.backend.bbms.entity.User;
import org.backend.bbms.services.AuditService;
import org.backend.bbms.services.EmailVerificationService;
import org.backend.bbms.services.PasswordResetService;
import org.backend.bbms.services.RefreshTokenService;
import org.backend.bbms.services.UserService;
import org.backend.bbms.Utils.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Authentication Controller
 * Phase 10: Security Enhancement - Token Refresh Mechanism + Password Reset
 * 
 * Handles authentication, token refresh, logout, and password reset
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
public class AuthController {

    private final UserService userService;
    private final RefreshTokenService refreshTokenService;
    private final PasswordResetService passwordResetService;
    private final EmailVerificationService emailVerificationService;
    private final JwtUtil jwtUtil;
    private final AuditService auditService;

    @Value("${jwt.expiration:86400000}")
    private long jwtExpiration;

    /**
     * Register a new user
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest registerRequest,
                                      HttpServletRequest request) {
        String ipAddress = getClientIp(request);
        
        User saved = userService.register(registerRequest);
        emailVerificationService.sendVerificationEmail(saved);
        saved.setPassword(null);
        
        auditService.logSecurityEvent("USER_REGISTERED", saved.getUsername(), 
                "New user registered from IP: " + ipAddress, "INFO");
        
        return ResponseEntity.status(201)
                .body(ApiResponse.success("Registration successful. Verification email sent.", saved));
    }

    /**
     * Verify registered user's email address
     */
    @GetMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestParam String token) {
        try {
            emailVerificationService.verifyEmail(token);
            return ResponseEntity.ok(ApiResponse.success("Email verified successfully", null));
        } catch (Exception e) {
            log.error("Email verification failed", e);
            return ResponseEntity.status(400)
                    .body(ApiResponse.error("Email verification failed: " + e.getMessage()));
        }
    }

    /**
     * Login and get access token + refresh token
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        try {
            String ipAddress = getClientIp(httpRequest);
            String userAgent = httpRequest.getHeader("User-Agent");
            
            // Authenticate user and get JWT token
            String accessToken = userService.login(request.getEmail(), request.getPassword());
            
            // Get user
            User user = userService.findByEmail(request.getEmail());
            
            // Create refresh token
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(
                    user, ipAddress, userAgent);
            
            // Audit log
            auditService.logAuthenticationSuccess(user.getUsername(), ipAddress, userAgent);
            
            // Build response
            TokenRefreshResponse response = TokenRefreshResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken.getToken())
                    .tokenType("Bearer")
                    .expiresIn(jwtExpiration / 1000) // Convert to seconds
                    .build();
            
            return ResponseEntity.ok(ApiResponse.success("Login successful", response));
            
        } catch (RuntimeException e) {
            String ipAddress = getClientIp(httpRequest);
            auditService.logAuthenticationFailure(request.getEmail(), ipAddress, e.getMessage());
            
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("Authentication failed: " + e.getMessage()));
        }
    }

    /**
     * Refresh access token using refresh token
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@Valid @RequestBody TokenRefreshRequest request, 
                                          HttpServletRequest httpRequest) {
        try {
            String ipAddress = getClientIp(httpRequest);
            
            // Verify refresh token
            RefreshToken refreshToken = refreshTokenService.verifyRefreshToken(request.getRefreshToken());
            User user = refreshToken.getUser();
            
            // Generate new access token
            String newAccessToken = jwtUtil.generateToken(user);
            
            // Optionally rotate refresh token (create new one and revoke old)
            // For now, we'll reuse the same refresh token
            
            auditService.logSecurityEvent("TOKEN_REFRESHED", user.getUsername(), 
                    "Access token refreshed from IP: " + ipAddress, "INFO");
            
            TokenRefreshResponse response = TokenRefreshResponse.builder()
                    .accessToken(newAccessToken)
                    .refreshToken(refreshToken.getToken())
                    .tokenType("Bearer")
                    .expiresIn(jwtExpiration / 1000)
                    .build();
            
            return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully", response));
            
        } catch (Exception e) {
            log.error("Token refresh failed", e);
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("Token refresh failed: " + e.getMessage()));
        }
    }

    /**
     * Logout - revoke refresh token
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@Valid @RequestBody TokenRefreshRequest request, 
                                     HttpServletRequest httpRequest) {
        try {
            String ipAddress = getClientIp(httpRequest);
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication != null ? authentication.getName() : "unknown";
            
            // Revoke refresh token
            refreshTokenService.revokeToken(request.getRefreshToken());
            
            auditService.logLogout(username, ipAddress);
            
            return ResponseEntity.ok(ApiResponse.success("Logged out successfully", null));
            
        } catch (Exception e) {
            log.error("Logout failed", e);
            return ResponseEntity.status(400)
                    .body(ApiResponse.error("Logout failed: " + e.getMessage()));
        }
    }

    /**
     * Logout from all devices - revoke all refresh tokens
     */
    @PostMapping("/logout-all")
    public ResponseEntity<?> logoutAll(HttpServletRequest httpRequest) {
        try {
            String ipAddress = getClientIp(httpRequest);
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401)
                        .body(ApiResponse.error("Not authenticated"));
            }
            
            String username = authentication.getName();
            User user = userService.findByUsername(username);
            
            // Revoke all refresh tokens
            refreshTokenService.revokeAllUserTokens(user);
            
            auditService.logSecurityEvent("LOGOUT_ALL_DEVICES", username, 
                    "User logged out from all devices. IP: " + ipAddress, "INFO");
            
            return ResponseEntity.ok(ApiResponse.success(
                    "Logged out from all devices successfully", null));
            
        } catch (Exception e) {
            log.error("Logout all failed", e);
            return ResponseEntity.status(400)
                    .body(ApiResponse.error("Logout all failed: " + e.getMessage()));
        }
    }

    // ===============================
    // Change Password (Authenticated)
    // ===============================

    /**
     * Change password for the currently authenticated user
     */
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> request,
                                            HttpServletRequest httpRequest) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()
                    || authentication instanceof org.springframework.security.authentication.AnonymousAuthenticationToken) {
                return ResponseEntity.status(401)
                        .body(ApiResponse.error("Not authenticated"));
            }

            String username = authentication.getName();
            String currentPassword = request.get("currentPassword");
            String newPassword = request.get("newPassword");

            if (currentPassword == null || newPassword == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Current password and new password are required"));
            }

            userService.changePassword(username, currentPassword, newPassword);

            String ipAddress = getClientIp(httpRequest);
            auditService.logSecurityEvent("PASSWORD_CHANGED", username,
                    "Password changed from IP: " + ipAddress, "INFO");

            return ResponseEntity.ok(ApiResponse.success("Password changed successfully", null));

        } catch (RuntimeException e) {
            log.error("Password change failed", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    // ===============================
    // Password Reset Endpoints
    // ===============================

    /**
     * Request password reset - sends email with reset token
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        log.info("Password reset requested for email: {}", email);
        
        try {
            passwordResetService.sendResetEmail(email);
            
            // Always return success to prevent email enumeration
            return ResponseEntity.ok(ApiResponse.success(
                    "If the email exists, a password reset link has been sent", null));
                    
        } catch (Exception e) {
            log.error("Password reset request failed", e);
            // Still return success to prevent email enumeration
            return ResponseEntity.ok(ApiResponse.success(
                    "If the email exists, a password reset link has been sent", null));
        }
    }

    /**
     * Reset password using token
     */
    @PostMapping("/forgot-password/reset")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody PasswordResetRequest request) {
        log.info("Processing password reset");
        
        try {
            passwordResetService.resetPassword(request);
            
            return ResponseEntity.ok(ApiResponse.success(
                    "Password reset successful. You can now login with your new password", null));
                    
        } catch (Exception e) {
            log.error("Password reset failed", e);
            return ResponseEntity.status(400)
                    .body(ApiResponse.error("Password reset failed: " + e.getMessage()));
        }
    }

    /**
     * Validate reset token
     */
    @GetMapping("/forgot-password/validate")
    public ResponseEntity<?> validateResetToken(@RequestParam String token) {
        log.info("Validating reset token");
        
        boolean isValid = passwordResetService.isResetTokenValid(token);
        
        if (isValid) {
            return ResponseEntity.ok(ApiResponse.success("Token is valid", Map.of("valid", true)));
        } else {
            return ResponseEntity.status(400)
                    .body(ApiResponse.error("Token is invalid or expired"));
        }
    }

    /**
     * Get client IP address from request
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
