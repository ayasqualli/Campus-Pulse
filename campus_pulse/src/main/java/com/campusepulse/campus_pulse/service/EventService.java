package com.campusepulse.campus_pulse.service;

import com.campusepulse.campus_pulse.entity.Event;
import com.campusepulse.campus_pulse.repository.EventRepository;
import org.springframework.stereotype.Service;
import com.campusepulse.campus_pulse.entity.EventStatus;
import com.campusepulse.campus_pulse.dto.EventRequest;
import com.campusepulse.campus_pulse.entity.EventType;
import com.campusepulse.campus_pulse.factory.EventFactory;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.UUID;
import com.campusepulse.campus_pulse.entity.User;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final EventFactory eventFactory;
    private final NotificationService notificationService;
    private final FileStorageService fileStorageService;

    public EventService(EventRepository eventRepository,
                        EventFactory eventFactory,
                        NotificationService notificationService,
                        FileStorageService fileStorageService) {

        this.eventRepository = eventRepository;
        this.eventFactory = eventFactory;
        this.notificationService = notificationService;
        this.fileStorageService = fileStorageService;
    }

    public Event createEvent(EventRequest request, User host) {

        if (request.getCapacity() == null ||
                request.getCapacity() <= 0) {
            throw new RuntimeException("Capacity must be greater than zero");
        }

        if (request.getStartDateTime() == null ||
                request.getEndDateTime() == null ||
                !request.getEndDateTime().isAfter(request.getStartDateTime())) {
            throw new RuntimeException("Invalid event dates");
        }

        Event event = eventFactory.createEvent(request);
        event.setHost(host);

        return eventRepository.save(event);
    }
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }
    public List<Event> getApprovedEvents(EventType type, String keyword) {

        if (type != null && keyword != null && !keyword.isBlank()) {
            return eventRepository
                    .findByStatusAndEventTypeAndTitleContainingIgnoreCase(
                            EventStatus.APPROVED, type, keyword
                    );
        }

        if (type != null) {
            return eventRepository.findByStatusAndEventType(
                    EventStatus.APPROVED, type);
        }

        if (keyword != null && !keyword.isBlank()) {
            return eventRepository
                    .findByStatusAndTitleContainingIgnoreCase(
                            EventStatus.APPROVED, keyword);
        }

        return eventRepository.findByStatus(EventStatus.APPROVED);
    }
    public List<Event> searchApprovedEvents(String keyword) {
        return eventRepository.findByStatusAndTitleContainingIgnoreCase(
                EventStatus.APPROVED, keyword
        );
    }
    public Event approveEvent(UUID id) {

        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        if (event.getStatus() != EventStatus.PENDING) {
            throw new RuntimeException("Only pending events can be approved");
        }

        event.setStatus(EventStatus.APPROVED);

        Event approvedEvent = eventRepository.save(event);

        notificationService.sendTargetedNotification(
                List.of(approvedEvent.getEventType().name()),
                "New approved event: " + approvedEvent.getTitle(),
                false
        );

        return approvedEvent;
    }
    public Event rejectEvent(java.util.UUID id) {

        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        if (event.getStatus() != EventStatus.PENDING) {
            throw new RuntimeException("Only pending events can be rejected");
        }

        event.setStatus(EventStatus.REJECTED);

        return eventRepository.save(event);
    }
    public Event requestEdits(UUID eventId, String feedback) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        if (event.getStatus() != EventStatus.PENDING) {
            throw new RuntimeException("Only pending events can receive edit requests");
        }

        event.setStatus(EventStatus.CHANGES_REQUESTED);
        event.setAdminFeedback(feedback);


        return eventRepository.save(event);
    }

    public Event uploadPoster(UUID eventId, MultipartFile file, User currentUser)
            throws IOException {

        //  Find the event
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        //  Check if the current user is an admin
        boolean isAdmin = currentUser.getRole() ==
                com.campusepulse.campus_pulse.entity.UserRole.STUDENT_ACTIVITIES_ADMIN;

        //  Check if the current user created this event
        boolean isOwner = event.getHost() != null &&
                event.getHost().getId().equals(currentUser.getId());

        //  Allow only the owner or an admin
        if (!isOwner && !isAdmin) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You are not allowed to upload a poster for this event"
            );
        }

        //  Save the poster
        String posterUrl = fileStorageService.storeFile(file);

        //  Associate the poster URL with the event
        event.setPosterUrl(posterUrl);

        // 7. Save the updated event in the database
        return eventRepository.save(event);
    }


}