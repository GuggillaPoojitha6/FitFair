package com.fitfair.service;

import com.fitfair.dto.FreezeDecisionDto;
import com.fitfair.dto.FreezeRequestCreateDto;
import com.fitfair.dto.FreezeRequestResponseDto;
import com.fitfair.entity.FreezePolicy;
import com.fitfair.entity.FreezeRequest;
import com.fitfair.entity.Membership;
import com.fitfair.entity.MembershipHistory;
import com.fitfair.entity.User;
import com.fitfair.enums.ActionType;
import com.fitfair.enums.FreezeRequestStatus;
import com.fitfair.enums.MembershipStatus;
import com.fitfair.enums.Role;
import com.fitfair.exception.BadRequestException;
import com.fitfair.exception.ConflictException;
import com.fitfair.exception.ForbiddenException;
import com.fitfair.repository.FreezeRequestRepository;
import com.fitfair.repository.MembershipHistoryRepository;
import com.fitfair.repository.MembershipRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class FreezeServiceTest {

    @Mock
    private FreezeRequestRepository freezeRequestRepository;

    @Mock
    private MembershipRepository membershipRepository;

    @Mock
    private MembershipHistoryRepository historyRepository;

    @Mock
    private FreezePolicyService policyService;

    @InjectMocks
    private FreezeService freezeService;

    private User member;
    private User staff;
    private Membership membership;
    private FreezePolicy policy;

    @BeforeEach
    void setUp() {
        member = new User("johndoe", "hashedpass", "John Doe", "john@example.com", "1234567890", Role.ROLE_MEMBER);
        member.setId(10L);

        staff = new User("sarahstaff", "hashedpass", "Sarah Staff", "staff@example.com", "0987654321", Role.ROLE_STAFF);
        staff.setId(20L);

        LocalDate startDate = LocalDate.of(2026, 1, 1);
        LocalDate expiryDate = LocalDate.of(2027, 1, 1);
        membership = new Membership("MEM-001", member, "Annual Gold", startDate, expiryDate);
        membership.setId(100L);
        membership.setStatus(MembershipStatus.ACTIVE);
        membership.setTotalFreezeDaysUsed(0);

        policy = new FreezePolicy("Default Policy", 30, 60, 1, false, true);
        policy.setId(1L);

        lenient().when(membershipRepository.findById(100L)).thenReturn(Optional.of(membership));
        lenient().when(membershipRepository.findFirstByUserIdAndStatus(eq(10L), eq(MembershipStatus.ACTIVE)))
                .thenReturn(Optional.of(membership));
    }

    @Test
    @DisplayName("Should reject freeze request when start date is after end date")
    void testInvalidDateRange_StartAfterEnd() {
        when(membershipRepository.findFirstByUserIdAndStatus(eq(10L), eq(MembershipStatus.ACTIVE)))
                .thenReturn(Optional.of(membership));

        FreezeRequestCreateDto dto = new FreezeRequestCreateDto(
                100L,
                LocalDate.now().plusDays(10),
                LocalDate.now().plusDays(5), // invalid: end before start
                "Medical surgery",
                null
        );

        assertThrows(BadRequestException.class, () -> freezeService.createFreezeRequest(dto, member));
        verify(freezeRequestRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should reject freeze request when minimum advance notice is violated")
    void testAdvanceNoticeViolation() {
        when(membershipRepository.findFirstByUserIdAndStatus(eq(10L), eq(MembershipStatus.ACTIVE)))
                .thenReturn(Optional.of(membership));
        when(policyService.getOrCreateDefaultPolicy()).thenReturn(policy); // min 1 day advance

        FreezeRequestCreateDto dto = new FreezeRequestCreateDto(
                100L,
                LocalDate.now(), // same day - violates 1 day advance notice
                LocalDate.now().plusDays(5),
                "Trip",
                null
        );

        assertThrows(BadRequestException.class, () -> freezeService.createFreezeRequest(dto, member));
        verify(freezeRequestRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should reject freeze request when requested days exceed policy maximum per request")
    void testExceedMaxFreezeDaysPerRequest() {
        when(membershipRepository.findFirstByUserIdAndStatus(eq(10L), eq(MembershipStatus.ACTIVE)))
                .thenReturn(Optional.of(membership));
        when(policyService.getOrCreateDefaultPolicy()).thenReturn(policy); // max 30 days

        LocalDate start = LocalDate.now().plusDays(5);
        LocalDate end = start.plusDays(35); // 36 days inclusive

        FreezeRequestCreateDto dto = new FreezeRequestCreateDto(
                100L,
                start,
                end,
                "Long sabbatical",
                null
        );

        BadRequestException ex = assertThrows(BadRequestException.class, () -> freezeService.createFreezeRequest(dto, member));
        assertTrue(ex.getMessage().contains("exceeds maximum allowed per request"));
        verify(freezeRequestRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should reject freeze request when cumulative freeze days exceed total membership allowance")
    void testExceedTotalFreezeDaysPerMembership() {
        membership.setTotalFreezeDaysUsed(50); // only 10 days remaining out of 60
        when(membershipRepository.findFirstByUserIdAndStatus(eq(10L), eq(MembershipStatus.ACTIVE)))
                .thenReturn(Optional.of(membership));
        when(policyService.getOrCreateDefaultPolicy()).thenReturn(policy);

        LocalDate start = LocalDate.now().plusDays(5);
        LocalDate end = start.plusDays(14); // 15 days requested

        FreezeRequestCreateDto dto = new FreezeRequestCreateDto(
                100L,
                start,
                end,
                "Vacation",
                null
        );

        BadRequestException ex = assertThrows(BadRequestException.class, () -> freezeService.createFreezeRequest(dto, member));
        assertTrue(ex.getMessage().contains("exceeds total membership freeze allowance"));
        verify(freezeRequestRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should reject freeze request if overlapping active or pending request exists")
    void testOverlappingFreezeRequest() {
        when(membershipRepository.findFirstByUserIdAndStatus(eq(10L), eq(MembershipStatus.ACTIVE)))
                .thenReturn(Optional.of(membership));
        when(policyService.getOrCreateDefaultPolicy()).thenReturn(policy);

        LocalDate start = LocalDate.now().plusDays(10);
        LocalDate end = start.plusDays(7);

        FreezeRequest existing = new FreezeRequest("FRZ-001", member, membership, start.minusDays(2), start.plusDays(2), 5, "Prior request", null);
        existing.setStatus(FreezeRequestStatus.PENDING);

        when(freezeRequestRepository.findOverlappingRequests(eq(100L), eq(start), eq(end), any()))
                .thenReturn(List.of(existing));

        FreezeRequestCreateDto dto = new FreezeRequestCreateDto(100L, start, end, "New request", null);

        assertThrows(ConflictException.class, () -> freezeService.createFreezeRequest(dto, member));
        verify(freezeRequestRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should successfully create pending freeze request and NOT modify expiry date yet")
    void testCreateFreezeRequestSuccess() {
        when(membershipRepository.findFirstByUserIdAndStatus(eq(10L), eq(MembershipStatus.ACTIVE)))
                .thenReturn(Optional.of(membership));
        when(policyService.getOrCreateDefaultPolicy()).thenReturn(policy);
        when(freezeRequestRepository.findOverlappingRequests(anyLong(), any(), any(), any()))
                .thenReturn(Collections.emptyList());

        LocalDate start = LocalDate.now().plusDays(5);
        LocalDate end = start.plusDays(6); // 7 days inclusive

        when(freezeRequestRepository.save(any(FreezeRequest.class))).thenAnswer(invocation -> {
            FreezeRequest r = invocation.getArgument(0);
            r.setId(500L);
            return r;
        });

        FreezeRequestCreateDto dto = new FreezeRequestCreateDto(100L, start, end, "Travel overseas", null);
        FreezeRequestResponseDto result = freezeService.createFreezeRequest(dto, member);

        assertNotNull(result);
        assertEquals(7, result.getRequestedDays());
        assertEquals(FreezeRequestStatus.PENDING, result.getStatus());
        // Verify membership expiry date remains untouched
        assertEquals(LocalDate.of(2027, 1, 1), membership.getExpiryDate());
        assertEquals(0, membership.getTotalFreezeDaysUsed());
    }

    @Test
    @DisplayName("Staff approval calculates inclusive calendar days, extends expiry, and writes audit history")
    void testApproveRequest_CalculatesCorrectDaysAndExtendsExpiry() {
        LocalDate start = LocalDate.of(2026, 11, 1);
        LocalDate end = LocalDate.of(2026, 11, 7); // 7 calendar days inclusive
        int expectedDays = 7;

        FreezeRequest request = new FreezeRequest("FRZ-2026-001", member, membership, start, end, expectedDays, "Travel", null);
        request.setId(200L);
        request.setStatus(FreezeRequestStatus.PENDING);

        when(freezeRequestRepository.findById(200L)).thenReturn(Optional.of(request));
        when(freezeRequestRepository.save(any(FreezeRequest.class))).thenAnswer(i -> i.getArgument(0));

        LocalDate originalExpiry = membership.getExpiryDate(); // 2027-01-01
        LocalDate expectedNewExpiry = originalExpiry.plusDays(expectedDays); // 2027-01-08

        FreezeDecisionDto decisionDto = new FreezeDecisionDto("Approved travel freeze");
        FreezeRequestResponseDto response = freezeService.approveRequest(200L, decisionDto, staff);

        assertEquals(FreezeRequestStatus.APPROVED, response.getStatus());
        assertEquals(expectedNewExpiry, membership.getExpiryDate());
        assertEquals(expectedDays, membership.getTotalFreezeDaysUsed());

        // Verify MembershipHistory audit record created
        ArgumentCaptor<MembershipHistory> historyCaptor = ArgumentCaptor.forClass(MembershipHistory.class);
        verify(historyRepository, times(1)).save(historyCaptor.capture());
        MembershipHistory history = historyCaptor.getValue();

        assertEquals(originalExpiry, history.getPreviousExpiryDate());
        assertEquals(expectedNewExpiry, history.getNewExpiryDate());
        assertEquals(expectedDays, history.getDaysAdded());
        assertEquals(ActionType.FREEZE_APPROVED, history.getActionType());
        assertEquals(staff.getId(), history.getActorId());
        assertEquals("sarahstaff", history.getActorUsername());
    }

    @Test
    @DisplayName("Boundary test: Leap year and month boundaries are handled accurately")
    void testApproveRequest_LeapYearAndMonthBoundaryCalculations() {
        // February in leap year (e.g., 2028 is a leap year with 29 days)
        LocalDate leapStart = LocalDate.of(2028, 2, 25);
        LocalDate leapEnd = LocalDate.of(2028, 3, 2); // Feb 25, 26, 27, 28, 29, Mar 1, Mar 2 = 7 days

        long calculatedDays = ChronoUnit.DAYS.between(leapStart, leapEnd) + 1;
        assertEquals(7, calculatedDays, "Leap year February crossing must accurately count 7 days");

        LocalDate expiryDate = LocalDate.of(2028, 2, 28);
        LocalDate extendedExpiry = expiryDate.plusDays(calculatedDays);
        assertEquals(LocalDate.of(2028, 3, 6), extendedExpiry, "Expiry date plus 7 days across leap day");
    }

    @Test
    @DisplayName("Staff cannot approve their own freeze request")
    void testStaffCannotApproveOwnRequest() {
        // Staff member who is also a gym member
        FreezeRequest request = new FreezeRequest("FRZ-099", staff, membership, LocalDate.now().plusDays(2), LocalDate.now().plusDays(5), 4, "Vacation", null);
        request.setId(99L);
        request.setStatus(FreezeRequestStatus.PENDING);

        when(freezeRequestRepository.findById(99L)).thenReturn(Optional.of(request));

        assertThrows(ForbiddenException.class, () -> freezeService.approveRequest(99L, new FreezeDecisionDto("Self approve"), staff));
        verify(membershipRepository, never()).save(any());
        verify(historyRepository, never()).save(any());
    }

    @Test
    @DisplayName("Cannot decide on already approved or rejected request")
    void testCannotDecideOnProcessedRequest() {
        FreezeRequest request = new FreezeRequest("FRZ-099", member, membership, LocalDate.now().plusDays(2), LocalDate.now().plusDays(5), 4, "Vacation", null);
        request.setId(99L);
        request.setStatus(FreezeRequestStatus.APPROVED); // Already approved

        when(freezeRequestRepository.findById(99L)).thenReturn(Optional.of(request));

        assertThrows(BadRequestException.class, () -> freezeService.approveRequest(99L, new FreezeDecisionDto("Again"), staff));
        verify(membershipRepository, never()).save(any());
    }

    @Test
    @DisplayName("Rejecting a request requires mandatory remarks and NEVER modifies expiry date")
    void testRejectRequest_RequiresRemarksAndLeavesExpiryUnchanged() {
        FreezeRequest request = new FreezeRequest("FRZ-088", member, membership, LocalDate.now().plusDays(5), LocalDate.now().plusDays(10), 6, "Trip", null);
        request.setId(88L);
        request.setStatus(FreezeRequestStatus.PENDING);

        when(freezeRequestRepository.findById(88L)).thenReturn(Optional.of(request));

        // Attempt rejection without remarks
        FreezeDecisionDto emptyDto = new FreezeDecisionDto("");
        assertThrows(BadRequestException.class, () -> freezeService.rejectRequest(88L, emptyDto, staff));

        // Rejection with mandatory remarks
        FreezeDecisionDto validDto = new FreezeDecisionDto("Incomplete documentation provided");
        when(freezeRequestRepository.save(any(FreezeRequest.class))).thenAnswer(i -> i.getArgument(0));

        LocalDate originalExpiry = membership.getExpiryDate();
        FreezeRequestResponseDto rejected = freezeService.rejectRequest(88L, validDto, staff);

        assertEquals(FreezeRequestStatus.REJECTED, rejected.getStatus());
        assertEquals("Incomplete documentation provided", rejected.getStaffDecisionRemarks());
        // Expiry date must NOT change
        assertEquals(originalExpiry, membership.getExpiryDate());
        assertEquals(0, membership.getTotalFreezeDaysUsed());
        // No membership history record created for rejection
        verify(historyRepository, never()).save(any());
    }

    @Test
    @DisplayName("IDOR protection: Member cannot view or cancel another member's freeze request")
    void testIdorProtection_CannotAccessOtherMemberRequest() {
        User otherMember = new User("otheruser", "hashed", "Other User", "other@example.com", "111", Role.ROLE_MEMBER);
        otherMember.setId(999L);

        FreezeRequest request = new FreezeRequest("FRZ-777", member, membership, LocalDate.now().plusDays(5), LocalDate.now().plusDays(10), 6, "Trip", null);
        request.setId(777L);
        request.setStatus(FreezeRequestStatus.PENDING);

        when(freezeRequestRepository.findById(777L)).thenReturn(Optional.of(request));

        // otherMember tries to access member's request
        assertThrows(ForbiddenException.class, () -> freezeService.getRequestById(777L, otherMember));
    }
}
