package com.fitfair.repository;

import com.fitfair.entity.Dispute;
import com.fitfair.enums.DisputeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DisputeRepository extends JpaRepository<Dispute, Long> {
    List<Dispute> findByMemberIdOrderBySubmissionTimestampDesc(Long memberId);
    List<Dispute> findByStatusOrderBySubmissionTimestampDesc(DisputeStatus status);
    List<Dispute> findAllByOrderBySubmissionTimestampDesc();
    long countByStatus(DisputeStatus status);
}
