package com.fitfair.service;

import com.fitfair.dto.DisputeCreateDto;
import com.fitfair.dto.DisputeResolveDto;
import com.fitfair.dto.DisputeResponseDto;
import com.fitfair.entity.Dispute;
import com.fitfair.entity.FreezeRequest;
import com.fitfair.entity.Membership;
import com.fitfair.entity.User;
import com.fitfair.enums.DisputeStatus;
import com.fitfair.enums.Role;
import com.fitfair.exception.BadRequestException;
import com.fitfair.exception.ForbiddenException;
import com.fitfair.repository.DisputeRepository;
import com.fitfair.repository.FreezeRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DisputeServiceTest {

    @Mock
    private DisputeRepository disputeRepository;

    @Mock
    private FreezeRequestRepository freezeRequestRepository;

    @InjectMocks
    private DisputeService disputeService;

    private User member;
    private User otherMember;
    private User staff;
    private FreezeRequest freezeRequest;

    @BeforeEach
    void setUp() {
        member = new User("johndoe", "pass", "John Doe", "john@example.com", "123", Role.ROLE_MEMBER);
        member.setId(1L);

        otherMember = new User("alice", "pass", "Alice", "alice@example.com", "456", Role.ROLE_MEMBER);
        otherMember.setId(2L);

        staff = new User("staff1", "pass", "Staff Member", "staff@example.com", "789", Role.ROLE_STAFF);
        staff.setId(3L);

        Membership membership = new Membership("MEM-01", member, "Gold", LocalDate.now(), LocalDate.now().plusYears(1));
        membership.setId(10L);

        freezeRequest = new FreezeRequest("FRZ-001", member, membership, LocalDate.now().plusDays(2), LocalDate.now().plusDays(8), 7, "Trip", null);
        freezeRequest.setId(50L);
    }

    @Test
    @DisplayName("Member successfully raises a dispute on their freeze request")
    void testCreateDispute_Success() {
        when(freezeRequestRepository.findById(50L)).thenReturn(Optional.of(freezeRequest));
        when(disputeRepository.save(any(Dispute.class))).thenAnswer(i -> {
            Dispute d = i.getArgument(0);
            d.setId(100L);
            return d;
        });

        DisputeCreateDto dto = new DisputeCreateDto(50L, "Incorrect freeze calculation", "Expected 7 days extended");
        DisputeResponseDto response = disputeService.createDispute(dto, member);

        assertNotNull(response);
        assertEquals("Incorrect freeze calculation", response.getTitle());
        assertEquals(DisputeStatus.OPEN, response.getStatus());
        assertEquals(member.getId(), response.getMemberId());
    }

    @Test
    @DisplayName("Member cannot dispute another member's freeze request")
    void testCreateDispute_ForbiddenOnOtherMemberRequest() {
        when(freezeRequestRepository.findById(50L)).thenReturn(Optional.of(freezeRequest));

        DisputeCreateDto dto = new DisputeCreateDto(50L, "Title", "Desc");
        // otherMember tries to dispute member's request
        assertThrows(ForbiddenException.class, () -> disputeService.createDispute(dto, otherMember));
        verify(disputeRepository, never()).save(any());
    }

    @Test
    @DisplayName("Staff successfully resolves dispute with mandatory remarks")
    void testResolveDispute_Success() {
        Dispute dispute = new Dispute("DSP-001", member, freezeRequest, "Wrong date", "Please check");
        dispute.setId(75L);
        dispute.setStatus(DisputeStatus.OPEN);

        when(disputeRepository.findById(75L)).thenReturn(Optional.of(dispute));
        when(disputeRepository.save(any(Dispute.class))).thenAnswer(i -> i.getArgument(0));

        DisputeResolveDto resolveDto = new DisputeResolveDto(DisputeStatus.RESOLVED, "Resolved: days adjusted by staff");
        DisputeResponseDto resolved = disputeService.resolveDispute(75L, resolveDto, staff);

        assertEquals(DisputeStatus.RESOLVED, resolved.getStatus());
        assertEquals("Resolved: days adjusted by staff", resolved.getResolutionRemarks());
        assertEquals(staff.getId(), resolved.getAssignedStaffId());
    }

    @Test
    @DisplayName("Resolving dispute fails if remarks are missing")
    void testResolveDispute_MissingRemarksThrowsException() {
        Dispute dispute = new Dispute("DSP-001", member, freezeRequest, "Wrong date", "Please check");
        dispute.setId(75L);
        dispute.setStatus(DisputeStatus.OPEN);

        when(disputeRepository.findById(75L)).thenReturn(Optional.of(dispute));

        DisputeResolveDto resolveDto = new DisputeResolveDto(DisputeStatus.RESOLVED, "  ");
        assertThrows(BadRequestException.class, () -> disputeService.resolveDispute(75L, resolveDto, staff));
    }
}
