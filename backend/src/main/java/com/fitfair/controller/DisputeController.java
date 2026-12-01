package com.fitfair.controller;

import com.fitfair.dto.ApiResponse;
import com.fitfair.dto.DisputeCreateDto;
import com.fitfair.dto.DisputeResponseDto;
import com.fitfair.entity.User;
import com.fitfair.service.AuthService;
import com.fitfair.service.DisputeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/disputes")
public class DisputeController {

    private final DisputeService disputeService;
    private final AuthService authService;

    public DisputeController(DisputeService disputeService, AuthService authService) {
        this.disputeService = disputeService;
        this.authService = authService;
    }

    @PostMapping
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<ApiResponse<DisputeResponseDto>> createDispute(@Valid @RequestBody DisputeCreateDto dto) {
        User currentUser = getAuthenticatedUser();
        DisputeResponseDto dispute = disputeService.createDispute(dto, currentUser);
        return new ResponseEntity<>(ApiResponse.success("Dispute raised successfully", dispute), HttpStatus.CREATED);
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('MEMBER')")
    public ResponseEntity<ApiResponse<List<DisputeResponseDto>>> getMyDisputes() {
        User currentUser = getAuthenticatedUser();
        List<DisputeResponseDto> disputes = disputeService.getMyDisputes(currentUser);
        return ResponseEntity.ok(ApiResponse.success("My disputes", disputes));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DisputeResponseDto>> getDisputeById(@PathVariable Long id) {
        User currentUser = getAuthenticatedUser();
        DisputeResponseDto dispute = disputeService.getDisputeById(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Dispute details", dispute));
    }

    private User getAuthenticatedUser() {
        User user = authService.getCurrentAuthenticatedUser();
        if (user == null) {
            throw new org.springframework.security.access.AccessDeniedException("Authentication required");
        }
        return user;
    }
}
