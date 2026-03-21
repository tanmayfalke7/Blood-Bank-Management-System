package org.backend.bbms;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class PasswordHashGenerator {
    
    public static void main(String[] args) {
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        
        String password = "password123";
        String hash = passwordEncoder.encode(password);
        
        System.out.println("=================================");
        System.out.println("Password: " + password);
        System.out.println("BCrypt Hash: " + hash);
        System.out.println("=================================");
        
        // Test if it matches
        boolean matches = passwordEncoder.matches(password, hash);
        System.out.println("Hash matches password: " + matches);
        
        // Test with the hash we've been using
        String existingHash = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkO";
        boolean existingMatches = passwordEncoder.matches(password, existingHash);
        System.out.println("Existing hash matches: " + existingMatches);
        
        System.out.println("\nSQL to update user:");
        System.out.println("UPDATE users SET password = '" + hash + "' WHERE email = 'abhijeet.rane@bbms.com';");
    }
}
