package com.fitfair.entity;

import com.fitfair.enums.DisputeStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "disputes")
public class Dispute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "dispute_number", nullable = false, unique = true, length = 50)
    private String disputeNumber;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User member;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "freeze_request_id")
    private FreezeRequest freezeRequest;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DisputeStatus status = DisputeStatus.OPEN;

    @Column(name = "submission_timestamp", nullable = false, updatable = false)
    private LocalDateTime submissionTimestamp;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assigned_staff_id")
    private User assignedStaff;

    @Column(name = "resolution_remarks", length = 2000)
    private String resolutionRemarks;

    @Column(name = "resolution_timestamp")
    private LocalDateTime resolutionTimestamp;

    public Dispute() {
    }

    public Dispute(String disputeNumber, User member, FreezeRequest freezeRequest, String title, String description) {
        this.disputeNumber = disputeNumber;
        this.member = member;
        this.freezeRequest = freezeRequest;
        this.title = title;
        this.description = description;
        this.status = DisputeStatus.OPEN;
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

    public String getDisputeNumber() {
        return disputeNumber;
    }

    public void setDisputeNumber(String disputeNumber) {
        this.disputeNumber = disputeNumber;
    }

    public User getMember() {
        return member;
    }

    public void setMember(User member) {
        this.member = member;
    }

    public FreezeRequest getFreezeRequest() {
        return freezeRequest;
    }

    public void setFreezeRequest(FreezeRequest freezeRequest) {
        this.freezeRequest = freezeRequest;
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

    public User getAssignedStaff() {
        return assignedStaff;
    }

    public void setAssignedStaff(User assignedStaff) {
        this.assignedStaff = assignedStaff;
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
