package rw.gov.erp.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import rw.gov.erp.dto.request.EmployeeRequest;
import rw.gov.erp.dto.request.EmploymentRequest;
import rw.gov.erp.dto.response.ApiResponse;
import rw.gov.erp.dto.response.EmployeeResponse;
import rw.gov.erp.dto.response.EmploymentResponse;
import rw.gov.erp.security.UserPrincipal;
import rw.gov.erp.service.EmployeeService;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
@Tag(name = "Employee Management", description = "Manage employee personal and employment information")
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Create employee", description = "Register a new employee (MANAGER only)")
    public ResponseEntity<ApiResponse<EmployeeResponse>> createEmployee(
            @Valid @RequestBody EmployeeRequest request) {
        EmployeeResponse response = employeeService.createEmployee(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Employee created successfully", response));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Get all employees", description = "Retrieve all employees (MANAGER, ADMIN)")
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> getAllEmployees() {
        return ResponseEntity.ok(ApiResponse.success("Employees retrieved successfully",
                employeeService.getAllEmployees()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN') or (hasRole('EMPLOYEE') and #currentUser.employeeId == #id)")
    @Operation(summary = "Get employee by ID", description = "Employees can only view their own profile")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getEmployeeById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ApiResponse.success("Employee retrieved successfully",
                employeeService.getEmployeeById(id)));
    }

    @GetMapping("/code/{code}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN') or (hasRole('EMPLOYEE') and #currentUser.employeeCode == #code)")
    @Operation(summary = "Get employee by code")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getEmployeeByCode(
            @PathVariable String code,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ApiResponse.success("Employee retrieved successfully",
                employeeService.getEmployeeByCode(code)));
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get my profile", description = "Returns the authenticated employee's own profile")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getMyProfile(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved successfully",
                employeeService.getEmployeeById(currentUser.getEmployeeId())));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Update employee", description = "Update employee personal information (MANAGER only)")
    public ResponseEntity<ApiResponse<EmployeeResponse>> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Employee updated successfully",
                employeeService.updateEmployee(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete employee", description = "Delete employee record (ADMIN only)")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.ok(ApiResponse.success("Employee deleted successfully"));
    }

    // ── Employment endpoints ──────────────────────────────────────────────────

    @PostMapping("/{id}/employment")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Add employment details", description = "Add professional employment record (MANAGER only)")
    public ResponseEntity<ApiResponse<EmploymentResponse>> addEmployment(
            @PathVariable Long id,
            @Valid @RequestBody EmploymentRequest request) {
        EmploymentResponse response = employeeService.addEmployment(id, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Employment details added successfully", response));
    }

    @GetMapping("/{id}/employment")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN') or (hasRole('EMPLOYEE') and #currentUser.employeeId == #id)")
    @Operation(summary = "Get employment details")
    public ResponseEntity<ApiResponse<EmploymentResponse>> getEmployment(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ApiResponse.success("Employment details retrieved successfully",
                employeeService.getEmploymentByEmployeeId(id)));
    }

    @PutMapping("/{id}/employment")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Update employment details", description = "Update employment details (MANAGER only)")
    public ResponseEntity<ApiResponse<EmploymentResponse>> updateEmployment(
            @PathVariable Long id,
            @Valid @RequestBody EmploymentRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Employment details updated successfully",
                employeeService.updateEmployment(id, request)));
    }
}
