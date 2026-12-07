package com.campusepulse.campus_pulse.dto;

import jakarta.validation.constraints.NotBlank;

public class CheckInRequest {

    @NotBlank
    private String ticketCode;

    public String getTicketCode() {
        return ticketCode;
    }

    public void setTicketCode(String ticketCode) {
        this.ticketCode = ticketCode;
    }
}