package com.campusepulse.campus_pulse.dto;

import java.time.LocalDateTime;
import java.util.UUID;
import com.campusepulse.campus_pulse.entity.RegistrationStatus;

public class RegistrationResponse {

    private UUID registrationId;
    private UUID eventId;
    private String eventTitle;
    private LocalDateTime registrationDate;
    private String ticketCode;
    private RegistrationStatus status;

    public RegistrationResponse(
            UUID registrationId,
            String eventTitle,
            LocalDateTime registrationDate,
            String ticketCode,
            RegistrationStatus status) {

        this.registrationId = registrationId;
        this.eventTitle = eventTitle;
        this.registrationDate = registrationDate;
        this.ticketCode = ticketCode;
        this.status = status;
    }
    public RegistrationResponse(UUID registrationId, String eventTitle, LocalDateTime registrationDate,
                                String ticketCode, RegistrationStatus status, UUID eventId) {
        this(registrationId, eventTitle, registrationDate, ticketCode, status);
        this.eventId = eventId;
    }

    public UUID getEventId() { return eventId; }

    public UUID getRegistrationId() {
        return registrationId;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public LocalDateTime getRegistrationDate() {
        return registrationDate;
    }
    public String getTicketCode() {
        return ticketCode;
    }
    public RegistrationStatus getStatus() {
        return status;
    }
}