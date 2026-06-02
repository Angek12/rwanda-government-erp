package rw.gov.erp.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import rw.gov.erp.dto.response.ApiResponse;
import rw.gov.erp.dto.response.MessageResponse;
import rw.gov.erp.security.UserPrincipal;
import rw.gov.erp.service.MessageService;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
@Tag(name = "Messages", description = "View salary notification messages")
public class MessageController {

    private final MessageService messageService;

    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Get all messages", description = "Retrieve all salary notification messages (MANAGER, ADMIN)")
    public ResponseEntity<ApiResponse<List<MessageResponse>>> getAllMessages() {
        return ResponseEntity.ok(ApiResponse.success("Messages retrieved successfully",
                messageService.getAllMessages()));
    }

    @GetMapping("/my-messages")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get my messages", description = "View your own salary notification messages")
    public ResponseEntity<ApiResponse<List<MessageResponse>>> getMyMessages(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ApiResponse.success("Messages retrieved successfully",
                messageService.getMessagesByEmployee(currentUser.getEmployeeId())));
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN') or (hasRole('EMPLOYEE') and #currentUser.employeeId == #employeeId)")
    @Operation(summary = "Get messages by employee")
    public ResponseEntity<ApiResponse<List<MessageResponse>>> getMessagesByEmployee(
            @PathVariable Long employeeId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(ApiResponse.success("Messages retrieved successfully",
                messageService.getMessagesByEmployee(employeeId)));
    }

    @GetMapping("/{month}/{year}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Get messages by month/year")
    public ResponseEntity<ApiResponse<List<MessageResponse>>> getMessagesByMonthYear(
            @PathVariable Integer month,
            @PathVariable Integer year) {
        return ResponseEntity.ok(ApiResponse.success("Messages retrieved successfully",
                messageService.getMessagesByMonthAndYear(month, year)));
    }
}
