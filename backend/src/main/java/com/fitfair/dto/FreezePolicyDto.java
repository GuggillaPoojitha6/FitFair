package com.fitfair.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

public class FreezePolicyDto {
    private Long id;

    @NotBlank(message = "Policy name is required")
    private String policyName;

    @Min(value = 1, message = "Max freeze days per request must be at least 1")
    @Max(value = 365, message = "Max freeze days per request cannot exceed 365")
    private int maxFreezeDaysPerRequest;

    @Min(value = 1, message = "Max total freeze days per membership must be at least 1")
    @Max(value = 365, message = "Max total freeze days per membership cannot exceed 365")
    private int maxTotalFreezeDaysPerMembership;

    @Min(value = 0, message = "Min advance notice days cannot be negative")
    private int minAdvanceNoticeDays;

    private boolean supportingDocumentRequired;
    private boolean allowMemberCancellation;
    private LocalDateTime updatedAt;
    private String updatedBy;

    public FreezePolicyDto() {
    }

    public FreezePolicyDto(Long id, String policyName, int maxFreezeDaysPerRequest,
                           int maxTotalFreezeDaysPerMembership, int minAdvanceNoticeDays,
                           boolean supportingDocumentRequired, boolean allowMemberCancellation,
                           LocalDateTime updatedAt, String updatedBy) {
        this.id = id;
        this.policyName = policyName;
        this.maxFreezeDaysPerRequest = maxFreezeDaysPerRequest;
        this.maxTotalFreezeDaysPerMembership = maxTotalFreezeDaysPerMembership;
        this.minAdvanceNoticeDays = minAdvanceNoticeDays;
        this.supportingDocumentRequired = supportingDocumentRequired;
        this.allowMemberCancellation = allowMemberCancellation;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPolicyName() {
        return policyName;
    }

    public void setPolicyName(String policyName) {
        this.policyName = policyName;
    }

    public int getMaxFreezeDaysPerRequest() {
        return maxFreezeDaysPerRequest;
    }

    public void setMaxFreezeDaysPerRequest(int maxFreezeDaysPerRequest) {
        this.maxFreezeDaysPerRequest = maxFreezeDaysPerRequest;
    }

    public int getMaxTotalFreezeDaysPerMembership() {
        return maxTotalFreezeDaysPerMembership;
    }

    public void setMaxTotalFreezeDaysPerMembership(int maxTotalFreezeDaysPerMembership) {
        this.maxTotalFreezeDaysPerMembership = maxTotalFreezeDaysPerMembership;
    }

    public int getMinAdvanceNoticeDays() {
        return minAdvanceNoticeDays;
    }

    public void setMinAdvanceNoticeDays(int minAdvanceNoticeDays) {
        this.minAdvanceNoticeDays = minAdvanceNoticeDays;
    }

    public boolean isSupportingDocumentRequired() {
        return supportingDocumentRequired;
    }

    public void setSupportingDocumentRequired(boolean supportingDocumentRequired) {
        this.supportingDocumentRequired = supportingDocumentRequired;
    }

    public boolean isAllowMemberCancellation() {
        return allowMemberCancellation;
    }

    public void setAllowMemberCancellation(boolean allowMemberCancellation) {
        this.allowMemberCancellation = allowMemberCancellation;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }
}
