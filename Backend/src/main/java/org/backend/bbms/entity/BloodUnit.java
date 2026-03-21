package org.backend.bbms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "blood_units")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BloodUnit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bloodUnitId;

    @Column(nullable = false, unique = true, length = 50)
    private String barcode;

    @ManyToOne
    @JoinColumn(name = "donor_id", nullable = false)
    private Donor donor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Donor.BloodGroup bloodGroup;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RhFactor rhFactor;

    @Column(nullable = false)
    private Integer volumeMl;

    @Column(nullable = false)
    private LocalDate collectionDate;

    @Column(nullable = false)
    private LocalTime collectionTime;

    @Column(nullable = false)
    private LocalDate expiryDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BloodUnitStatus status;

    @Column(length = 500)
    private String notes;

    @Column(nullable = false)
    private Boolean isWholeBlood;

    @ManyToOne
    @JoinColumn(name = "storage_location_id")
    private StorageLocation storageLocation;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @ManyToOne
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (isWholeBlood == null) {
            isWholeBlood = true;
        }
        if (status == null) {
            status = BloodUnitStatus.COLLECTED;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum RhFactor {
        POSITIVE,
        NEGATIVE
    }

    public enum BloodUnitStatus {
        COLLECTED,
        TESTING,
        TESTED_POSITIVE,
        TESTED_NEGATIVE,
        PROCESSING,
        AVAILABLE,
        RESERVED,
        ISSUED,
        EXPIRED,
        DISCARDED
    }
}
