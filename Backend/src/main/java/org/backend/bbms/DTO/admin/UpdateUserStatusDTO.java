package org.backend.bbms.DTO.admin;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateUserStatusDTO {
    @NotNull(message = "Active status is required")
    private Boolean active;
}
