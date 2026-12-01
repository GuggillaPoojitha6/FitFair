package com.fitfair.dto;

import com.fitfair.enums.DisputeStatus;
import java.time.LocalDateTime;

public class DisputeResponseDto {
    private Long id;
    private String disputeNumber;
    private Long memberId;
    private String memberUsername;
    private String memberFullName;
    private String memberEmail;
    private Long freezeRequestId;
    private String freezeRequestNumber;
    private String title;
    private String description;
    private DisputeStatus status;
    private LocalDateTime submissionTimestamp;
    private Long assignedStaffId;
    private String assignedStaffName;
    private String resolutionRemarks;
    private LocalDateTime resolutionTimestamp;

    public DisputeResponseDto() {
    }

    public DisputeResponseDto(Long id, String disputeNumber, Long memberId, String memberUsername,
                              String memberFullName, String memberEmail, Long freezeRequestId,
                              String freezeRequestNumber, String title, String description,
                              DisputeStatus status, LocalDateTime submissionTimestamp,
                              Long assignedStaffId, String assignedStaffName,
                              String resolutionRemarks, LocalDateTime resolutionTimestamp) {
        this.id = id;
        this.disputeNumber = disputeNumber;
        this.memberId = memberId;
        this.memberUsername = memberUsername;
        this.memberFullName = memberFullName;
        this.memberEmail = memberEmail;
        this.freezeRequestId = freezeRequestId;
        this.freezeRequestNumber = freezeRequestNumber;
        this.title = title;
        this.description = description;
        this.status = status;
        this.submissionTimestamp = submissionTimestamp;
        this.assignedStaffId = assignedStaffId;
        this.assignedStaffName = assignedStaffName;
        this.resolutionRemarks = resolutionRemarks;
        this.resolutionTimestamp = resolutionTimestamp;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDisputeNumber() {
        return disputeNumber;
    }

    public void setDisputeNumber(String disputeNumber) {
        this.disputeNumber = disputeNumber;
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

    public Long getFreezeRequestId() {
        return freezeRequestId;
    }

    public void setFreezeRequestId(Long freezeRequestId) {
        this.freezeRequestId = freezeRequestId;
    }

    public String getFreezeRequestNumber() {
        return freezeRequestNumber;
    }

    public void setFreezeRequestNumber(String freezeRequestNumber) {
        this.freezeRequestNumber = freezeRequestNumber;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public DisputeStatus getStatus() {
        return status;
    }

    public void setStatus(DisputeStatus status) {
        this.status = status;
    }

    public LocalDateTime getSubmissionTimestamp() {
        return submissionTimestamp;
    }

    public void setSubmissionTimestamp(LocalDateTime submissionTimestamp) {
        this.submissionTimestamp = submissionTimestamp;
    }

    public Long getAssignedStaffId() {
        return assignedStaffId;
    }

    public void setAssignedStaffId(Long assignedStaffId) {
        this.assignedStaffId = assignedStaffId;
    }

    public String getAssignedStaffName() {
        return assignedStaffName;
    }

    public void setAssignedStaffName(String assignedStaffName) {
        this.assignedStaffName = assignedStaffName;
    }

    public String getResolutionRemarks() {
        return resolutionRemarks;
    }

    public void setResolutionRemarks(String resolutionRemarks) {
        this.resolutionRemarks = resolutionRemarks;
    }

    public LocalDateTime getResolutionTimestamp() {
        return resolutionTimestamp;
    }

    public void setResolutionTimestamp(LocalDateTime resolutionTimestamp) {
        this.resolutionTimestamp = resolutionTimestamp;
    }
}
