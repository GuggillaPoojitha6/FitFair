package com.fitfair.dto;

import com.fitfair.enums.MembershipStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class MembershipDto {
    private Long id;
    private String membershipNumber;
    private Long userId;
    private String memberUsername;
    private String memberFullName;
    private String memberEmail;
    private String planName;
    private LocalDate startDate;
    private LocalDate expiryDate;
    private LocalDate originalExpiryDate;
    private MembershipStatus status;
    private int totalFreezeDaysUsed;
    private int daysExtended;
    private LocalDateTime createdAt;

    public MembershipDto() {
    }

    public MembershipDto(Long id, String membershipNumber, Long userId, String memberUsername,
                         String memberFullName, String memberEmail, String planName,
                         LocalDate startDate, LocalDate expiryDate, LocalDate originalExpiryDate,
                         MembershipStatus status, int totalFreezeDaysUsed, int daysExtended,
                         LocalDateTime createdAt) {
        this.id = id;
        this.membershipNumber = membershipNumber;
        this.userId = userId;
        this.memberUsername = memberUsername;
        this.memberFullName = memberFullName;
        this.memberEmail = memberEmail;
        this.planName = planName;
        this.startDate = startDate;
        this.expiryDate = expiryDate;
        this.originalExpiryDate = originalExpiryDate;
        this.status = status;
        this.totalFreezeDaysUsed = totalFreezeDaysUsed;
        this.daysExtended = daysExtended;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMembershipNumber() {
        return membershipNumber;
    }

    public void setMembershipNumber(String membershipNumber) {
        this.membershipNumber = membershipNumber;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public LocalDate getOriginalExpiryDate() {
        return originalExpiryDate;
    }

    public void setOriginalExpiryDate(LocalDate originalExpiryDate) {
        this.originalExpiryDate = originalExpiryDate;
    }

    public MembershipStatus getStatus() {
        return status;
    }

    public void setStatus(MembershipStatus status) {
        this.status = status;
    }

    public int getTotalFreezeDaysUsed() {
        return totalFreezeDaysUsed;
    }

    public void setTotalFreezeDaysUsed(int totalFreezeDaysUsed) {
        this.totalFreezeDaysUsed = totalFreezeDaysUsed;
    }

    public int getDaysExtended() {
        return daysExtended;
    }

    public void setDaysExtended(int daysExtended) {
        this.daysExtended = daysExtended;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
