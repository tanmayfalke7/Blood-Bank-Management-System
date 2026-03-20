package org.backend.bbms.DTO.admin;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.backend.bbms.entity.User.Roles;

@Data
public class UpdateUserRoleDTO {
    @NotNull(message = "Role is required")
    private Roles role;
}
