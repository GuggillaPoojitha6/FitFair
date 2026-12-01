package com.fitfair.entity;

import com.fitfair.enums.FreezeRequestStatus;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "freeze_requests")
public class FreezeRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_number", nullable = false, unique = true, length = 50)
    private String requestNumber;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User member;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "membership_id", nullable = false)
    private Membership membership;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "requested_days", nullable = false)
    private int requestedDays;

    @Column(nullable = false, length = 1000)
    private String reason;

    @Column(name = "supporting_document_note", length = 500)
    private String supportingDocumentNote;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FreezeRequestStatus status = FreezeRequestStatus.PENDING;

    @Column(name = "submission_timestamp", nullable = false, updatable = false)
    private LocalDateTime submissionTimestamp;

    @Column(name = "staff_decision_remarks", length = 1000)
    private String staffDecisionRemarks;

    @Column(name = "decision_timestamp")
    private LocalDateTime decisionTimestamp;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "decided_by_user_id")
    private User decidedBy;

    public FreezeRequest() {
    }

    public FreezeRequest(String requestNumber, User member, Membership membership, LocalDate startDate,
                         LocalDate endDate, int requestedDays, String reason, String supportingDocumentNote) {
        this.requestNumber = requestNumber;
        this.member = member;
        this.membership = membership;
        this.startDate = startDate;
        this.endDate = endDate;
        this.requestedDays = requestedDays;
        this.reason = reason;
        this.supportingDocumentNote = supportingDocumentNote;
        this.status = FreezeRequestStatus.PENDING;
    }

    @PrePersist
    protected void onCreate() {
        this.submissionTimestamp = LocalDateTime.now();
    }

    // Getters and Setters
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

    public User getMember() {
        return member;
    }

    public void setMember(User member) {
        this.member = member;
    }

    public Membership getMembership() {
        return membership;
    }

    public void setMembership(Membership membership) {
        this.membership = membership;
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

    public User getDecidedBy() {
        return decidedBy;
    }

    public void setDecidedBy(User decidedBy) {
        this.decidedBy = decidedBy;
    }
}
