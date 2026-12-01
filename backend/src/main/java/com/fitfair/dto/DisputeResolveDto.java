package com.fitfair.dto;

import com.fitfair.enums.DisputeStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DisputeResolveDto {

    @NotNull(message = "Resolution status is required (RESOLVED or REJECTED)")
    private DisputeStatus status;

    @NotBlank(message = "Resolution remarks are mandatory")
    @Size(max = 2000, message = "Remarks cannot exceed 2000 characters")
    private String resolutionRemarks;

    public DisputeResolveDto() {
    }

    public DisputeResolveDto(DisputeStatus status, String resolutionRemarks) {
        this.status = status;
        this.resolutionRemarks = resolutionRemarks;
    }

    public DisputeStatus getStatus() {
        return status;
    }

    public void setStatus(DisputeStatus status) {
        this.status = status;
    }

    public String getResolutionRemarks() {
        return resolutionRemarks;
    }

    public void setResolutionRemarks(String resolutionRemarks) {
        this.resolutionRemarks = resolutionRemarks;
    }
}
