package com.fitfair.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class FreezeRequestCreateDto {

    private Long membershipId;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    @NotBlank(message = "Reason for freeze request is required")
    private String reason;

    private String supportingDocumentNote;

    public FreezeRequestCreateDto() {
    }

    public FreezeRequestCreateDto(Long membershipId, LocalDate startDate, LocalDate endDate, String reason, String supportingDocumentNote) {
        this.membershipId = membershipId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
        this.supportingDocumentNote = supportingDocumentNote;
    }

    public Long getMembershipId() {
        return membershipId;
    }

    public void setMembershipId(Long membershipId) {
        this.membershipId = membershipId;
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
}
