package com.fitfair.service;

import com.fitfair.dto.FreezePolicyDto;
import com.fitfair.entity.FreezePolicy;
import com.fitfair.entity.User;
import com.fitfair.exception.ResourceNotFoundException;
import com.fitfair.repository.FreezePolicyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FreezePolicyService {

    private final FreezePolicyRepository policyRepository;

    public FreezePolicyService(FreezePolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
    }

    @Transactional
    public FreezePolicy getOrCreateDefaultPolicy() {
        return policyRepository.findTopByOrderByIdAsc().orElseGet(() -> {
            FreezePolicy defaultPolicy = new FreezePolicy(
                    "Standard Gym Membership Policy",
                    30,  // maxFreezeDaysPerRequest
                    60,  // maxTotalFreezeDaysPerMembership
                    1,   // minAdvanceNoticeDays
                    false, // supportingDocumentRequired
                    true   // allowMemberCancellation
            );
            defaultPolicy.setUpdatedBy("SYSTEM");
            return policyRepository.save(defaultPolicy);
        });
    }

    @Transactional(readOnly = true)
    public FreezePolicyDto getPolicyDto() {
        return toDto(getOrCreateDefaultPolicy());
    }

    @Transactional
    public FreezePolicyDto updatePolicy(FreezePolicyDto dto, User adminUser) {
        FreezePolicy policy = getOrCreateDefaultPolicy();
        policy.setPolicyName(dto.getPolicyName());
        policy.setMaxFreezeDaysPerRequest(dto.getMaxFreezeDaysPerRequest());
        policy.setMaxTotalFreezeDaysPerMembership(dto.getMaxTotalFreezeDaysPerMembership());
        policy.setMinAdvanceNoticeDays(dto.getMinAdvanceNoticeDays());
        policy.setSupportingDocumentRequired(dto.isSupportingDocumentRequired());
        policy.setAllowMemberCancellation(dto.isAllowMemberCancellation());
        policy.setUpdatedBy(adminUser != null ? adminUser.getUsername() : "ADMIN");

        FreezePolicy saved = policyRepository.save(policy);
        return toDto(saved);
    }

    public FreezePolicyDto toDto(FreezePolicy p) {
        if (p == null) return null;
        return new FreezePolicyDto(
                p.getId(),
                p.getPolicyName(),
                p.getMaxFreezeDaysPerRequest(),
                p.getMaxTotalFreezeDaysPerMembership(),
                p.getMinAdvanceNoticeDays(),
                p.isSupportingDocumentRequired(),
                p.isAllowMemberCancellation(),
                p.getUpdatedAt(),
                p.getUpdatedBy()
        );
    }
}
