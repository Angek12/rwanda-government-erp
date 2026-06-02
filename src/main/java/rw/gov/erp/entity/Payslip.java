package rw.gov.erp.entity;

import jakarta.persistence.*;
import lombok.*;
import rw.gov.erp.enums.PayslipStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "payslips",
    uniqueConstraints = @UniqueConstraint(columnNames = {"employee_id", "month", "year"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payslip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "month", nullable = false)
    private Integer month;

    @Column(name = "year", nullable = false)
    private Integer year;

    @Column(name = "base_salary", nullable = false, precision = 15, scale = 2)
    private BigDecimal baseSalary;

    @Column(name = "house_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal houseAmount;

    @Column(name = "transport_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal transportAmount;

    @Column(name = "gross_salary", nullable = false, precision = 15, scale = 2)
    private BigDecimal grossSalary;

    @Column(name = "employee_tax", nullable = false, precision = 15, scale = 2)
    private BigDecimal employeeTax;

    @Column(name = "pension", nullable = false, precision = 15, scale = 2)
    private BigDecimal pension;

    @Column(name = "medical_insurance", nullable = false, precision = 15, scale = 2)
    private BigDecimal medicalInsurance;

    @Column(name = "others", nullable = false, precision = 15, scale = 2)
    private BigDecimal others;

    @Column(name = "net_salary", nullable = false, precision = 15, scale = 2)
    private BigDecimal netSalary;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PayslipStatus status;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
