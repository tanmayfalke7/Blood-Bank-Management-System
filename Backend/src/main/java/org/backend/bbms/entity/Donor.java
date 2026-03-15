package org.backend.bbms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.Period;

@Entity
@Table(name = "donors")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Donor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long donorId;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    private String name;
    @Enumerated(EnumType.STRING)
    private BloodGroup bloodGroup;
    @Enumerated(EnumType.STRING)
    private Gender gender;
    private LocalDate dateOfBirth;
    private Integer age;
    private String address;
    private LocalDate lastDonationDate;
    private boolean eligible;
    private LocalDate createdAt;

    @PrePersist
    @PreUpdate
    private void onSave() {
        if (dateOfBirth != null) {
            this.age = Math.max(0, Period.between(dateOfBirth, LocalDate.now()).getYears());
        } else if (this.age == null) {
            this.age = 0;
        }
        if (this.createdAt == null) {
            this.createdAt = LocalDate.now();
        }
    }
    public enum BloodGroup{
        O_POSITIVE,
        O_NEGATIVE,
        A_POSITIVE,
        A_NEGATIVE,
        B_POSITIVE,
        B_NEGATIVE,
        AB_POSITIVE,
        AB_NEGATIVE
    }

    public enum Gender{
        MALE,
        FEMALE,
        OTHER
    }
}
