package com.campusepulse.campus_pulse.controller;

import com.campusepulse.campus_pulse.service.EventRegistrationService;
import org.springframework.web.bind.annotation.*;
import com.campusepulse.campus_pulse.entity.User;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import java.util.List;
import com.campusepulse.campus_pulse.dto.RegistrationResponse;
import com.campusepulse.campus_pulse.dto.CheckInRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/registrations")
public class EventRegistrationController {

    private final EventRegistrationService registrationService;

    public EventRegistrationController(
            EventRegistrationService registrationService) {
        this.registrationService = registrationService;
    }
    @PostMapping("/{eventId}")
    public String registerForEvent(
            @PathVariable UUID eventId,
            @AuthenticationPrincipal User user) {

        var registration = registrationService.registerStudent(
                user.getEmail(),
                eventId
        );

        return "Registration successful! Registration ID: "
                + registration.getId();
    }
    @DeleteMapping("/{eventId}")
    public ResponseEntity<String> cancelRegistration(
            @PathVariable UUID eventId,
            @AuthenticationPrincipal User user) {

        registrationService.cancelRegistration(
                user.getEmail(),
                eventId
        );

        return ResponseEntity.ok("Registration cancelled successfully!");
    }
    @GetMapping("/my")
    public List<RegistrationResponse> getMyRegistrations(
            @AuthenticationPrincipal User user) {

        return registrationService.getMyRegistrations(user.getEmail());
    }
    @PostMapping("/check-in")
    public ResponseEntity<String> checkIn(
            @Valid @RequestBody CheckInRequest request) {

        registrationService.checkIn(request.getTicketCode());

        return ResponseEntity.ok("Student checked in successfully!");
    }


    @GetMapping("/{eventId}/calendar")
    public ResponseEntity<byte[]> exportCalendar(
            @PathVariable UUID eventId,
            @AuthenticationPrincipal User user) {

        String calendarContent = registrationService.generateCalendarFile(
                user.getEmail(),
                eventId
        );

        byte[] file = calendarContent.getBytes(StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"campus-event.ics\"")
                .contentType(MediaType.parseMediaType("text/calendar"))
                .body(file);
    }
    @GetMapping("/{eventId}/attendance-statistics")
    public ResponseEntity<com.campusepulse.campus_pulse.dto.AttendanceStatisticsResponse>
    getAttendanceStatistics(
            @PathVariable UUID eventId,
            @AuthenticationPrincipal User currentUser) {

        return ResponseEntity.ok(
                registrationService.getAttendanceStatistics(
                        eventId, currentUser
                )
        );
    }
}