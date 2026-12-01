package com.fitfair.controller;

import com.fitfair.dto.ApiResponse;
import com.fitfair.dto.MembershipDto;
import com.fitfair.dto.MembershipHistoryDto;
import com.fitfair.entity.User;
import com.fitfair.service.AuthService;
import com.fitfair.service.MembershipService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/memberships")
public class MembershipController {

    private final MembershipService membershipService;
    private final AuthService authService;

    public MembershipController(MembershipService membershipService, AuthService authService) {
        this.membershipService = membershipService;
        this.authService = authService;
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<MembershipDto>> getMyActiveMembership() {
        User currentUser = getAuthenticatedUser();
        MembershipDto membership = membershipService.getMyMembership(currentUser);
        return ResponseEntity.ok(ApiResponse.success("Active membership retrieved", membership));
    }

    @GetMapping("/my-all")
    public ResponseEntity<ApiResponse<List<MembershipDto>>> getMyAllMemberships() {
        User currentUser = getAuthenticatedUser();
        List<MembershipDto> memberships = membershipService.getMyMemberships(currentUser);
        return ResponseEntity.ok(ApiResponse.success("User memberships retrieved", memberships));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MembershipDto>> getMembershipById(@PathVariable Long id) {
        User currentUser = getAuthenticatedUser();
        MembershipDto membership = membershipService.getMembershipById(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Membership details retrieved", membership));
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<ApiResponse<List<MembershipHistoryDto>>> getMembershipHistory(@PathVariable Long id) {
        User currentUser = getAuthenticatedUser();
        List<MembershipHistoryDto> history = membershipService.getMembershipHistory(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Membership history retrieved", history));
    }

    private User getAuthenticatedUser() {
        User user = authService.getCurrentAuthenticatedUser();
        if (user == null) {
            throw new org.springframework.security.access.AccessDeniedException("Authentication required");
        }
        return user;
    }
}
