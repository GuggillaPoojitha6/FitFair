package com.fitfair.service;

import com.fitfair.dto.MembershipDto;
import com.fitfair.dto.MembershipHistoryDto;
import com.fitfair.entity.Membership;
import com.fitfair.entity.MembershipHistory;
import com.fitfair.entity.User;
import com.fitfair.enums.ActionType;
import com.fitfair.enums.MembershipStatus;
import com.fitfair.enums.Role;
import com.fitfair.exception.ForbiddenException;
import com.fitfair.exception.ResourceNotFoundException;
import com.fitfair.repository.MembershipHistoryRepository;
import com.fitfair.repository.MembershipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MembershipService {

    private final MembershipRepository membershipRepository;
    private final MembershipHistoryRepository historyRepository;

    public MembershipService(MembershipRepository membershipRepository,
                             MembershipHistoryRepository historyRepository) {
        this.membershipRepository = membershipRepository;
        this.historyRepository = historyRepository;
    }

    @Transactional(readOnly = true)
    public MembershipDto getMyMembership(User currentUser) {
        Membership membership = membershipRepository.findFirstByUserIdAndStatus(currentUser.getId(), MembershipStatus.ACTIVE)
                .or(() -> membershipRepository.findFirstByUserIdAndStatus(currentUser.getId(), MembershipStatus.FROZEN))
                .or(() -> membershipRepository.findByUserId(currentUser.getId()).stream().findFirst())
                .orElseThrow(() -> new ResourceNotFoundException("No membership found for current user"));

        return toDto(membership);
    }

    @Transactional(readOnly = true)
    public List<MembershipDto> getMyMemberships(User currentUser) {
        return membershipRepository.findByUserId(currentUser.getId()).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MembershipDto getMembershipById(Long id, User currentUser) {
        Membership membership = membershipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Membership not found with id: " + id));

        // IDOR check: members can only view their own membership
        if (currentUser.getRole() == Role.ROLE_MEMBER && !membership.getUser().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You are not authorized to view another member's membership");
        }

        return toDto(membership);
    }

    @Transactional(readOnly = true)
    public List<MembershipDto> getAllMemberships() {
        return membershipRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MembershipHistoryDto> getMembershipHistory(Long membershipId, User currentUser) {
        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new ResourceNotFoundException("Membership not found with id: " + membershipId));

        // IDOR protection
        if (currentUser.getRole() == Role.ROLE_MEMBER && !membership.getUser().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You are not authorized to view this membership's history");
        }

        return historyRepository.findByMembershipIdOrderByTimestampDesc(membershipId).stream()
                .map(this::toHistoryDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MembershipHistoryDto> getAllAuditHistory() {
        return historyRepository.findAllByOrderByTimestampDesc().stream()
                .map(this::toHistoryDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public Membership createMembership(User user, String planName, LocalDate startDate, LocalDate expiryDate, User creator) {
        String membershipNumber = "MEM-" + LocalDate.now().getYear() + "-" + String.format("%04d", user.getId()) + "-" + (System.currentTimeMillis() % 1000);
        Membership membership = new Membership(membershipNumber, user, planName, startDate, expiryDate);
        Membership saved = membershipRepository.save(membership);

        // Record initial history
        MembershipHistory history = new MembershipHistory(
                saved,
                expiryDate,
                expiryDate,
                0,
                ActionType.INITIAL_CREATION,
                "Initial membership creation for plan: " + planName,
                creator != null ? creator.getId() : user.getId(),
                creator != null ? creator.getUsername() : user.getUsername(),
                creator != null ? creator.getRole().name() : user.getRole().name()
        );
        historyRepository.save(history);

        return saved;
    }

    public MembershipDto toDto(Membership m) {
        if (m == null) return null;
        int daysExtended = (int) ChronoUnit.DAYS.between(m.getOriginalExpiryDate(), m.getExpiryDate());
        if (daysExtended < 0) daysExtended = 0;

        return new MembershipDto(
                m.getId(),
                m.getMembershipNumber(),
                m.getUser().getId(),
                m.getUser().getUsername(),
                m.getUser().getFullName(),
                m.getUser().getEmail(),
                m.getPlanName(),
                m.getStartDate(),
                m.getExpiryDate(),
                m.getOriginalExpiryDate(),
                m.getStatus(),
                m.getTotalFreezeDaysUsed(),
                daysExtended,
                m.getCreatedAt()
        );
    }

    public MembershipHistoryDto toHistoryDto(MembershipHistory h) {
        if (h == null) return null;
        return new MembershipHistoryDto(
                h.getId(),
                h.getMembership().getId(),
                h.getMembership().getMembershipNumber(),
                h.getPreviousExpiryDate(),
                h.getNewExpiryDate(),
                h.getDaysAdded(),
                h.getActionType(),
                h.getExplanation(),
                h.getActorId(),
                h.getActorUsername(),
                h.getActorRole(),
                h.getTimestamp()
        );
    }
}
