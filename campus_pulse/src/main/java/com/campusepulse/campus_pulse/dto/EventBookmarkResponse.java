
package com.campusepulse.campus_pulse.dto;

import java.time.LocalDateTime;
import java.util.UUID;


public class EventBookmarkResponse {

    private UUID id;
    private UUID eventId;
    private String eventTitle;
    private LocalDateTime eventDate;

    public EventBookmarkResponse(
            UUID id,
            UUID eventId,
            String eventTitle,
            LocalDateTime eventDate) {
        this.id = id;
        this.eventId = eventId;
        this.eventTitle = eventTitle;
        this.eventDate = eventDate;
    }

    public UUID getId() {
        return id;
    }

    public UUID getEventId() {
        return eventId;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public LocalDateTime getEventDate() {
        return eventDate;
    }
}
