package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrendDataPointDTO {
    private String label; // Date or period label
    private Long value;
    private String category; // Optional category (e.g., blood group)
}
