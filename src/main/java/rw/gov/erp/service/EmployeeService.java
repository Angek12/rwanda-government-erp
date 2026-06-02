package rw.gov.erp.service;

import rw.gov.erp.dto.request.EmployeeRequest;
import rw.gov.erp.dto.request.EmploymentRequest;
import rw.gov.erp.dto.response.EmployeeResponse;
import rw.gov.erp.dto.response.EmploymentResponse;

import java.util.List;

public interface EmployeeService {
    EmployeeResponse createEmployee(EmployeeRequest request);
    EmployeeResponse getEmployeeById(Long id);
    EmployeeResponse getEmployeeByCode(String code);
    List<EmployeeResponse> getAllEmployees();
    EmployeeResponse updateEmployee(Long id, EmployeeRequest request);
    void deleteEmployee(Long id);

    EmploymentResponse addEmployment(Long employeeId, EmploymentRequest request);
    EmploymentResponse getEmploymentByEmployeeId(Long employeeId);
    EmploymentResponse updateEmployment(Long employeeId, EmploymentRequest request);
}
