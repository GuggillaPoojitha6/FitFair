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
import com.fitfair.exception.ResourceNotFoundException;
import com.fitfair.repository.FreezeRequestRepository;
import com.fitfair.repository.MembershipHistoryRepository;
import com.fitfair.repository.MembershipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FreezeService {

    private final FreezeRequestRepository freezeRequestRepository;
    private final MembershipRepository membershipRepository;
    private final MembershipHistoryRepository historyRepository;
    private final FreezePolicyService policyService;

    public FreezeService(FreezeRequestRepository freezeRequestRepository,
                         MembershipRepository membershipRepository,
                         MembershipHistoryRepository historyRepository,
                         FreezePolicyService policyService) {
        this.freezeRequestRepository = freezeRequestRepository;
        this.membershipRepository = membershipRepository;
        this.historyRepository = historyRepository;
        this.policyService = policyService;
    }

    @Transactional
    public FreezeRequestResponseDto createFreezeRequest(FreezeRequestCreateDto dto, User member) {
        // 1. Identify membership
        Membership membership;
        if (dto.getMembershipId() != null) {
            membership = membershipRepository.findById(dto.getMembershipId())
                    .orElseThrow(() -> new ResourceNotFoundException("Membership not found with id: " + dto.getMembershipId()));
            if (!membership.getUser().getId().equals(member.getId())) {
                throw new ForbiddenException("Cannot create freeze request for another member's membership");
            }
        } else {
            membership = membershipRepository.findFirstByUserIdAndStatus(member.getId(), MembershipStatus.ACTIVE)
                    .or(() -> membershipRepository.findFirstByUserIdAndStatus(member.getId(), MembershipStatus.FROZEN))
                    .orElseThrow(() -> new BadRequestException("No active membership found for user"));
        }

        // 2. Validate membership status
        if (membership.getStatus() == MembershipStatus.EXPIRED || membership.getStatus() == MembershipStatus.CANCELLED) {
            throw new BadRequestException("Cannot submit a freeze request for an expired or cancelled membership");
        }

        LocalDate startDate = dto.getStartDate();
        LocalDate endDate = dto.getEndDate();

        // 3. Validate date logic (startDate <= endDate)
        if (startDate == null || endDate == null) {
            throw new BadRequestException("Start date and end date are both required");
        }
        if (startDate.isAfter(endDate)) {
            throw new BadRequestException("Start date cannot be after end date");
        }

        // 4. Retrieve active freeze policy
        FreezePolicy policy = policyService.getOrCreateDefaultPolicy();

        // 5. Validate minimum advance notice
        int minNotice = policy.getMinAdvanceNoticeDays();
        LocalDate earliestAllowedDate = LocalDate.now().plusDays(minNotice);
        if (startDate.isBefore(earliestAllowedDate)) {
            throw new BadRequestException("Freeze requests require at least " + minNotice + " day(s) advance notice. Earliest start date is " + earliestAllowedDate);
        }

        // 6. Freeze cannot extend past or start after membership expiry date
        if (startDate.isAfter(membership.getExpiryDate())) {
            throw new BadRequestException("Freeze start date cannot be after current membership expiry date (" + membership.getExpiryDate() + ")");
        }

        // 7. Calculate requested calendar days inclusive (e.g. Nov 1 to Nov 7 = 7 days)
        int requestedDays = (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;

        // 8. Validate maximum freeze days per request
        if (requestedDays > policy.getMaxFreezeDaysPerRequest()) {
            throw new BadRequestException("Requested freeze duration of " + requestedDays + " days exceeds maximum allowed per request (" + policy.getMaxFreezeDaysPerRequest() + " days)");
        }

        // 9. Validate total freeze days limit per membership
        int newTotal = membership.getTotalFreezeDaysUsed() + requestedDays;
        if (newTotal > policy.getMaxTotalFreezeDaysPerMembership()) {
            int remainingDays = policy.getMaxTotalFreezeDaysPerMembership() - membership.getTotalFreezeDaysUsed();
            if (remainingDays < 0) remainingDays = 0;
            throw new BadRequestException("Requested freeze exceeds total membership freeze allowance. Used: " +
                    membership.getTotalFreezeDaysUsed() + "/" + policy.getMaxTotalFreezeDaysPerMembership() +
                    " days. Remaining available: " + remainingDays + " days");
        }

        // 10. Supporting documentation check
        if (policy.isSupportingDocumentRequired() && (dto.getSupportingDocumentNote() == null || dto.getSupportingDocumentNote().trim().isEmpty())) {
            throw new BadRequestException("Supporting documentation note is required under current gym policy");
        }

        // 11. Prevent duplicate or overlapping active/pending freeze requests
        List<FreezeRequest> overlaps = freezeRequestRepository.findOverlappingRequests(
                membership.getId(),
                startDate,
                endDate,
                List.of(FreezeRequestStatus.PENDING, FreezeRequestStatus.APPROVED)
        );
        if (!overlaps.isEmpty()) {
            FreezeRequest existing = overlaps.get(0);
            throw new ConflictException("Date range overlaps with an existing " + existing.getStatus() +
                    " freeze request (" + existing.getRequestNumber() + ": " + existing.getStartDate() + " to " + existing.getEndDate() + ")");
        }

        // 12. Create FreezeRequest entity with status PENDING (Membership expiry is NOT modified at this stage)
        String requestNumber = "FRZ-" + LocalDate.now().getYear() + "-" + String.format("%04d", (System.currentTimeMillis() % 10000));
        FreezeRequest request = new FreezeRequest(
                requestNumber,
                member,
                membership,
                startDate,
                endDate,
                requestedDays,
                dto.getReason(),
                dto.getSupportingDocumentNote()
        );

        FreezeRequest saved = freezeRequestRepository.save(request);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<FreezeRequestResponseDto> getMyRequests(User member) {
        return freezeRequestRepository.findByMemberIdOrderBySubmissionTimestampDesc(member.getId()).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public FreezeRequestResponseDto getRequestById(Long requestId, User currentUser) {
        FreezeRequest request = freezeRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Freeze request not found with id: " + requestId));

        // IDOR protection: Member can only view their own request
        if (currentUser.getRole() == Role.ROLE_MEMBER && !request.getMember().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You are not authorized to view this freeze request");
        }

        return toDto(request);
    }

    @Transactional
    public FreezeRequestResponseDto cancelRequest(Long requestId, User member) {
        FreezePolicy policy = policyService.getOrCreateDefaultPolicy();
        if (!policy.isAllowMemberCancellation()) {
            throw new BadRequestException("Membership policy does not permit member cancellations");
        }

        FreezeRequest request = freezeRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Freeze request not found with id: " + requestId));

        // Ownership verification
        if (!request.getMember().getId().equals(member.getId())) {
            throw new ForbiddenException("You can only cancel your own freeze requests");
        }

        if (request.getStatus() != FreezeRequestStatus.PENDING) {
            throw new BadRequestException("Only pending freeze requests can be cancelled. Current status: " + request.getStatus());
        }

        request.setStatus(FreezeRequestStatus.CANCELLED);
        FreezeRequest saved = freezeRequestRepository.save(request);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<FreezeRequestResponseDto> getPendingRequests() {
        return freezeRequestRepository.findByStatusOrderBySubmissionTimestampDesc(FreezeRequestStatus.PENDING).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FreezeRequestResponseDto> getAllRequests() {
        return freezeRequestRepository.findAllByOrderBySubmissionTimestampDesc().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public FreezeRequestResponseDto approveRequest(Long requestId, FreezeDecisionDto decisionDto, User staffUser) {
        FreezeRequest request = freezeRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Freeze request not found with id: " + requestId));

        // Rule: Members cannot approve their own requests
        if (request.getMember().getId().equals(staffUser.getId())) {
            throw new ForbiddenException("Staff members are not permitted to approve their own freeze requests");
        }

        // Rule: Do not allow decisions on already processed requests
        if (request.getStatus() != FreezeRequestStatus.PENDING) {
            throw new BadRequestException("Freeze request has already been processed with status: " + request.getStatus());
        }

        Membership membership = request.getMembership();
        LocalDate oldExpiryDate = membership.getExpiryDate();

        // 1. Calculate approved number of calendar days inclusive
        int approvedDays = (int) ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate()) + 1;

        // 2. Calculate new expiry date by adding approved days
        LocalDate newExpiryDate = oldExpiryDate.plusDays(approvedDays);

        // 3. Update membership expiry date & total freeze days
        membership.setExpiryDate(newExpiryDate);
        membership.setTotalFreezeDaysUsed(membership.getTotalFreezeDaysUsed() + approvedDays);

        // Update status to FROZEN if currently within freeze window
        LocalDate today = LocalDate.now();
        if (!today.isBefore(request.getStartDate()) && !today.isAfter(request.getEndDate())) {
            membership.setStatus(MembershipStatus.FROZEN);
        }
        membershipRepository.save(membership);

        // 4. Update request status to APPROVED
        request.setStatus(FreezeRequestStatus.APPROVED);
        request.setStaffDecisionRemarks(decisionDto != null && decisionDto.getRemarks() != null ? decisionDto.getRemarks() : "Approved as per policy");
        request.setDecisionTimestamp(LocalDateTime.now());
        request.setDecidedBy(staffUser);
        FreezeRequest savedRequest = freezeRequestRepository.save(request);

        // 5. Create immutable MembershipHistory record
        String explanation = "Approved freeze request " + request.getRequestNumber() + " (" +
                request.getStartDate() + " to " + request.getEndDate() + " : " + approvedDays + " days added). Remarks: " +
                request.getStaffDecisionRemarks();

        MembershipHistory history = new MembershipHistory(
                membership,
                oldExpiryDate,
                newExpiryDate,
                approvedDays,
                ActionType.FREEZE_APPROVED,
                explanation,
                staffUser.getId(),
                staffUser.getUsername(),
                staffUser.getRole().name()
        );
        historyRepository.save(history);

        return toDto(savedRequest);
    }

    @Transactional
    public FreezeRequestResponseDto rejectRequest(Long requestId, FreezeDecisionDto decisionDto, User staffUser) {
        FreezeRequest request = freezeRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Freeze request not found with id: " + requestId));

        // Rule: Members cannot reject their own requests
        if (request.getMember().getId().equals(staffUser.getId())) {
            throw new ForbiddenException("Staff members are not permitted to decide on their own freeze requests");
        }

        // Rule: Do not allow decisions on already processed requests
        if (request.getStatus() != FreezeRequestStatus.PENDING) {
            throw new BadRequestException("Freeze request has already been processed with status: " + request.getStatus());
        }

        // Mandatory remarks when rejecting
        if (decisionDto == null || decisionDto.getRemarks() == null || decisionDto.getRemarks().trim().isEmpty()) {
            throw new BadRequestException("Staff decision remarks are mandatory when rejecting a freeze request");
        }

        request.setStatus(FreezeRequestStatus.REJECTED);
        request.setStaffDecisionRemarks(decisionDto.getRemarks());
        request.setDecisionTimestamp(LocalDateTime.now());
        request.setDecidedBy(staffUser);

        // DO NOT modify membership expiry date or create history entry
        FreezeRequest savedRequest = freezeRequestRepository.save(request);
        return toDto(savedRequest);
    }

    public FreezeRequestResponseDto toDto(FreezeRequest r) {
        if (r == null) return null;
        return new FreezeRequestResponseDto(
                r.getId(),
                r.getRequestNumber(),
                r.getMember().getId(),
                r.getMember().getUsername(),
                r.getMember().getFullName(),
                r.getMember().getEmail(),
                r.getMembership().getId(),
                r.getMembership().getMembershipNumber(),
                r.getMembership().getPlanName(),
                r.getMembership().getExpiryDate(),
                r.getStartDate(),
                r.getEndDate(),
                r.getRequestedDays(),
                r.getReason(),
                r.getSupportingDocumentNote(),
                r.getStatus(),
                r.getSubmissionTimestamp(),
                r.getStaffDecisionRemarks(),
                r.getDecisionTimestamp(),
                r.getDecidedBy() != null ? r.getDecidedBy().getId() : null,
                r.getDecidedBy() != null ? r.getDecidedBy().getFullName() : null
        );
    }
}
