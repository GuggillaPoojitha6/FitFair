package com.fitfair.service;

import com.fitfair.dto.DashboardStatsDto;
import com.fitfair.enums.DisputeStatus;
import com.fitfair.enums.FreezeRequestStatus;
import com.fitfair.enums.MembershipStatus;
import com.fitfair.enums.Role;
import com.fitfair.repository.DisputeRepository;
import com.fitfair.repository.FreezeRequestRepository;
import com.fitfair.repository.MembershipRepository;
import com.fitfair.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final MembershipRepository membershipRepository;
    private final FreezeRequestRepository freezeRequestRepository;
    private final DisputeRepository disputeRepository;

    public DashboardService(UserRepository userRepository,
                            MembershipRepository membershipRepository,
                            FreezeRequestRepository freezeRequestRepository,
                            DisputeRepository disputeRepository) {
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
        this.freezeRequestRepository = freezeRequestRepository;
        this.disputeRepository = disputeRepository;
    }

    @Transactional(readOnly = true)
    public DashboardStatsDto getDashboardStats() {
        long totalUsers = userRepository.count();
        long totalMembers = userRepository.countByRole(Role.ROLE_MEMBER);
        long totalStaff = userRepository.countByRole(Role.ROLE_STAFF);

        long activeMemberships = membershipRepository.countByStatus(MembershipStatus.ACTIVE);
        long frozenMemberships = membershipRepository.countByStatus(MembershipStatus.FROZEN);

        long pendingFreeze = freezeRequestRepository.countByStatus(FreezeRequestStatus.PENDING);
        long approvedFreeze = freezeRequestRepository.countByStatus(FreezeRequestStatus.APPROVED);
        long rejectedFreeze = freezeRequestRepository.countByStatus(FreezeRequestStatus.REJECTED);

        // Sum total freeze days granted across approved requests
        long totalFreezeDaysGranted = freezeRequestRepository.findByStatusOrderBySubmissionTimestampDesc(FreezeRequestStatus.APPROVED)
                .stream()
                .mapToLong(r -> r.getRequestedDays())
                .sum();

        long openDisputes = disputeRepository.countByStatus(DisputeStatus.OPEN) +
                            disputeRepository.countByStatus(DisputeStatus.UNDER_REVIEW);
        long resolvedDisputes = disputeRepository.countByStatus(DisputeStatus.RESOLVED);

        return new DashboardStatsDto(
                totalUsers,
                totalMembers,
                totalStaff,
                activeMemberships,
                frozenMemberships,
                pendingFreeze,
                approvedFreeze,
                rejectedFreeze,
                totalFreezeDaysGranted,
                openDisputes,
                resolvedDisputes
        );
    }
}
