package com.fitfair.repository;

import com.fitfair.entity.MembershipHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MembershipHistoryRepository extends JpaRepository<MembershipHistory, Long> {
    List<MembershipHistory> findByMembershipIdOrderByTimestampDesc(Long membershipId);
    List<MembershipHistory> findAllByOrderByTimestampDesc();
}
