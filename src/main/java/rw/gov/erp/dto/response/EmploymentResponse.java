package rw.gov.erp.dto.response;

import lombok.*;
import rw.gov.erp.enums.EmployeeStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmploymentResponse {
    private Long id;
    private String department;
    private String position;
    private BigDecimal baseSalary;
    private EmployeeStatus status;
    private LocalDate joiningDate;
}
