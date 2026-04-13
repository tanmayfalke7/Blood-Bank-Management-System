package org.backend.bbms.DTO.admin;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryDTO {
    private Long inventoryId;

    @NotBlank(message = "Blood group cannot be empty")
    private String bloodGroup;

    @NotNull(message = "Quantity units cannot be null")
    @Min(value = 0, message = "Quantity cannot be negative")
    private Integer quantityUnits;

    @NotNull(message = "Expiry date is required")
    private LocalDate expiryDate;

    private LocalDateTime lastUpdated;
}
