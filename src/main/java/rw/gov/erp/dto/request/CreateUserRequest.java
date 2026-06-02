package rw.gov.erp.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import rw.gov.erp.enums.Role;

@Data
public class CreateUserRequest {

    @NotNull(message = "Employee ID is required")
    private Long employeeId;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters long")
    @Pattern(
        regexp = "^(?=.*[A-Z])(?=.*[0-9]).{6,}$",
        message = "Password must be at least 6 characters and contain at least one uppercase letter and one digit"
    )
    private String password;

    @NotNull(message = "Role is required")
    private Role role;
}
