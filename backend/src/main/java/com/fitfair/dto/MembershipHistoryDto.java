package com.fitfair.dto;

import com.fitfair.enums.ActionType;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class MembershipHistoryDto {
    private Long id;
    private Long membershipId;
    private String membershipNumber;
    private LocalDate previousExpiryDate;
    private LocalDate newExpiryDate;
    private int daysAdded;
    private ActionType actionType;
    private String explanation;
    private Long actorId;
    private String actorUsername;
    private String actorRole;
    private LocalDateTime timestamp;

    public MembershipHistoryDto() {
    }

    public MembershipHistoryDto(Long id, Long membershipId, String membershipNumber,
                               LocalDate previousExpiryDate, LocalDate newExpiryDate,
                               int daysAdded, ActionType actionType, String explanation,
                               Long actorId, String actorUsername, String actorRole,
                               LocalDateTime timestamp) {
        this.id = id;
        this.membershipId = membershipId;
        this.membershipNumber = membershipNumber;
        this.previousExpiryDate = previousExpiryDate;
        this.newExpiryDate = newExpiryDate;
        this.daysAdded = daysAdded;
        this.actionType = actionType;
        this.explanation = explanation;
        this.actorId = actorId;
        this.actorUsername = actorUsername;
        this.actorRole = actorRole;
        this.timestamp = timestamp;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public LocalDate getPreviousExpiryDate() {
        return previousExpiryDate;
    }

    public void setPreviousExpiryDate(LocalDate previousExpiryDate) {
        this.previousExpiryDate = previousExpiryDate;
    }

    public LocalDate getNewExpiryDate() {
        return newExpiryDate;
    }

    public void setNewExpiryDate(LocalDate newExpiryDate) {
        this.newExpiryDate = newExpiryDate;
    }

    public int getDaysAdded() {
        return daysAdded;
    }

    public void setDaysAdded(int daysAdded) {
        this.daysAdded = daysAdded;
    }

    public ActionType getActionType() {
        return actionType;
    }

    public void setActionType(ActionType actionType) {
        this.actionType = actionType;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public Long getActorId() {
        return actorId;
    }

    public void setActorId(Long actorId) {
        this.actorId = actorId;
    }

    public String getActorUsername() {
        return actorUsername;
    }

    public void setActorUsername(String actorUsername) {
        this.actorUsername = actorUsername;
    }

    public String getActorRole() {
        return actorRole;
    }

    public void setActorRole(String actorRole) {
        this.actorRole = actorRole;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
