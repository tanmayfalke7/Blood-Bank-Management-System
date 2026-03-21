package org.backend.bbms.services;

import lombok.RequiredArgsConstructor;
import org.backend.bbms.DTO.PasswordResetRequest;
import org.backend.bbms.Utils.JwtUtil;
import org.backend.bbms.entity.User;
import org.backend.bbms.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final JavaMailSender mailSender;

    @Value("${app.reset-password.from:bbms-no-reply@example.com}")
    private String fromEmail;

    public void sendResetEmail(User user) {
        if (user == null || !StringUtils.hasText(user.getEmail())) {
            throw new RuntimeException("User email not available");
        }

        String resetToken = jwtUtil.generatePasswordResetToken(user);

        String resetEndpoint = "http://localhost:8081/api/auth/forgot-password/reset";
        String message = "Hello " + user.getUsername() + ",\n\n"
                + "Use the following token to reset your password:\n"
                + resetToken + "\n\n"
                + "Call POST " + resetEndpoint + " with JSON:\n"
                + "{ \"token\": \"" + resetToken + "\", \"newPassword\": \"<your-new-password>\" }\n\n"
                + "If you did not request a password reset, ignore this email.\n";

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(fromEmail);
        mail.setTo(user.getEmail());
        mail.setSubject("BBMS - Password Reset");
        mail.setText(message);

        try {
            mailSender.send(mail);
        } catch (MailException e) {
            throw new RuntimeException("Failed to send reset email: " + e.getMessage(), e);
        }
    }

    public void resetPassword(PasswordResetRequest request) {
        if (request == null
                || !StringUtils.hasText(request.getToken())
                || !StringUtils.hasText(request.getNewPassword())) {
            throw new RuntimeException("Token and newPassword are required");
        }

        String token = request.getToken();

        if (!jwtUtil.validateToken(token) || !jwtUtil.isPasswordResetToken(token)) {
            throw new RuntimeException("Invalid or expired reset token");
        }

        String username = jwtUtil.extractUsername(token);
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("User not found");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }
}

