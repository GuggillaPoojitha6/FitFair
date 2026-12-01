package com.fitfair.repository;

import com.fitfair.entity.Membership;
import com.fitfair.enums.MembershipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MembershipRepository extends JpaRepository<Membership, Long> {
    List<Membership> findByUserId(Long userId);
    Optional<Membership> findFirstByUserIdAndStatus(Long userId, MembershipStatus status);
    Optional<Membership> findByMembershipNumber(String membershipNumber);
    long countByStatus(MembershipStatus status);
}
