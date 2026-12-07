package com.campusepulse.campus_pulse.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class NotificationResponse {

    private UUID id;
    private String message;
    private LocalDateTime sentAt;
    private boolean priority;

    public NotificationResponse(
            UUID id,
            String message,
            LocalDateTime sentAt,
            boolean priority) {
        this.id = id;
        this.message = message;
        this.sentAt = sentAt;
        this.priority = priority;
    }

    public UUID getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public boolean isPriority() {
        return priority;
    }
}