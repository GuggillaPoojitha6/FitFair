package com.fitfair.controller;

import com.fitfair.dto.*;
import com.fitfair.entity.User;
import com.fitfair.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final DashboardService dashboardService;
    private final AuthService authService;
    private final MembershipService membershipService;
    private final FreezePolicyService policyService;

    public AdminController(DashboardService dashboardService,
                           AuthService authService,
                           MembershipService membershipService,
                           FreezePolicyService policyService) {
        this.dashboardService = dashboardService;
        this.authService = authService;
        this.membershipService = membershipService;
        this.policyService = policyService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardStatsDto>> getDashboardStats() {
        DashboardStatsDto stats = dashboardService.getDashboardStats();
        return ResponseEntity.ok(ApiResponse.success("System statistics", stats));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserDto>>> getAllUsers() {
        List<UserDto> users = authService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success("All registered users", users));
    }

    @PostMapping("/staff")
    public ResponseEntity<ApiResponse<UserDto>> createStaff(@Valid @RequestBody RegisterRequest request) {
        UserDto staff = authService.createStaff(request);
        return new ResponseEntity<>(ApiResponse.success("Staff account created successfully", staff), HttpStatus.CREATED);
    }

    @PostMapping("/users/{id}/toggle-active")
    public ResponseEntity<ApiResponse<UserDto>> toggleUserActive(@PathVariable Long id) {
        UserDto updated = authService.toggleUserActive(id);
        return ResponseEntity.ok(ApiResponse.success("User active status updated", updated));
    }

    @GetMapping("/memberships")
    public ResponseEntity<ApiResponse<List<MembershipDto>>> getAllMemberships() {
        List<MembershipDto> memberships = membershipService.getAllMemberships();
        return ResponseEntity.ok(ApiResponse.success("All memberships", memberships));
    }

    @GetMapping("/policies")
    public ResponseEntity<ApiResponse<FreezePolicyDto>> getPolicy() {
        FreezePolicyDto policy = policyService.getPolicyDto();
        return ResponseEntity.ok(ApiResponse.success("Current freeze policy", policy));
    }

    @PutMapping("/policies")
    public ResponseEntity<ApiResponse<FreezePolicyDto>> updatePolicy(@Valid @RequestBody FreezePolicyDto dto) {
        User admin = authService.getCurrentAuthenticatedUser();
        FreezePolicyDto updated = policyService.updatePolicy(dto, admin);
        return ResponseEntity.ok(ApiResponse.success("Freeze policy updated successfully", updated));
    }

    @GetMapping("/audit-history")
    public ResponseEntity<ApiResponse<List<MembershipHistoryDto>>> getAuditHistory() {
        List<MembershipHistoryDto> history = membershipService.getAllAuditHistory();
        return ResponseEntity.ok(ApiResponse.success("System-wide membership audit history", history));
    }
}
