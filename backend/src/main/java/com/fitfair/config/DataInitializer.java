package com.fitfair.config;

import com.fitfair.entity.*;
import com.fitfair.enums.*;
import com.fitfair.repository.*;
import com.fitfair.service.FreezePolicyService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final MembershipRepository membershipRepository;
    private final FreezeRequestRepository freezeRequestRepository;
    private final MembershipHistoryRepository historyRepository;
    private final FreezePolicyService policyService;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           MembershipRepository membershipRepository,
                           FreezeRequestRepository freezeRequestRepository,
                           MembershipHistoryRepository historyRepository,
                           FreezePolicyService policyService,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
        this.freezeRequestRepository = freezeRequestRepository;
        this.historyRepository = historyRepository;
        this.policyService = policyService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // Ensure default freeze policy exists
        policyService.getOrCreateDefaultPolicy();

        // Seed demo users if no users exist
        if (userRepository.count() == 0) {
            // 1. Admin
            User admin = new User(
                    "admin",
                    passwordEncoder.encode("admin123"),
                    "Gym Administrator",
                    "admin@fitfair.com",
                    "9876543210",
                    Role.ROLE_ADMIN
            );
            admin = userRepository.save(admin);

            // 2. Staff
            User staff = new User(
                    "staff",
                    passwordEncoder.encode("staff123"),
                    "Sarah Staff",
                    "sarah@fitfair.com",
                    "9876543211",
                    Role.ROLE_STAFF
            );
            staff = userRepository.save(staff);

            // 3. Member 1: John Doe
            User member1 = new User(
                    "member",
                    passwordEncoder.encode("member123"),
                    "John Doe",
                    "john@example.com",
                    "9876543212",
                    Role.ROLE_MEMBER
            );
            member1 = userRepository.save(member1);

            // 4. Member 2: Alice Smith
            User member2 = new User(
                    "alice",
                    passwordEncoder.encode("alice123"),
                    "Alice Smith",
                    "alice@example.com",
                    "9876543213",
                    Role.ROLE_MEMBER
            );
            member2 = userRepository.save(member2);

            // Memberships
            LocalDate start1 = LocalDate.of(2026, 1, 1);
            LocalDate expiry1 = LocalDate.of(2027, 1, 1);
            Membership mem1 = new Membership(
                    "MEM-2026-0001",
                    member1,
                    "Annual Elite Gold",
                    start1,
                    expiry1
            );
            mem1 = membershipRepository.save(mem1);

            // Record initial history for mem1
            MembershipHistory hist1 = new MembershipHistory(
                    mem1,
                    expiry1,
                    expiry1,
                    0,
                    ActionType.INITIAL_CREATION,
                    "Initial membership subscription (Annual Elite Gold)",
                    admin.getId(),
                    admin.getUsername(),
                    admin.getRole().name()
            );
            historyRepository.save(hist1);

            LocalDate start2 = LocalDate.of(2026, 3, 1);
            LocalDate expiry2 = LocalDate.of(2026, 9, 1);
            Membership mem2 = new Membership(
                    "MEM-2026-0002",
                    member2,
                    "Semi-Annual Fitness Pro",
                    start2,
                    expiry2
            );
            mem2 = membershipRepository.save(mem2);

            MembershipHistory hist2 = new MembershipHistory(
                    mem2,
                    expiry2,
                    expiry2,
                    0,
                    ActionType.INITIAL_CREATION,
                    "Initial membership subscription (Semi-Annual Fitness Pro)",
                    admin.getId(),
                    admin.getUsername(),
                    admin.getRole().name()
            );
            historyRepository.save(hist2);

            // Sample PENDING freeze request for John Doe (7 days: Nov 10 to Nov 16)
            LocalDate frzStart1 = LocalDate.of(2026, 11, 10);
            LocalDate frzEnd1 = LocalDate.of(2026, 11, 16);
            FreezeRequest pendingReq = new FreezeRequest(
                    "FRZ-2026-0001",
                    member1,
                    mem1,
                    frzStart1,
                    frzEnd1,
                    7,
                    "Work-related international travel for project delivery",
                    "Flight ticket itinerary attached"
            );
            freezeRequestRepository.save(pendingReq);

            // Sample APPROVED freeze request for Alice Smith (14 days: July 1 to July 14)
            LocalDate frzStart2 = LocalDate.of(2026, 7, 1);
            LocalDate frzEnd2 = LocalDate.of(2026, 7, 14);
            int frzDays2 = 14;
            LocalDate oldExpiryMem2 = mem2.getExpiryDate();
            LocalDate newExpiryMem2 = oldExpiryMem2.plusDays(frzDays2); // Sept 15

            mem2.setExpiryDate(newExpiryMem2);
            mem2.setTotalFreezeDaysUsed(frzDays2);
            membershipRepository.save(mem2);

            FreezeRequest approvedReq = new FreezeRequest(
                    "FRZ-2026-0002",
                    member2,
                    mem2,
                    frzStart2,
                    frzEnd2,
                    frzDays2,
                    "Medical recovery following minor knee arthroscopy",
                    "Doctor medical certificate provided"
            );
            approvedReq.setStatus(FreezeRequestStatus.APPROVED);
            approvedReq.setStaffDecisionRemarks("Approved as per medical doctor recommendation");
            approvedReq.setDecisionTimestamp(LocalDateTime.of(2026, 6, 25, 11, 30));
            approvedReq.setDecidedBy(staff);
            freezeRequestRepository.save(approvedReq);

            MembershipHistory hist3 = new MembershipHistory(
                    mem2,
                    oldExpiryMem2,
                    newExpiryMem2,
                    frzDays2,
                    ActionType.FREEZE_APPROVED,
                    "Approved freeze request FRZ-2026-0002 (2026-07-01 to 2026-07-14 : 14 days added). Remarks: Approved as per medical doctor recommendation",
                    staff.getId(),
                    staff.getUsername(),
                    staff.getRole().name()
            );
            historyRepository.save(hist3);
        }
    }
}
