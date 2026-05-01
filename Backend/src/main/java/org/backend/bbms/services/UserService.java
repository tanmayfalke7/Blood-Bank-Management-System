package org.backend.bbms.services;

import lombok.RequiredArgsConstructor;
import org.backend.bbms.DTO.RegisterRequest;
import org.backend.bbms.Utils.JwtUtil;
import org.backend.bbms.Utils.PasswordPolicyValidator;
import org.backend.bbms.entity.Donor;
import org.backend.bbms.entity.User;
import org.backend.bbms.exception.BadRequestException;
import org.backend.bbms.exception.ResourceNotFoundException;
import org.backend.bbms.repositories.DonorRepository;
import org.backend.bbms.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final DonorRepository donorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final PasswordPolicyValidator passwordPolicyValidator;
    private final HospitalService hospitalService;

    @Transactional
    public User register(User user) {
        RegisterRequest request = RegisterRequest.builder()
                .fullName(user.getUsername())
                .username(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRoles())
                .email(user.getEmail())
                .phone(user.getPhone())
                .build();
        return register(request);
    }

    @Transactional
    public User register(RegisterRequest request) {
        User.Roles role = request.getRoles();
        if (role == null) {
            throw new BadRequestException("Role is required");
        }
        if (role == User.Roles.ADMIN) {
            throw new BadRequestException("Admin signup is not allowed");
        }

        String email = normalize(request.getEmail());
        String phone = normalize(request.getPhone());
        String username = buildUsername(request.getUsername(), email);
        validateRegistration(request, username, email, phone);

        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(role)
                .email(email)
                .phone(phone)
                .active(true)
                .emailVerified(false)
                .emailVerificationSentAt(LocalDateTime.now())
                .passwordResetVersion(0)
                .build();

        User savedUser = userRepository.save(user);

        if (role == User.Roles.DONOR && !donorRepository.existsByUserUserId(savedUser.getUserId())) {
            Donor donor = Donor.builder()
                    .user(savedUser)
                    .name(firstNonBlank(request.getFullName(), savedUser.getUsername()))
                    .eligible(false)
                    .createdAt(LocalDate.now())
                    .age(0)
                    .build();
            donorRepository.save(donor);
        }

        if (role == User.Roles.HOSPITAL) {
            hospitalService.ensureHospitalProfile(savedUser, request.getFullName());
        }

        return savedUser;
    }

    public String login(String email, String password) {
        User user = userRepository.findByEmail(email);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }
        if (!user.isActive()) {
            throw new RuntimeException("Account is inactive");
        }
        if (!user.isEmailVerified()) {
            throw new RuntimeException("Please verify your email before logging in");
        }
        return jwtUtil.generateToken(user);
    }

    /**
     * Change password for authenticated user
     */
    public void changePassword(String username, String currentPassword, String newPassword) {
        User user = findByUsername(username);
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }
        PasswordPolicyValidator.ValidationResult result = passwordPolicyValidator.validate(newPassword);
        if (!result.isValid()) {
            throw new RuntimeException(result.getErrorMessage());
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    /**
     * Find user by email
     */
    public User findByEmail(String email) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with email: " + email);
        }
        return user;
    }

    /**
     * Find user by username
     */
    public User findByUsername(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with username: " + username);
        }
        return user;
    }

    private void validateRegistration(RegisterRequest request, String username, String email, String phone) {
        PasswordPolicyValidator.ValidationResult result = passwordPolicyValidator.validate(request.getPassword());
        if (!result.isValid()) {
            throw new BadRequestException(result.getErrorMessage());
        }
        if (userRepository.existsByUsername(username)) {
            throw new BadRequestException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("Email already registered");
        }
        if (userRepository.existsByPhone(phone)) {
            throw new BadRequestException("Phone already registered");
        }
    }

    private String buildUsername(String providedUsername, String email) {
        String base = normalize(firstNonBlank(providedUsername, email != null && email.contains("@")
                ? email.substring(0, email.indexOf('@'))
                : "user"));
        String candidate = base;
        int suffix = 1;
        while (userRepository.existsByUsername(candidate)) {
            candidate = base + suffix++;
        }
        return candidate;
    }

    private String firstNonBlank(String preferred, String fallback) {
        return preferred != null && !preferred.trim().isEmpty() ? preferred.trim() : fallback;
    }

    private String normalize(String value) {
        return value == null ? null : value.trim();
    }
}
