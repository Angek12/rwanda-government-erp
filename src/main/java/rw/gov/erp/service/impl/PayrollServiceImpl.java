package rw.gov.erp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rw.gov.erp.dto.request.PayrollRequest;
import rw.gov.erp.dto.response.PayslipResponse;
import rw.gov.erp.entity.Deduction;
import rw.gov.erp.entity.Employee;
import rw.gov.erp.entity.Employment;
import rw.gov.erp.entity.Message;
import rw.gov.erp.entity.Payslip;
import rw.gov.erp.enums.EmployeeStatus;
import rw.gov.erp.enums.PayslipStatus;
import rw.gov.erp.exception.BadRequestException;
import rw.gov.erp.exception.ResourceNotFoundException;
import rw.gov.erp.repository.DeductionRepository;
import rw.gov.erp.repository.EmploymentRepository;
import rw.gov.erp.repository.MessageRepository;
import rw.gov.erp.repository.PayslipRepository;
import rw.gov.erp.service.PayrollService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PayrollServiceImpl implements PayrollService {

    private final PayslipRepository payslipRepository;
    private final EmploymentRepository employmentRepository;
    private final DeductionRepository deductionRepository;
    private final MessageRepository messageRepository;

    @Value("${app.institution.name:Government of Rwanda}")
    private String institutionName;

    private static final String EMPLOYEE_TAX  = "EmployeeTax";
    private static final String PENSION        = "Pension";
    private static final String MEDICAL        = "MedicalInsurance";
    private static final String OTHERS         = "Others";
    private static final String HOUSE          = "House";
    private static final String TRANSPORT      = "Transport";

    @Override
    public List<PayslipResponse> processPayroll(PayrollRequest request) {
        int month = request.getMonth();
        int year  = request.getYear();

        log.info("Processing payroll for {}/{}", month, year);

        Map<String, BigDecimal> rates = loadDeductionRates();
        validateRequiredDeductions(rates);

        List<Employment> activeEmployments = employmentRepository
                .findActiveEmploymentsWithEmployee(EmployeeStatus.ACTIVE);

        if (activeEmployments.isEmpty()) {
            throw new BadRequestException("No active employees found. Cannot process payroll");
        }

        List<Payslip> payslips = new ArrayList<>();

        for (Employment employment : activeEmployments) {
            Employee employee = employment.getEmployee();
            Long employeeId  = employee.getId();

            if (payslipRepository.existsByEmployeeIdAndMonthAndYear(employeeId, month, year)) {
                log.warn("Payslip already exists for employee {} in {}/{} — skipping",
                        employee.getCode(), month, year);
                continue;
            }

            Payslip payslip = computePayslip(employee, employment, rates, month, year);
            payslips.add(payslipRepository.save(payslip));
            log.info("Payslip computed for employee {} — net salary: {}",
                    employee.getCode(), payslip.getNetSalary());
        }

        if (payslips.isEmpty()) {
            throw new BadRequestException(
                    "Payroll for " + month + "/" + year +
                    " has already been processed for all active employees");
        }

        log.info("Payroll processing complete: {} payslips generated for {}/{}", payslips.size(), month, year);
        return payslips.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<PayslipResponse> approvePayroll(Integer month, Integer year) {
        log.info("Approving payroll for {}/{}", month, year);

        List<Payslip> pendingPayslips = payslipRepository
                .findByMonthAndYearAndStatus(month, year, PayslipStatus.PENDING);

        if (pendingPayslips.isEmpty()) {
            throw new BadRequestException(
                    "No pending payslips found for " + month + "/" + year +
                    ". Payroll may not have been processed yet or is already approved");
        }

        List<Payslip> approved = new ArrayList<>();
        for (Payslip payslip : pendingPayslips) {
            payslip.setStatus(PayslipStatus.PAID);
            Payslip saved = payslipRepository.save(payslip);
            approved.add(saved);

            // Create notification message (mirrors what the DB trigger also does)
            createPayslipMessage(saved);
        }

        log.info("Payroll approved: {} payslips updated to PAID for {}/{}", approved.size(), month, year);
        return approved.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PayslipResponse> getAllPayslips() {
        return payslipRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PayslipResponse> getPayslipsByMonthAndYear(Integer month, Integer year) {
        return payslipRepository.findByMonthAndYear(month, year).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PayslipResponse> getPayslipsByEmployee(Long employeeId) {
        return payslipRepository.findByEmployeeId(employeeId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PayslipResponse getPayslipById(Long id) {
        Payslip payslip = payslipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payslip", "id", id));
        return mapToResponse(payslip);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PayslipResponse> getPendingPayslipsByEmployee(Long employeeId) {
        return payslipRepository.findByEmployeeIdAndStatus(employeeId, PayslipStatus.PENDING).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private Payslip computePayslip(Employee employee, Employment employment,
                                   Map<String, BigDecimal> rates, int month, int year) {
        BigDecimal base = employment.getBaseSalary();

        BigDecimal house     = percent(base, rates.get(HOUSE));
        BigDecimal transport = percent(base, rates.get(TRANSPORT));
        BigDecimal gross     = base.add(house).add(transport);

        BigDecimal tax       = percent(base, rates.get(EMPLOYEE_TAX));
        BigDecimal pension   = percent(base, rates.get(PENSION));
        BigDecimal medical   = percent(base, rates.get(MEDICAL));
        BigDecimal others    = percent(base, rates.get(OTHERS));

        BigDecimal totalDeductions = tax.add(pension).add(medical).add(others);

        if (totalDeductions.compareTo(gross) > 0) {
            throw new BadRequestException(
                    "Total deductions (" + totalDeductions + ") exceed gross salary (" + gross +
                    ") for employee " + employee.getCode() + ". Cannot process payslip");
        }

        BigDecimal net = gross.subtract(totalDeductions);

        return Payslip.builder()
                .employee(employee)
                .month(month)
                .year(year)
                .baseSalary(base)
                .houseAmount(house)
                .transportAmount(transport)
                .grossSalary(gross)
                .employeeTax(tax)
                .pension(pension)
                .medicalInsurance(medical)
                .others(others)
                .netSalary(net)
                .status(PayslipStatus.PENDING)
                .build();
    }

    private BigDecimal percent(BigDecimal base, BigDecimal rate) {
        if (rate == null) return BigDecimal.ZERO;
        return base.multiply(rate)
                   .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    private Map<String, BigDecimal> loadDeductionRates() {
        return deductionRepository.findAll().stream()
                .collect(Collectors.toMap(
                        Deduction::getDeductionName,
                        Deduction::getPercentage,
                        (a, b) -> a));
    }

    private void validateRequiredDeductions(Map<String, BigDecimal> rates) {
        List<String> required = List.of(EMPLOYEE_TAX, PENSION, MEDICAL, OTHERS, HOUSE, TRANSPORT);
        List<String> missing  = required.stream()
                .filter(name -> !rates.containsKey(name))
                .collect(Collectors.toList());
        if (!missing.isEmpty()) {
            throw new BadRequestException(
                    "Cannot process payroll: missing deduction configuration for: " + missing +
                    ". Please configure all required deductions first");
        }
    }

    private void createPayslipMessage(Payslip payslip) {
        Employee emp = payslip.getEmployee();
        String monthName = Month.of(payslip.getMonth()).name();
        String message = String.format(
                "Dear %s Your salary of %s/%d from %s %s has been credited to your %s account Successfully.",
                emp.getFirstName(),
                monthName.substring(0, 1) + monthName.substring(1).toLowerCase(),
                payslip.getYear(),
                institutionName,
                payslip.getNetSalary().toPlainString(),
                emp.getCode()
        );

        Message msg = Message.builder()
                .employee(emp)
                .message(message)
                .month(payslip.getMonth())
                .year(payslip.getYear())
                .sentAt(LocalDateTime.now())
                .build();

        messageRepository.save(msg);
        log.info("Notification message created for employee {}", emp.getCode());
    }

    private PayslipResponse mapToResponse(Payslip p) {
        BigDecimal totalDeductions = p.getEmployeeTax()
                .add(p.getPension())
                .add(p.getMedicalInsurance())
                .add(p.getOthers());

        return PayslipResponse.builder()
                .id(p.getId())
                .employeeId(p.getEmployee().getId())
                .employeeCode(p.getEmployee().getCode())
                .employeeName(p.getEmployee().getFirstName() + " " + p.getEmployee().getLastName())
                .month(p.getMonth())
                .year(p.getYear())
                .baseSalary(p.getBaseSalary())
                .houseAmount(p.getHouseAmount())
                .transportAmount(p.getTransportAmount())
                .grossSalary(p.getGrossSalary())
                .employeeTax(p.getEmployeeTax())
                .pension(p.getPension())
                .medicalInsurance(p.getMedicalInsurance())
                .others(p.getOthers())
                .totalDeductions(totalDeductions)
                .netSalary(p.getNetSalary())
                .status(p.getStatus())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
