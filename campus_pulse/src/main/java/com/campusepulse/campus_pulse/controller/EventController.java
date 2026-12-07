package com.campusepulse.campus_pulse.controller;

import com.campusepulse.campus_pulse.entity.Event;
import com.campusepulse.campus_pulse.service.EventService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import com.campusepulse.campus_pulse.entity.EventType;
import com.campusepulse.campus_pulse.dto.RequestEditsRequest;

import java.util.List;
import java.util.UUID;

import com.campusepulse.campus_pulse.dto.EventRequest;
import com.campusepulse.campus_pulse.entity.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;
import java.io.IOException;


@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;


    public EventController(
            EventService eventService) {

        this.eventService = eventService;

    }

    @PostMapping
    public Event createEvent(
            @Valid @RequestBody EventRequest request,
            @AuthenticationPrincipal User currentUser) {

        return eventService.createEvent(request, currentUser);
    }
    @GetMapping
    public List<Event> getAllEvents() {
        return eventService.getAllEvents();
    }
    @GetMapping("/approved")
    public List<Event> getApprovedEvents(
            @RequestParam(required = false) EventType type,
            @RequestParam(required = false) String keyword) {

        return eventService.getApprovedEvents(type, keyword);
    }

    @PutMapping("/{id}/approve")
    public Event approveEvent(@PathVariable java.util.UUID id) {
        return eventService.approveEvent(id);
    }
    @PutMapping("/{id}/reject")
    public Event rejectEvent(@PathVariable java.util.UUID id) {
        return eventService.rejectEvent(id);
    }
    @GetMapping("/approved/search")
    public List<Event> searchApprovedEvents(
            @RequestParam String keyword) {

        return eventService.searchApprovedEvents(keyword);
    }
    @PutMapping("/{id}/request-edits")
    public ResponseEntity<Event> requestEdits(
            @PathVariable UUID id,
            @Valid @RequestBody RequestEditsRequest request) {


        Event updatedEvent = eventService.requestEdits(
                id,
                request.getFeedback()
        );

        return ResponseEntity.ok(updatedEvent);
    }
    @PostMapping(
            value = "/{id}/poster",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<Event> uploadPoster(
            @PathVariable UUID id,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal User currentUser) throws IOException {

        Event updatedEvent = eventService.uploadPoster(id, file, currentUser);

        return ResponseEntity.ok(updatedEvent);
    }
}