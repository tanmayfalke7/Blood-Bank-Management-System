package org.backend.bbms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "blood_inventory")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BloodInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long inventoryId;

    @Column(unique = true)
    private String bloodGroup;

    @Column(nullable = false)
    @Builder.Default
    private Integer quantityUnits = 0;

    private LocalDate expiryDate;
    private LocalDateTime lastUpdated;

    @PrePersist
    @PreUpdate
    private void normalizeQuantityUnits() {
        if (quantityUnits == null) {
            quantityUnits = 0;
        }
    }
}
