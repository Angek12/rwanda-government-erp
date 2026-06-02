package rw.gov.erp.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import rw.gov.erp.entity.Deduction;
import rw.gov.erp.entity.Employee;
import rw.gov.erp.entity.Employment;
import rw.gov.erp.entity.User;
import rw.gov.erp.enums.EmployeeStatus;
import rw.gov.erp.enums.Role;
import rw.gov.erp.enums.UserStatus;
import rw.gov.erp.repository.DeductionRepository;
import rw.gov.erp.repository.EmployeeRepository;
import rw.gov.erp.repository.EmploymentRepository;
import rw.gov.erp.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final DeductionRepository deductionRepository;
    private final EmployeeRepository employeeRepository;
    private final EmploymentRepository employmentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedDeductions();
        seedSystemUsers();
    }

    private void seedDeductions() {
        if (deductionRepository.count() > 0) {
            log.info("Deductions already seeded, skipping...");
            return;
        }

        List<Deduction> deductions = List.of(
            Deduction.builder().deductionName("EmployeeTax").percentage(new BigDecimal("30")).build(),
            Deduction.builder().deductionName("Pension").percentage(new BigDecimal("6")).build(),
            Deduction.builder().deductionName("MedicalInsurance").percentage(new BigDecimal("5")).build(),
            Deduction.builder().deductionName("Others").percentage(new BigDecimal("5")).build(),
            Deduction.builder().deductionName("House").percentage(new BigDecimal("14")).build(),
            Deduction.builder().deductionName("Transport").percentage(new BigDecimal("14")).build()
        );

        deductionRepository.saveAll(deductions);
        log.info("Default deductions seeded successfully: EmployeeTax(30%), Pension(6%), " +
                 "MedicalInsurance(5%), Others(5%), House(14%), Transport(14%)");
    }

    private void seedSystemUsers() {
        if (userRepository.count() > 0) {
            log.info("System users already seeded, skipping...");
            return;
        }

        // Admin user
        Employee adminEmployee = createEmployee("EMP001", "System", "Admin",
                "admin@gov.rw", "+250780000001", LocalDate.of(1980, 1, 1), "Kigali");
        createEmployment(adminEmployee, "ICT", "System Administrator",
                new BigDecimal("500000"), EmployeeStatus.ACTIVE, LocalDate.of(2020, 1, 1));
        createUser(adminEmployee, "Admin@1234", Role.ROLE_ADMIN);

        // Manager user
        Employee managerEmployee = createEmployee("EMP002", "HR", "Manager",
                "manager@gov.rw", "+250780000002", LocalDate.of(1985, 6, 15), "Kigali");
        createEmployment(managerEmployee, "Human Resources", "HR Manager",
                new BigDecimal("400000"), EmployeeStatus.ACTIVE, LocalDate.of(2021, 3, 1));
        createUser(managerEmployee, "Manager@1234", Role.ROLE_MANAGER);

        log.info("System users seeded:");
        log.info("  ADMIN   -> email: admin@gov.rw     | password: Admin@1234");
        log.info("  MANAGER -> email: manager@gov.rw   | password: Manager@1234");
    }

    private Employee createEmployee(String code, String firstName, String lastName,
                                     String email, String mobile, LocalDate dob, String district) {
        Employee emp = Employee.builder()
                .code(code)
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .mobile(mobile)
                .dateOfBirth(dob)
                .district(district)
                .build();
        return employeeRepository.save(emp);
    }

    private void createEmployment(Employee employee, String dept, String position,
                                   BigDecimal salary, EmployeeStatus status, LocalDate joiningDate) {
        Employment employment = Employment.builder()
                .employee(employee)
                .department(dept)
                .position(position)
                .baseSalary(salary)
                .status(status)
                .joiningDate(joiningDate)
                .build();
        employmentRepository.save(employment);
    }

    private void createUser(Employee employee, String password, Role role) {
        User user = User.builder()
                .employee(employee)
                .email(employee.getEmail())
                .password(passwordEncoder.encode(password))
                .role(role)
                .status(UserStatus.ACTIVE)
                .build();
        userRepository.save(user);
    }
}
