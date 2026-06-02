package rw.gov.erp.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import rw.gov.erp.dto.request.PayrollRequest;
import rw.gov.erp.exception.BadRequestException;
import rw.gov.erp.dto.response.ApiResponse;
import rw.gov.erp.dto.response.PayslipResponse;
import rw.gov.erp.security.UserPrincipal;
import rw.gov.erp.service.PayrollService;

import java.util.List;

@RestController
@RequestMapping("/api/payroll")
@RequiredArgsConstructor
@Tag(name = "Payroll Management", description = "Process, approve and view payslips")
public class PayrollController {

    private final PayrollService payrollService;

    @PostMapping("/process")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(
        summary = "Process payroll",
        description = "Compute and generate payslips for all active employees for a given month/year (MANAGER only)"
    )
    public ResponseEntity<ApiResponse<List<PayslipResponse>>> processPayroll(
            @Valid @RequestBody PayrollRequest request) {
        List<PayslipResponse> payslips = payrollService.processPayroll(request);
        return ResponseEntity.ok(ApiResponse.success(
                "Payroll processed successfully. " + payslips.size() + " payslip(s) generated", payslips));
    }

    @PostMapping("/approve/{month}/{year}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Approve payroll",
        description = "Approve all pending payslips for a given month/year, updating status to PAID (ADMIN only)"
    )
    public ResponseEntity<ApiResponse<List<PayslipResponse>>> approvePayroll(
            @PathVariable Integer month,
            @PathVariable Integer year) {
        List<PayslipResponse> approved = payrollService.approvePayroll(month, year);
        return ResponseEntity.ok(ApiResponse.success(
                "Payroll approved. " + approved.size() + " payslip(s) updated to PAID", approved));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Get all payslips", description = "Retrieve all payslips (MANAGER, ADMIN)")
    public ResponseEntity<ApiResponse<List<PayslipResponse>>> getAllPayslips() {
        return ResponseEntity.ok(ApiResponse.success("Payslips retrieved successfully",
                payrollService.getAllPayslips()));
    }

    @GetMapping("/{month}/{year}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Get payslips by month/year")
    public ResponseEntity<ApiResponse<List<PayslipResponse>>> getByMonthYear(
            @PathVariable Integer month,
            @PathVariable Integer year) {
        return ResponseEntity.ok(ApiResponse.success("Payslips retrieved successfully",
                payrollService.getPayslipsByMonthAndYear(month, year)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Get payslip by ID")
    public ResponseEntity<ApiResponse<PayslipResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Payslip retrieved successfully",
                payrollService.getPayslipById(id)));
    }

    @GetMapping("/my-payslips")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get my payslips", description = "Authenticated employee views their own payslips")
    public ResponseEntity<ApiResponse<List<PayslipResponse>>> getMyPayslips(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ApiResponse.success("Your payslips retrieved successfully",
                payrollService.getPayslipsByEmployee(currentUser.getEmployeeId())));
    }

    @GetMapping("/my-payslips/pending")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get my pending payslips",
               description = "Authenticated employee views their own pending (unprocessed) payslips")
    public ResponseEntity<ApiResponse<List<PayslipResponse>>> getMyPendingPayslips(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ApiResponse.success("Pending payslips retrieved successfully",
                payrollService.getPendingPayslipsByEmployee(currentUser.getEmployeeId())));
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN') or (hasRole('EMPLOYEE') and #currentUser.employeeId == #employeeId)")
    @Operation(summary = "Get payslips by employee", description = "View payslips for a specific employee")
    public ResponseEntity<ApiResponse<List<PayslipResponse>>> getByEmployee(
            @PathVariable Long employeeId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ApiResponse.success("Payslips retrieved successfully",
                payrollService.getPayslipsByEmployee(employeeId)));
    }

    @GetMapping("/{id}/download")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN') or hasRole('EMPLOYEE')")
    @Operation(summary = "Download payslip", description = "Retrieve full payslip details for download/view")
    public ResponseEntity<ApiResponse<PayslipResponse>> downloadPayslip(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        PayslipResponse payslip = payrollService.getPayslipById(id);

        // Employees can only download their own payslips
        boolean isEmployee = currentUser.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_EMPLOYEE"));
        if (isEmployee && !payslip.getEmployeeId().equals(currentUser.getEmployeeId())) {
            throw new BadRequestException("You are not authorized to download this payslip");
        }

        return ResponseEntity.ok(ApiResponse.success("Payslip downloaded successfully", payslip));
    }
}
