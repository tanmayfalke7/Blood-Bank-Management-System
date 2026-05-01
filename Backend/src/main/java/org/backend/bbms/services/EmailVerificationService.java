package org.backend.bbms.services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.Utils.JwtUtil;
import org.backend.bbms.entity.User;
import org.backend.bbms.exception.BadRequestException;
import org.backend.bbms.exception.ResourceNotFoundException;
import org.backend.bbms.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailVerificationService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final JavaMailSender mailSender;
    private final AuditService auditService;

    @Value("${app.reset-password.from:bbms-no-reply@example.com}")
    private String fromEmail;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    public void sendVerificationEmail(User user) {
        if (user == null || !StringUtils.hasText(user.getEmail())) {
            throw new BadRequestException("User email is required");
        }

        if (user.isEmailVerified()) {
            return;
        }

        user.setEmailVerificationSentAt(LocalDateTime.now());
        userRepository.save(user);

        String token = jwtUtil.generateEmailVerificationToken(user);
        String verificationLink = frontendUrl + "/verify-email?token=" + token;
        String message = buildVerificationEmailMessage(user.getUsername(), verificationLink);

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");

            helper.setFrom(fromEmail);
            helper.setTo(user.getEmail());
            helper.setSubject("RedCatalyst - Verify your email");
            helper.setText(message, true);

            mailSender.send(mimeMessage);

            auditService.logSecurityEvent("EMAIL_VERIFICATION_SENT", user.getUsername(),
                    "Verification email sent to: " + user.getEmail(), "INFO");
            log.info("Verification email sent successfully to: {}", user.getEmail());
        } catch (MailException | MessagingException e) {
            log.error("Failed to send verification email to {}: {}", user.getEmail(), e.getMessage());
            auditService.logSecurityEvent("EMAIL_VERIFICATION_FAILED", user.getUsername(),
                    "Failed to send verification email: " + e.getMessage(), "ERROR");
            throw new BadRequestException("Failed to send verification email. Please try again later.");
        }
    }

    @Transactional
    public void verifyEmail(String token) {
        if (!StringUtils.hasText(token)) {
            throw new BadRequestException("Verification token is required");
        }
        if (!jwtUtil.validateToken(token) || !jwtUtil.isEmailVerificationToken(token)) {
            auditService.logSecurityEvent("EMAIL_VERIFICATION_INVALID_TOKEN", "unknown",
                    "Invalid or expired email verification token used", "WARN");
            throw new BadRequestException("Invalid or expired verification link");
        }

        String username = jwtUtil.extractUsername(token);
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new ResourceNotFoundException("User not found");
        }

        if (!user.isEmailVerified()) {
            user.setEmailVerified(true);
            userRepository.save(user);
        }

        auditService.logSecurityEvent("EMAIL_VERIFIED", user.getUsername(),
                "Email verified successfully", "INFO");
    }

    private String buildVerificationEmailMessage(String username, String verificationLink) {
        return String.format("""
                <html>
                <body style="font-family: Arial, sans-serif; color: #333; line-height: 1.6; padding: 20px; background-color: #f9fafb;">
                    <div style="max-width: 560px; margin: auto; background-color: #ffffff; border-radius: 8px; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.1);">
                        <div style="background-color: #dc2626; padding: 20px; text-align: center;">
                            <h1 style="color: white; margin: 0;">RedCatalyst</h1>
                        </div>
                        <div style="padding: 30px;">
                            <h2>Hello %s,</h2>
                            <p>Thank you for registering with RedCatalyst Blood Bank Management System.</p>
                            <p>Please verify your email address to complete your account setup.</p>
                            <div style="text-align: center; margin: 30px 0;">
                                <a href="%s" style="background-color: #dc2626; color: white; padding: 12px 24px; text-decoration: none; border-radius: 6px; font-weight: bold; display: inline-block;">Verify Email</a>
                            </div>
                            <p style="font-size: 14px; color: #6b7280;">This link will expire in 24 hours for security reasons.</p>
                            <p style="font-size: 14px; color: #6b7280;">If you did not create this account, please ignore this email.</p>
                        </div>
                    </div>
                </body>
                </html>
                """, username, verificationLink);
    }
}
