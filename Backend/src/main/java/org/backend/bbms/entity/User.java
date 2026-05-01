package org.backend.bbms.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column(nullable = false, unique = true)
    private String username;

    @JsonIgnore
    private String password;

    @Enumerated(EnumType.STRING)
    private Roles roles;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false, unique = true)
    private String phone;

    private boolean active;

    private boolean emailVerified;

    private LocalDateTime emailVerificationSentAt;

    private int passwordResetVersion;

    public enum Roles {
        ADMIN,
        RECEPTIONIST,
        HOSPITAL,
        DONOR,
        BLOOD_BANK
    }
}
