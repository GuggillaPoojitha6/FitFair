package com.fitfair.dto;

public class FreezeDecisionDto {

    private String remarks;

    public FreezeDecisionDto() {
    }

    public FreezeDecisionDto(String remarks) {
        this.remarks = remarks;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
