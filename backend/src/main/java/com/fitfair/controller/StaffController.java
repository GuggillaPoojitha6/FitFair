package com.fitfair.controller;

import com.fitfair.dto.*;
import com.fitfair.entity.User;
import com.fitfair.service.AuthService;
import com.fitfair.service.DashboardService;
import com.fitfair.service.DisputeService;
import com.fitfair.service.FreezeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/staff")
@PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
public class StaffController {

    private final FreezeService freezeService;
    private final DisputeService disputeService;
    private final DashboardService dashboardService;
    private final AuthService authService;

    public StaffController(FreezeService freezeService,
                           DisputeService disputeService,
                           DashboardService dashboardService,
                           AuthService authService) {
        this.freezeService = freezeService;
        this.disputeService = disputeService;
        this.dashboardService = dashboardService;
        this.authService = authService;
    }

    @GetMapping("/freezes/pending")
    public ResponseEntity<ApiResponse<List<FreezeRequestResponseDto>>> getPendingRequests() {
        List<FreezeRequestResponseDto> pending = freezeService.getPendingRequests();
        return ResponseEntity.ok(ApiResponse.success("Pending freeze requests", pending));
    }

    @GetMapping("/freezes")
    public ResponseEntity<ApiResponse<List<FreezeRequestResponseDto>>> getAllRequests() {
        List<FreezeRequestResponseDto> all = freezeService.getAllRequests();
        return ResponseEntity.ok(ApiResponse.success("All freeze requests", all));
    }

    @GetMapping("/freezes/{id}")
    public ResponseEntity<ApiResponse<FreezeRequestResponseDto>> getRequestById(@PathVariable Long id) {
        User staff = getAuthenticatedUser();
        FreezeRequestResponseDto request = freezeService.getRequestById(id, staff);
        return ResponseEntity.ok(ApiResponse.success("Freeze request details", request));
    }

    @PostMapping("/freezes/{id}/approve")
    public ResponseEntity<ApiResponse<FreezeRequestResponseDto>> approveFreeze(
            @PathVariable Long id,
            @RequestBody(required = false) FreezeDecisionDto decisionDto) {
        User staff = getAuthenticatedUser();
        FreezeRequestResponseDto approved = freezeService.approveRequest(id, decisionDto, staff);
        return ResponseEntity.ok(ApiResponse.success("Freeze request approved and membership extended successfully", approved));
    }

    @PostMapping("/freezes/{id}/reject")
    public ResponseEntity<ApiResponse<FreezeRequestResponseDto>> rejectFreeze(
            @PathVariable Long id,
            @RequestBody FreezeDecisionDto decisionDto) {
        User staff = getAuthenticatedUser();
        FreezeRequestResponseDto rejected = freezeService.rejectRequest(id, decisionDto, staff);
        return ResponseEntity.ok(ApiResponse.success("Freeze request rejected", rejected));
    }

    @GetMapping("/disputes")
    public ResponseEntity<ApiResponse<List<DisputeResponseDto>>> getAllDisputes() {
        List<DisputeResponseDto> disputes = disputeService.getAllDisputes();
        return ResponseEntity.ok(ApiResponse.success("Gym disputes list", disputes));
    }

    @PostMapping("/disputes/{id}/assign")
    public ResponseEntity<ApiResponse<DisputeResponseDto>> assignDispute(@PathVariable Long id) {
        User staff = getAuthenticatedUser();
        DisputeResponseDto assigned = disputeService.assignToStaff(id, staff);
        return ResponseEntity.ok(ApiResponse.success("Dispute assigned to staff member", assigned));
    }

    @PostMapping("/disputes/{id}/resolve")
    public ResponseEntity<ApiResponse<DisputeResponseDto>> resolveDispute(
            @PathVariable Long id,
            @Valid @RequestBody DisputeResolveDto dto) {
        User staff = getAuthenticatedUser();
        DisputeResponseDto resolved = disputeService.resolveDispute(id, dto, staff);
        return ResponseEntity.ok(ApiResponse.success("Dispute resolved successfully", resolved));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardStatsDto>> getDashboardStats() {
        DashboardStatsDto stats = dashboardService.getDashboardStats();
        return ResponseEntity.ok(ApiResponse.success("Staff dashboard statistics", stats));
    }

    private User getAuthenticatedUser() {
        User user = authService.getCurrentAuthenticatedUser();
        if (user == null) {
            throw new org.springframework.security.access.AccessDeniedException("Authentication required");
        }
        return user;
    }
}
