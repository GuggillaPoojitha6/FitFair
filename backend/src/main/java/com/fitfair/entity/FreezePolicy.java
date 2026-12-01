package com.fitfair.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "freeze_policies")
public class FreezePolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "policy_name", nullable = false, length = 100)
    private String policyName;

    @Column(name = "max_freeze_days_per_request", nullable = false)
    private int maxFreezeDaysPerRequest;

    @Column(name = "max_total_freeze_days_per_membership", nullable = false)
    private int maxTotalFreezeDaysPerMembership;

    @Column(name = "min_advance_notice_days", nullable = false)
    private int minAdvanceNoticeDays;

    @Column(name = "supporting_document_required", nullable = false)
    private boolean supportingDocumentRequired;

    @Column(name = "allow_member_cancellation", nullable = false)
    private boolean allowMemberCancellation;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    public FreezePolicy() {
    }

    public FreezePolicy(String policyName, int maxFreezeDaysPerRequest, int maxTotalFreezeDaysPerMembership,
                        int minAdvanceNoticeDays, boolean supportingDocumentRequired, boolean allowMemberCancellation) {
        this.policyName = policyName;
        this.maxFreezeDaysPerRequest = maxFreezeDaysPerRequest;
        this.maxTotalFreezeDaysPerMembership = maxTotalFreezeDaysPerMembership;
        this.minAdvanceNoticeDays = minAdvanceNoticeDays;
        this.supportingDocumentRequired = supportingDocumentRequired;
        this.allowMemberCancellation = allowMemberCancellation;
    }

    @PrePersist
    @PreUpdate
    protected void onSave() {
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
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
