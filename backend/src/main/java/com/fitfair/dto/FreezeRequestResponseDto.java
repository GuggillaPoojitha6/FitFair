package com.fitfair.dto;

import com.fitfair.enums.FreezeRequestStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class FreezeRequestResponseDto {
    private Long id;
    private String requestNumber;
    private Long memberId;
    private String memberUsername;
    private String memberFullName;
    private String memberEmail;
    private Long membershipId;
    private String membershipNumber;
    private String planName;
    private LocalDate membershipExpiryDate;
    private LocalDate startDate;
    private LocalDate endDate;
    private int requestedDays;
    private String reason;
    private String supportingDocumentNote;
    private FreezeRequestStatus status;
    private LocalDateTime submissionTimestamp;
    private String staffDecisionRemarks;
    private LocalDateTime decisionTimestamp;
    private Long decidedByStaffId;
    private String decidedByStaffName;

    public FreezeRequestResponseDto() {
    }

    public FreezeRequestResponseDto(Long id, String requestNumber, Long memberId, String memberUsername,
                                   String memberFullName, String memberEmail, Long membershipId,
                                   String membershipNumber, String planName, LocalDate membershipExpiryDate,
                                   LocalDate startDate, LocalDate endDate, int requestedDays,
                                   String reason, String supportingDocumentNote, FreezeRequestStatus status,
                                   LocalDateTime submissionTimestamp, String staffDecisionRemarks,
                                   LocalDateTime decisionTimestamp, Long decidedByStaffId,
                                   String decidedByStaffName) {
        this.id = id;
        this.requestNumber = requestNumber;
        this.memberId = memberId;
        this.memberUsername = memberUsername;
        this.memberFullName = memberFullName;
        this.memberEmail = memberEmail;
        this.membershipId = membershipId;
        this.membershipNumber = membershipNumber;
        this.planName = planName;
        this.membershipExpiryDate = membershipExpiryDate;
        this.startDate = startDate;
        this.endDate = endDate;
        this.requestedDays = requestedDays;
        this.reason = reason;
        this.supportingDocumentNote = supportingDocumentNote;
        this.status = status;
        this.submissionTimestamp = submissionTimestamp;
        this.staffDecisionRemarks = staffDecisionRemarks;
        this.decisionTimestamp = decisionTimestamp;
        this.decidedByStaffId = decidedByStaffId;
        this.decidedByStaffName = decidedByStaffName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRequestNumber() {
        return requestNumber;
    }

    public void setRequestNumber(String requestNumber) {
        this.requestNumber = requestNumber;
    }

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public String getMemberUsername() {
        return memberUsername;
    }

    public void setMemberUsername(String memberUsername) {
        this.memberUsername = memberUsername;
    }

    public String getMemberFullName() {
        return memberFullName;
    }

    public void setMemberFullName(String memberFullName) {
        this.memberFullName = memberFullName;
    }

    public String getMemberEmail() {
        return memberEmail;
    }

    public void setMemberEmail(String memberEmail) {
        this.memberEmail = memberEmail;
    }

    public Long getMembershipId() {
        return membershipId;
    }

    public void setMembershipId(Long membershipId) {
        this.membershipId = membershipId;
    }

    public String getMembershipNumber() {
        return membershipNumber;
    }

    public void setMembershipNumber(String membershipNumber) {
        this.membershipNumber = membershipNumber;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public LocalDate getMembershipExpiryDate() {
        return membershipExpiryDate;
    }

    public void setMembershipExpiryDate(LocalDate membershipExpiryDate) {
        this.membershipExpiryDate = membershipExpiryDate;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public int getRequestedDays() {
        return requestedDays;
    }

    public void setRequestedDays(int requestedDays) {
        this.requestedDays = requestedDays;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getSupportingDocumentNote() {
        return supportingDocumentNote;
    }

    public void setSupportingDocumentNote(String supportingDocumentNote) {
        this.supportingDocumentNote = supportingDocumentNote;
    }

    public FreezeRequestStatus getStatus() {
        return status;
    }

    public void setStatus(FreezeRequestStatus status) {
        this.status = status;
    }

    public LocalDateTime getSubmissionTimestamp() {
        return submissionTimestamp;
    }

    public void setSubmissionTimestamp(LocalDateTime submissionTimestamp) {
        this.submissionTimestamp = submissionTimestamp;
    }

    public String getStaffDecisionRemarks() {
        return staffDecisionRemarks;
    }

    public void setStaffDecisionRemarks(String staffDecisionRemarks) {
        this.staffDecisionRemarks = staffDecisionRemarks;
    }

    public LocalDateTime getDecisionTimestamp() {
        return decisionTimestamp;
    }

    public void setDecisionTimestamp(LocalDateTime decisionTimestamp) {
        this.decisionTimestamp = decisionTimestamp;
    }

    public Long getDecidedByStaffId() {
        return decidedByStaffId;
    }

    public void setDecidedByStaffId(Long decidedByStaffId) {
        this.decidedByStaffId = decidedByStaffId;
    }

    public String getDecidedByStaffName() {
        return decidedByStaffName;
    }

    public void setDecidedByStaffName(String decidedByStaffName) {
        this.decidedByStaffName = decidedByStaffName;
    }
}
