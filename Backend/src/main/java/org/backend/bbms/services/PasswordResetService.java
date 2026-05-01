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
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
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
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");

            helper.setFrom(fromEmail);
            helper.setTo(user.getEmail());
            helper.setSubject("RedCatalyst - Password Reset Request");
            helper.setText(message, true); // set to true for HTML

            mailSender.send(mimeMessage);

            // Audit log
            auditService.logSecurityEvent("PASSWORD_RESET_EMAIL_SENT", user.getUsername(),
                    "Password reset email sent to: " + email, "INFO");

            log.info("Password reset email sent successfully to: {}", email);

        } catch (MailException | MessagingException e) {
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

        Integer resetVersion = jwtUtil.extractPasswordResetVersion(token);
        if (resetVersion == null || resetVersion != user.getPasswordResetVersion()) {
            auditService.logSecurityEvent("PASSWORD_RESET_REUSED_TOKEN", user.getUsername(),
                    "Used password reset token with stale reset version", "WARN");
            throw new BadRequestException("Invalid or expired reset token");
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
        user.setPasswordResetVersion(user.getPasswordResetVersion() + 1);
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
                <html>
                <body style="font-family: Arial, sans-serif; color: #333; line-height: 1.6; padding: 20px; background-color: #f9fafb;">
                    <div style="max-w-xl margin: auto; background-color: #ffffff; border-radius: 8px; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.1);">
                        <div style="background-color: #dc2626; padding: 20px; text-align: center;">
                            <h1 style="color: white; margin: 0;">RedCatalyst</h1>
                        </div>
                        <div style="padding: 30px;">
                            <h2>Hello %s,</h2>
                            <p>We received a request to reset your password for your RedCatalyst account.</p>
                            <p>To set a new password, please click the button below:</p>
                            <div style="text-align: center; margin: 30px 0;">
                                <a href="%s" style="background-color: #dc2626; color: white; padding: 12px 24px; text-decoration: none; border-radius: 6px; font-weight: bold; display: inline-block;">Reset Password</a>
                            </div>
                            <p style="font-size: 14px; color: #6b7280;">This link will expire in 5 minutes for security reasons.</p>
                            <hr style="border: 0; border-top: 1px solid #e5e7eb; margin: 20px 0;" />
                            <h4 style="margin-bottom: 5px;">Password Requirements:</h4>
                            <ul style="font-size: 14px; color: #4b5563; margin-top: 0; padding-left: 20px;">
                                <li>Minimum 12 characters</li>
                                <li>At least one uppercase and one lowercase letter</li>
                                <li>At least one number and one special character</li>
                            </ul>
                            <p style="font-size: 14px; color: #6b7280; margin-top: 20px;">
                                If you did not request a password reset, please ignore this email. Your password will remain unchanged.
                            </p>
                        </div>
                    </div>
                </body>
                </html>
                """, username, resetLink);
    }

    /**
     * Validate if reset token is still valid
     */
    public boolean isResetTokenValid(String token) {
        try {
            if (!jwtUtil.validateToken(token) || !jwtUtil.isPasswordResetToken(token)) {
                return false;
            }

            String username = jwtUtil.extractUsername(token);
            User user = userRepository.findByUsername(username);
            Integer resetVersion = jwtUtil.extractPasswordResetVersion(token);
            return user != null && resetVersion != null && resetVersion == user.getPasswordResetVersion();
        } catch (Exception e) {
            return false;
        }
    }
}
