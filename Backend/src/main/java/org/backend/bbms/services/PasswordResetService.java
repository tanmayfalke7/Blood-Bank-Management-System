package org.backend.bbms.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.PasswordResetRequest;
import org.backend.bbms.Utils.JwtUtil;
import org.backend.bbms.Utils.PasswordPolicyValidator;
import org.backend.bbms.entity.User;
import org.backend.bbms.exception.BadRequestException;
import org.backend.bbms.exception.ResourceNotFoundException;
import org.backend.bbms.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Password Reset Service
 * Handles password reset functionality with email and audit logging
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final JavaMailSender mailSender;
    private final AuditService auditService;
    private final PasswordPolicyValidator passwordPolicyValidator;

    @Value("${app.reset-password.from:bbms-no-reply@example.com}")
    private String fromEmail;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    /**
     * Send password reset email to user
     */
    @Transactional
    public void sendResetEmail(String email) {
        log.info("Processing password reset request for email: {}", email);

        if (!StringUtils.hasText(email)) {
            throw new BadRequestException("Email is required");
        }

        // Find user by email
        User user = userRepository.findByEmail(email);
        if (user == null) {
            // Don't reveal if email exists or not (security best practice)
            log.warn("Password reset requested for non-existent email: {}", email);
            auditService.logSecurityEvent("PASSWORD_RESET_INVALID_EMAIL", email,
                    "Password reset requested for non-existent email", "WARN");
            return; // Silently return without error
        }

        // Generate reset token
        String resetToken = jwtUtil.generatePasswordResetToken(user);

        // Prepare email content
        String resetLink = frontendUrl + "/reset-password?token=" + resetToken;
        String message = buildResetEmailMessage(user.getUsername(), resetToken, resetLink);

        // Send email
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(fromEmail);
            mail.setTo(user.getEmail());
            mail.setSubject("BBMS - Password Reset Request");
            mail.setText(message);

            mailSender.send(mail);

            // Audit log
            auditService.logSecurityEvent("PASSWORD_RESET_EMAIL_SENT", user.getUsername(),
                    "Password reset email sent to: " + email, "INFO");

            log.info("Password reset email sent successfully to: {}", email);

        } catch (MailException e) {
            log.error("Failed to send password reset email to {}: {}", email, e.getMessage());
            auditService.logSecurityEvent("PASSWORD_RESET_EMAIL_FAILED", user.getUsername(),
                    "Failed to send password reset email: " + e.getMessage(), "ERROR");
            throw new BadRequestException("Failed to send reset email. Please try again later.");
        }
    }

    /**
     * Reset password using reset token
     */
    @Transactional
    public void resetPassword(PasswordResetRequest request) {
        log.info("Processing password reset with token");

        if (request == null || !StringUtils.hasText(request.getToken()) || 
            !StringUtils.hasText(request.getNewPassword())) {
            throw new BadRequestException("Token and new password are required");
        }

        String token = request.getToken();

        // Validate token
        if (!jwtUtil.validateToken(token)) {
            auditService.logSecurityEvent("PASSWORD_RESET_INVALID_TOKEN", "unknown",
                    "Invalid or expired reset token used", "WARN");
            throw new BadRequestException("Invalid or expired reset token");
        }

        if (!jwtUtil.isPasswordResetToken(token)) {
            auditService.logSuspiciousActivity("unknown", "unknown",
                    "PASSWORD_RESET_WRONG_TOKEN_TYPE",
                    "Attempted to use non-reset token for password reset");
            throw new BadRequestException("Invalid token type");
        }

        // Extract username from token
        String username = jwtUtil.extractUsername(token);
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new ResourceNotFoundException("User not found");
        }

        // Validate new password against policy
        PasswordPolicyValidator.ValidationResult validation = 
                passwordPolicyValidator.validate(request.getNewPassword());
        
        if (!validation.isValid()) {
            throw new BadRequestException("Password does not meet policy requirements: " + 
                    String.join(", ", validation.getErrors()));
        }

        // Update password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Audit log
        auditService.logSecurityEvent("PASSWORD_RESET_SUCCESS", user.getUsername(),
                "Password reset completed successfully", "INFO");

        log.info("Password reset successful for user: {}", username);
    }

    /**
     * Build password reset email message
     */
    private String buildResetEmailMessage(String username, String token, String resetLink) {
        return String.format("""
                Hello %s,
                
                We received a request to reset your password for your Blood Bank Management System account.
                
                To reset your password, click the link below or copy and paste it into your browser:
                %s
                
                This link will expire in 5 minutes for security reasons.
                
                If you prefer to use the API directly, you can send a POST request to:
                http://localhost:8081/api/auth/forgot-password/reset
                
                With the following JSON body:
                {
                  "token": "%s",
                  "newPassword": "your-new-password"
                }
                
                Password Requirements:
                - Minimum 12 characters
                - At least one uppercase letter
                - At least one lowercase letter
                - At least one number
                - At least one special character
                
                If you did not request a password reset, please ignore this email and your password will remain unchanged.
                For security reasons, please do not share this email with anyone.
                
                Best regards,
                Blood Bank Management System Team
                """, username, resetLink, token);
    }

    /**
     * Validate if reset token is still valid
     */
    public boolean isResetTokenValid(String token) {
        try {
            return jwtUtil.validateToken(token) && jwtUtil.isPasswordResetToken(token);
        } catch (Exception e) {
            return false;
        }
    }
}
