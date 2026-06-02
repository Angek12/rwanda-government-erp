package rw.gov.erp.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class DeductionRequest {

    @NotBlank(message = "Deduction name is required")
    @Size(min = 2, max = 100, message = "Deduction name must be between 2 and 100 characters")
    private String deductionName;

    @NotNull(message = "Percentage is required")
    @DecimalMin(value = "0.01", message = "Percentage must be greater than 0")
    @DecimalMax(value = "100.00", message = "Percentage cannot exceed 100")
    private BigDecimal percentage;
}
