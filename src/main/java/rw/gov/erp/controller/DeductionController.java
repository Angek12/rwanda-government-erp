package rw.gov.erp.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import rw.gov.erp.dto.request.DeductionRequest;
import rw.gov.erp.dto.response.ApiResponse;
import rw.gov.erp.dto.response.DeductionResponse;
import rw.gov.erp.service.DeductionService;

import java.util.List;

@RestController
@RequestMapping("/api/deductions")
@RequiredArgsConstructor
@Tag(name = "Deduction Management", description = "Manage payroll deduction rates")
public class DeductionController {

    private final DeductionService deductionService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create deduction", description = "Add a new deduction type and percentage (ADMIN only)")
    public ResponseEntity<ApiResponse<DeductionResponse>> create(
            @Valid @RequestBody DeductionRequest request) {
        DeductionResponse response = deductionService.createDeduction(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Deduction created successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all deductions", description = "Retrieve all deduction configurations")
    public ResponseEntity<ApiResponse<List<DeductionResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Deductions retrieved successfully",
                deductionService.getAllDeductions()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get deduction by ID")
    public ResponseEntity<ApiResponse<DeductionResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Deduction retrieved successfully",
                deductionService.getDeductionById(id)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update deduction", description = "Modify deduction name or percentage (ADMIN only)")
    public ResponseEntity<ApiResponse<DeductionResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody DeductionRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Deduction updated successfully",
                deductionService.updateDeduction(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete deduction", description = "Remove a deduction configuration (ADMIN only)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        deductionService.deleteDeduction(id);
        return ResponseEntity.ok(ApiResponse.success("Deduction deleted successfully"));
    }
}
