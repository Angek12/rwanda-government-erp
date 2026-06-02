package rw.gov.erp.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import rw.gov.erp.enums.EmployeeStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class EmploymentRequest {

    @NotBlank(message = "Department is required")
    private String department;

    @NotBlank(message = "Position is required")
    private String position;

    @NotNull(message = "Base salary is required")
    @DecimalMin(value = "0.01", message = "Base salary must be greater than 0")
    private BigDecimal baseSalary;

    @NotNull(message = "Status is required")
    private EmployeeStatus status;

    @NotNull(message = "Joining date is required")
    @PastOrPresent(message = "Joining date cannot be in the future")
    private LocalDate joiningDate;
}
