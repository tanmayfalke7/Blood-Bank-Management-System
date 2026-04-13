package org.backend.bbms.services;

import lombok.RequiredArgsConstructor;
import org.backend.bbms.Utils.JwtUtil;
import org.backend.bbms.Utils.PasswordPolicyValidator;
import org.backend.bbms.entity.User;
import org.backend.bbms.exception.ResourceNotFoundException;
import org.backend.bbms.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final PasswordPolicyValidator passwordPolicyValidator;

    public User register(User user) {
        String encodedPass = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPass);
        user.setActive(true);
        return userRepository.save(user);
    }

    public String login(String email, String password) {
        User user = userRepository.findByEmail(email);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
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
}
