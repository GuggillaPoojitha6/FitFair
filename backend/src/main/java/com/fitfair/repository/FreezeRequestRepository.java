package com.fitfair.repository;

import com.fitfair.entity.FreezeRequest;
import com.fitfair.enums.FreezeRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Repository
public interface FreezeRequestRepository extends JpaRepository<FreezeRequest, Long> {
    List<FreezeRequest> findByMemberIdOrderBySubmissionTimestampDesc(Long memberId);

    List<FreezeRequest> findByStatusOrderBySubmissionTimestampDesc(FreezeRequestStatus status);

    List<FreezeRequest> findAllByOrderBySubmissionTimestampDesc();

    List<FreezeRequest> findByMembershipId(Long membershipId);

    long countByStatus(FreezeRequestStatus status);

    @Query("SELECT r FROM FreezeRequest r WHERE r.membership.id = :membershipId " +
           "AND r.status IN :statuses " +
           "AND r.startDate <= :endDate AND r.endDate >= :startDate")
    List<FreezeRequest> findOverlappingRequests(@Param("membershipId") Long membershipId,
                                               @Param("startDate") LocalDate startDate,
                                               @Param("endDate") LocalDate endDate,
                                               @Param("statuses") Collection<FreezeRequestStatus> statuses);
}
