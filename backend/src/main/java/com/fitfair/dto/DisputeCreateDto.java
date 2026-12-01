package com.fitfair.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class DisputeCreateDto {

    private Long freezeRequestId;

    @NotBlank(message = "Title is required")
    @Size(max = 150, message = "Title cannot exceed 150 characters")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;

    public DisputeCreateDto() {
    }

    public DisputeCreateDto(Long freezeRequestId, String title, String description) {
        this.freezeRequestId = freezeRequestId;
        this.title = title;
        this.description = description;
    }

    public Long getFreezeRequestId() {
        return freezeRequestId;
    }

    public void setFreezeRequestId(Long freezeRequestId) {
        this.freezeRequestId = freezeRequestId;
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
}
