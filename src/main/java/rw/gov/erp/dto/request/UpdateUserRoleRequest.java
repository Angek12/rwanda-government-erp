package rw.gov.erp.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import rw.gov.erp.enums.Role;

@Data
public class UpdateUserRoleRequest {

    @NotNull(message = "Role is required")
    private Role role;
}
