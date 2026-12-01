package com.fitfair.repository;

import com.fitfair.entity.FreezePolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FreezePolicyRepository extends JpaRepository<FreezePolicy, Long> {
    Optional<FreezePolicy> findTopByOrderByIdAsc();
}
