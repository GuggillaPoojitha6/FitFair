package com.fitfair.controller;

import com.fitfair.dto.ApiResponse;
import com.fitfair.dto.FreezePolicyDto;
import com.fitfair.dto.FreezeRequestCreateDto;
import com.fitfair.dto.FreezeRequestResponseDto;
import com.fitfair.entity.User;
import com.fitfair.service.AuthService;
import com.fitfair.service.FreezePolicyService;
import com.fitfair.service.FreezeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/freezes")
public class FreezeController {

    private final FreezeService freezeService;
    private final AuthService authService;
    private final FreezePolicyService policyService;

    public FreezeController(FreezeService freezeService, AuthService authService, FreezePolicyService policyService) {
        this.freezeService = freezeService;
        this.authService = authService;
        this.policyService = policyService;
    }

    @PostMapping
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<ApiResponse<FreezeRequestResponseDto>> createFreezeRequest(
            @Valid @RequestBody FreezeRequestCreateDto dto) {
        User currentUser = getAuthenticatedUser();
        FreezeRequestResponseDto response = freezeService.createFreezeRequest(dto, currentUser);
        return new ResponseEntity<>(ApiResponse.success("Freeze request submitted successfully", response), HttpStatus.CREATED);
    }

    @GetMapping("/my-requests")
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<ApiResponse<List<FreezeRequestResponseDto>>> getMyRequests() {
        User currentUser = getAuthenticatedUser();
        List<FreezeRequestResponseDto> requests = freezeService.getMyRequests(currentUser);
        return ResponseEntity.ok(ApiResponse.success("My freeze requests", requests));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FreezeRequestResponseDto>> getRequestById(@PathVariable Long id) {
        User currentUser = getAuthenticatedUser();
        FreezeRequestResponseDto request = freezeService.getRequestById(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Freeze request details", request));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<ApiResponse<FreezeRequestResponseDto>> cancelRequest(@PathVariable Long id) {
        User currentUser = getAuthenticatedUser();
        FreezeRequestResponseDto cancelled = freezeService.cancelRequest(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Freeze request cancelled successfully", cancelled));
    }

    @GetMapping("/policy")
    public ResponseEntity<ApiResponse<FreezePolicyDto>> getPolicy() {
        FreezePolicyDto policy = policyService.getPolicyDto();
        return ResponseEntity.ok(ApiResponse.success("Current freeze policy", policy));
    }

    private User getAuthenticatedUser() {
        User user = authService.getCurrentAuthenticatedUser();
        if (user == null) {
            throw new org.springframework.security.access.AccessDeniedException("Authentication required");
        }
        return user;
    }
}
