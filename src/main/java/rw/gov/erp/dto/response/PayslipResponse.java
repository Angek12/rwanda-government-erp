package rw.gov.erp.dto.response;

import lombok.*;
import rw.gov.erp.enums.PayslipStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayslipResponse {
    private Long id;
    private Long employeeId;
    private String employeeCode;
    private String employeeName;
    private Integer month;
    private Integer year;
    private BigDecimal baseSalary;
    private BigDecimal houseAmount;
    private BigDecimal transportAmount;
    private BigDecimal grossSalary;
    private BigDecimal employeeTax;
    private BigDecimal pension;
    private BigDecimal medicalInsurance;
    private BigDecimal others;
    private BigDecimal totalDeductions;
    private BigDecimal netSalary;
    private PayslipStatus status;
    private LocalDateTime createdAt;
}
