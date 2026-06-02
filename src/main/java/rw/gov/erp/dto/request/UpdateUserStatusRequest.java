package rw.gov.erp.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import rw.gov.erp.enums.UserStatus;

@Data
public class UpdateUserStatusRequest {

    @NotNull(message = "Status is required")
    private UserStatus status;
}
