package com.fitfair.service;

import com.fitfair.dto.DisputeCreateDto;
import com.fitfair.dto.DisputeResolveDto;
import com.fitfair.dto.DisputeResponseDto;
import com.fitfair.entity.Dispute;
import com.fitfair.entity.FreezeRequest;
import com.fitfair.entity.User;
import com.fitfair.enums.DisputeStatus;
import com.fitfair.enums.Role;
import com.fitfair.exception.BadRequestException;
import com.fitfair.exception.ForbiddenException;
import com.fitfair.exception.ResourceNotFoundException;
import com.fitfair.repository.DisputeRepository;
import com.fitfair.repository.FreezeRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DisputeService {

    private final DisputeRepository disputeRepository;
    private final FreezeRequestRepository freezeRequestRepository;

    public DisputeService(DisputeRepository disputeRepository,
                          FreezeRequestRepository freezeRequestRepository) {
        this.disputeRepository = disputeRepository;
        this.freezeRequestRepository = freezeRequestRepository;
    }

    @Transactional
    public DisputeResponseDto createDispute(DisputeCreateDto dto, User member) {
        FreezeRequest freezeRequest = null;
        if (dto.getFreezeRequestId() != null) {
            freezeRequest = freezeRequestRepository.findById(dto.getFreezeRequestId())
                    .orElseThrow(() -> new ResourceNotFoundException("Freeze request not found with id: " + dto.getFreezeRequestId()));

            // Member can only dispute their own requests
            if (!freezeRequest.getMember().getId().equals(member.getId())) {
                throw new ForbiddenException("Cannot raise a dispute against another member's freeze request");
            }
        }

        String disputeNumber = "DSP-" + LocalDate.now().getYear() + "-" + String.format("%04d", (System.currentTimeMillis() % 10000));
        Dispute dispute = new Dispute(
                disputeNumber,
                member,
                freezeRequest,
                dto.getTitle(),
                dto.getDescription()
        );

        Dispute saved = disputeRepository.save(dispute);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<DisputeResponseDto> getMyDisputes(User member) {
        return disputeRepository.findByMemberIdOrderBySubmissionTimestampDesc(member.getId()).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DisputeResponseDto> getAllDisputes() {
        return disputeRepository.findAllByOrderBySubmissionTimestampDesc().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DisputeResponseDto getDisputeById(Long id, User currentUser) {
        Dispute dispute = disputeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dispute not found with id: " + id));

        // IDOR protection
        if (currentUser.getRole() == Role.ROLE_MEMBER && !dispute.getMember().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You are not authorized to view this dispute");
        }

        return toDto(dispute);
    }

    @Transactional
    public DisputeResponseDto assignToStaff(Long disputeId, User staffUser) {
        Dispute dispute = disputeRepository.findById(disputeId)
                .orElseThrow(() -> new ResourceNotFoundException("Dispute not found with id: " + disputeId));

        if (dispute.getStatus() == DisputeStatus.RESOLVED || dispute.getStatus() == DisputeStatus.REJECTED) {
            throw new BadRequestException("Cannot assign a dispute that is already " + dispute.getStatus());
        }

        dispute.setAssignedStaff(staffUser);
        dispute.setStatus(DisputeStatus.UNDER_REVIEW);
        return toDto(disputeRepository.save(dispute));
    }

    @Transactional
    public DisputeResponseDto resolveDispute(Long disputeId, DisputeResolveDto dto, User staffUser) {
        Dispute dispute = disputeRepository.findById(disputeId)
                .orElseThrow(() -> new ResourceNotFoundException("Dispute not found with id: " + disputeId));

        if (dispute.getStatus() == DisputeStatus.RESOLVED || dispute.getStatus() == DisputeStatus.REJECTED) {
            throw new BadRequestException("Dispute has already been finalized with status: " + dispute.getStatus());
        }

        if (dto.getStatus() != DisputeStatus.RESOLVED && dto.getStatus() != DisputeStatus.REJECTED) {
            throw new BadRequestException("Resolution status must be either RESOLVED or REJECTED");
        }

        if (dto.getResolutionRemarks() == null || dto.getResolutionRemarks().trim().isEmpty()) {
            throw new BadRequestException("Resolution remarks are mandatory");
        }

        dispute.setStatus(dto.getStatus());
        dispute.setResolutionRemarks(dto.getResolutionRemarks());
        dispute.setResolutionTimestamp(LocalDateTime.now());
        dispute.setAssignedStaff(staffUser);

        return toDto(disputeRepository.save(dispute));
    }

    public DisputeResponseDto toDto(Dispute d) {
        if (d == null) return null;
        return new DisputeResponseDto(
                d.getId(),
                d.getDisputeNumber(),
                d.getMember().getId(),
                d.getMember().getUsername(),
                d.getMember().getFullName(),
                d.getMember().getEmail(),
                d.getFreezeRequest() != null ? d.getFreezeRequest().getId() : null,
                d.getFreezeRequest() != null ? d.getFreezeRequest().getRequestNumber() : null,
                d.getTitle(),
                d.getDescription(),
                d.getStatus(),
                d.getSubmissionTimestamp(),
                d.getAssignedStaff() != null ? d.getAssignedStaff().getId() : null,
                d.getAssignedStaff() != null ? d.getAssignedStaff().getFullName() : null,
                d.getResolutionRemarks(),
                d.getResolutionTimestamp()
        );
    }
}
