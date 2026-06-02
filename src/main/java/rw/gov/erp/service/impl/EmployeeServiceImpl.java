package rw.gov.erp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rw.gov.erp.dto.request.EmployeeRequest;
import rw.gov.erp.dto.request.EmploymentRequest;
import rw.gov.erp.dto.response.EmployeeResponse;
import rw.gov.erp.dto.response.EmploymentResponse;
import rw.gov.erp.entity.Employee;
import rw.gov.erp.entity.Employment;
import rw.gov.erp.exception.BadRequestException;
import rw.gov.erp.exception.ConflictException;
import rw.gov.erp.exception.ResourceNotFoundException;
import rw.gov.erp.repository.EmployeeRepository;
import rw.gov.erp.repository.EmploymentRepository;
import rw.gov.erp.service.EmployeeService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmploymentRepository employmentRepository;

    @Override
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        log.info("Creating new employee with email: {}", request.getEmail());

        if (employeeRepository.existsByEmail(request.getEmail())) {
            log.error("Employee creation failed: email '{}' already exists", request.getEmail());
            throw new ConflictException("An employee with email '" + request.getEmail() + "' already exists");
        }
        if (employeeRepository.existsByMobile(request.getMobile())) {
            log.error("Employee creation failed: mobile '{}' already exists", request.getMobile());
            throw new ConflictException("An employee with mobile '" + request.getMobile() + "' already exists");
        }

        String code = generateEmployeeCode();

        Employee employee = Employee.builder()
                .code(code)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .mobile(request.getMobile())
                .dateOfBirth(request.getDateOfBirth())
                .district(request.getDistrict())
                .build();

        Employee saved = employeeRepository.save(employee);
        log.info("Employee created successfully with code: {}", code);
        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {
        Employee employee = findEmployeeById(id);
        EmployeeResponse response = mapToResponse(employee);
        employmentRepository.findByEmployeeId(id).ifPresent(emp ->
                response.setEmployment(mapEmploymentToResponse(emp)));
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeByCode(String code) {
        Employee employee = employeeRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "code", code));
        EmployeeResponse response = mapToResponse(employee);
        employmentRepository.findByEmployeeId(employee.getId()).ifPresent(emp ->
                response.setEmployment(mapEmploymentToResponse(emp)));
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(emp -> {
                    EmployeeResponse response = mapToResponse(emp);
                    employmentRepository.findByEmployeeId(emp.getId()).ifPresent(
                            employment -> response.setEmployment(mapEmploymentToResponse(employment)));
                    return response;
                })
                .collect(Collectors.toList());
    }

    @Override
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {
        Employee employee = findEmployeeById(id);

        if (!employee.getEmail().equals(request.getEmail()) &&
                employeeRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("An employee with email '" + request.getEmail() + "' already exists");
        }
        if (!employee.getMobile().equals(request.getMobile()) &&
                employeeRepository.existsByMobile(request.getMobile())) {
            throw new ConflictException("An employee with mobile '" + request.getMobile() + "' already exists");
        }

        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setEmail(request.getEmail());
        employee.setMobile(request.getMobile());
        employee.setDateOfBirth(request.getDateOfBirth());
        employee.setDistrict(request.getDistrict());

        Employee updated = employeeRepository.save(employee);
        log.info("Employee {} updated successfully", id);
        return mapToResponse(updated);
    }

    @Override
    public void deleteEmployee(Long id) {
        Employee employee = findEmployeeById(id);
        employeeRepository.delete(employee);
        log.info("Employee {} deleted successfully", id);
    }

    @Override
    public EmploymentResponse addEmployment(Long employeeId, EmploymentRequest request) {
        Employee employee = findEmployeeById(employeeId);

        if (employmentRepository.existsByEmployeeId(employeeId)) {
            throw new ConflictException("Employment record already exists for employee with ID " + employeeId +
                    ". Use update endpoint to modify existing employment details");
        }

        Employment employment = Employment.builder()
                .employee(employee)
                .department(request.getDepartment())
                .position(request.getPosition())
                .baseSalary(request.getBaseSalary())
                .status(request.getStatus())
                .joiningDate(request.getJoiningDate())
                .build();

        Employment saved = employmentRepository.save(employment);
        log.info("Employment record created for employee {}", employeeId);
        return mapEmploymentToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EmploymentResponse getEmploymentByEmployeeId(Long employeeId) {
        findEmployeeById(employeeId);
        Employment employment = employmentRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No employment record found for employee with ID: " + employeeId));
        return mapEmploymentToResponse(employment);
    }

    @Override
    public EmploymentResponse updateEmployment(Long employeeId, EmploymentRequest request) {
        findEmployeeById(employeeId);
        Employment employment = employmentRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No employment record found for employee with ID: " + employeeId));

        employment.setDepartment(request.getDepartment());
        employment.setPosition(request.getPosition());
        employment.setBaseSalary(request.getBaseSalary());
        employment.setStatus(request.getStatus());
        employment.setJoiningDate(request.getJoiningDate());

        Employment updated = employmentRepository.save(employment);
        log.info("Employment record updated for employee {}", employeeId);
        return mapEmploymentToResponse(updated);
    }

    private String generateEmployeeCode() {
        long count = employeeRepository.count() + 1;
        String code;
        do {
            code = String.format("EMP%03d", count++);
        } while (employeeRepository.existsByCode(code));
        return code;
    }

    private Employee findEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));
    }

    private EmployeeResponse mapToResponse(Employee employee) {
        return EmployeeResponse.builder()
                .id(employee.getId())
                .code(employee.getCode())
                .firstName(employee.getFirstName())
                .lastName(employee.getLastName())
                .email(employee.getEmail())
                .mobile(employee.getMobile())
                .dateOfBirth(employee.getDateOfBirth())
                .district(employee.getDistrict())
                .createdAt(employee.getCreatedAt())
                .build();
    }

    private EmploymentResponse mapEmploymentToResponse(Employment employment) {
        return EmploymentResponse.builder()
                .id(employment.getId())
                .department(employment.getDepartment())
                .position(employment.getPosition())
                .baseSalary(employment.getBaseSalary())
                .status(employment.getStatus())
                .joiningDate(employment.getJoiningDate())
                .build();
    }
}
