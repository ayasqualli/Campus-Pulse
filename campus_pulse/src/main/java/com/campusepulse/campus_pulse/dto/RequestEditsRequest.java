package com.campusepulse.campus_pulse.dto;

import jakarta.validation.constraints.NotBlank;

public class RequestEditsRequest {

    @NotBlank(message = "Feedback cannot be empty")
    private String feedback;

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }
}