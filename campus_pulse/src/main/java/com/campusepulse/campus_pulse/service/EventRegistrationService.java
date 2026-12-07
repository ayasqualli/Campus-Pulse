package com.campusepulse.campus_pulse.service;

import com.campusepulse.campus_pulse.entity.EventRegistration;
import com.campusepulse.campus_pulse.exception.InvalidTicketException;
import com.campusepulse.campus_pulse.repository.EventRegistrationRepository;
import com.campusepulse.campus_pulse.repository.EventRepository;
import com.campusepulse.campus_pulse.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.UUID;
import com.campusepulse.campus_pulse.entity.Event;
import java.util.List;
import com.campusepulse.campus_pulse.dto.RegistrationResponse;
import com.campusepulse.campus_pulse.service.DuplicateRegistrationException;
import com.campusepulse.campus_pulse.service.QrCodeService;
import com.campusepulse.campus_pulse.exception.AlreadyCheckedInException;
import com.campusepulse.campus_pulse.entity.RegistrationStatus;
import com.campusepulse.campus_pulse.dto.AttendanceStatisticsResponse;
import com.campusepulse.campus_pulse.entity.User;


@Service
public class EventRegistrationService {

    private final EventRegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final QrCodeService qrCodeService;
    private final GoogleCalendarOAuthService googleCalendarOAuthService;

    public EventRegistrationService(
            EventRegistrationRepository registrationRepository,
            EventRepository eventRepository,
            UserRepository userRepository,QrCodeService qrCodeService, GoogleCalendarOAuthService googleCalendarOAuthService) {

        this.registrationRepository = registrationRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.qrCodeService = qrCodeService;
        this.googleCalendarOAuthService = googleCalendarOAuthService;
    }

    public EventRegistration registerStudent(String email, java.util.UUID eventId) {

        //  Find the student
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        //  Find the event
        var event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        // Only approved events can be registered for
        if (event.getStatus() != com.campusepulse.campus_pulse.entity.EventStatus.APPROVED) {
            throw new RuntimeException("This event is not available for registration");
        }
        if (!event.getEndDateTime().isAfter(LocalDateTime.now())) {
            throw new RuntimeException("This event has already ended");
        }

        // Prevent duplicate registration
        var existingRegistration = registrationRepository
                .findByUser_EmailAndEvent_Id(email, eventId);

        if (existingRegistration.isPresent()) {

            var registration = existingRegistration.get();

            if (registration.getStatus() == RegistrationStatus.CONFIRMED) {
                throw new DuplicateRegistrationException(
                        "You have already registered for this event"
                );
            }
            if (registration.isAttended()) {
                throw new RuntimeException(
                        "You have already attended this event"
                );
            }

            if (registrationRepository.countByEvent_IdAndStatus(
                    eventId, RegistrationStatus.CONFIRMED
            ) >= event.getCapacity()) {
                throw new RuntimeException("This event is full");
            }


            // Reactivate cancelled registration
            registration.setStatus(RegistrationStatus.CONFIRMED);
            registration.setRegistrationDate(LocalDateTime.now());
            registration.setTicketCode(UUID.randomUUID().toString());


            EventRegistration savedRegistration =
                    registrationRepository.save(registration);

            addToGoogleCalendarIfConnected(user, event);

            return savedRegistration;
        }

        //  Check event capacity
        if (registrationRepository.countByEvent_IdAndStatus(
                eventId, RegistrationStatus.CONFIRMED
        ) >= event.getCapacity()) {
            throw new RuntimeException("This event is full");
        }
        //  Create the registration
        var registration = new com.campusepulse.campus_pulse.entity.EventRegistration();

        registration.setUser(user);
        registration.setEvent(event);
        registration.setRegistrationDate(java.time.LocalDateTime.now());
        registration.setTicketCode(UUID.randomUUID().toString());

        EventRegistration savedRegistration =
                registrationRepository.save(registration);

        addToGoogleCalendarIfConnected(user, event);

        return savedRegistration;
    }
    private void addToGoogleCalendarIfConnected(User user, Event event) {

        if (!googleCalendarOAuthService.isConnected(user)) {
            return;
        }

        try {
            googleCalendarOAuthService.createCalendarEvent(user, event);
        } catch (Exception ex) {
            System.err.println(
                    "Google Calendar synchronization failed: " + ex.getMessage()
            );
        }
    }
    public void cancelRegistration(String email, UUID eventId) {

        // Find the student's registration
        var registration = registrationRepository
                .findByUser_EmailAndEvent_Id(email, eventId)
                .orElseThrow(() -> new RuntimeException(
                        "You are not registered for this event"
                ));

        // change status of the registration
        registration.setStatus(RegistrationStatus.CANCELLED);

        registrationRepository.save(registration);
    }
    public List<RegistrationResponse> getMyRegistrations(String email) {

        return registrationRepository.findByUser_Email(email)
                .stream()
                .map(registration -> new RegistrationResponse(
                        registration.getId(),
                        registration.getEvent().getTitle(),
                        registration.getRegistrationDate(),
                        registration.getTicketCode(),registration.getStatus(), registration.getEvent().getId()
                ))
                .toList();
    }
    public byte[] getTicketQrCode(UUID registrationId, UUID userId)
            throws Exception {

        EventRegistration registration = registrationRepository
                .findById(registrationId)
                .orElseThrow(() -> new RuntimeException("Registration not found"));

        if (!registration.getUser().getId().equals(userId)) {
            throw new RuntimeException("You are not allowed to access this ticket");
        }

        if (registration.getTicketCode() == null) {
            throw new RuntimeException("Ticket code not found");
        }

        return qrCodeService.generateQrCode(registration.getTicketCode());
    }

    public void checkIn(String ticketCode) {

        // Find the registration using the ticket code
        EventRegistration registration = registrationRepository
                .findByTicketCode(ticketCode)
                .orElseThrow(() -> new RuntimeException("Invalid ticket"));

        // First, check whether the registration is confirmed
        if (registration.getStatus() != RegistrationStatus.CONFIRMED) {
            throw new InvalidTicketException(
                    "This ticket is not valid because the registration is cancelled"
            );
        }

        // Check whether the student has already checked in
        if (registration.isAttended()) {
            throw new AlreadyCheckedInException(
                    "Student has already checked in"
            );
        }

        // Mark the student as attended
        registration.setAttended(true);

        // Save the updated registration
        registrationRepository.save(registration);
    }
    public String generateCalendarFile(String email, UUID eventId) {

        var registration = registrationRepository
                .findByUser_EmailAndEvent_Id(email, eventId)
                .orElseThrow(() -> new RuntimeException(
                        "Registration not found"
                ));

        if (registration.getStatus() != RegistrationStatus.CONFIRMED) {
            throw new RuntimeException(
                    "You must have a confirmed registration to export this event"
            );
        }

        Event event = registration.getEvent();

        String calendarContent =
                "BEGIN:VCALENDAR\r\n" +
                        "VERSION:2.0\r\n" +
                        "PRODID:-//Campus Pulse//Event Calendar//EN\r\n" +
                        "CALSCALE:GREGORIAN\r\n" +
                        "METHOD:PUBLISH\r\n" +
                        "BEGIN:VEVENT\r\n" +
                        "UID:" + event.getId() + "@campuspulse\r\n" +
                        "DTSTAMP:" + java.time.LocalDateTime.now()
                        .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss")) + "\r\n" +
                        "SUMMARY:" + event.getTitle() + "\r\n" +
                        "DESCRIPTION:" + event.getDescription() + "\r\n" +
                        "LOCATION:" + event.getLocation() + "\r\n" +
                        "DTSTART;TZID=Africa/Casablanca:" + event.getStartDateTime()
                        .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss")) + "\r\n" +
                        "DTEND;TZID=Africa/Casablanca:" + event.getEndDateTime()
                        .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss")) + "\r\n" +
                        "END:VEVENT\r\n" +
                        "END:VCALENDAR\r\n";

        return calendarContent;
    }


    public AttendanceStatisticsResponse getAttendanceStatistics(
            UUID eventId, User currentUser) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        boolean isAdmin = currentUser.getRole() ==
                com.campusepulse.campus_pulse.entity.UserRole.STUDENT_ACTIVITIES_ADMIN;

        boolean isOwner = event.getHost() != null &&
                event.getHost().getId().equals(currentUser.getId());

        if (!isAdmin && !isOwner) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You are not allowed to view these statistics"
            );
        }

        long total = registrationRepository.countByEvent_IdAndStatus(
                eventId, RegistrationStatus.CONFIRMED
        );

        long attended = registrationRepository
                .countByEvent_IdAndStatusAndAttendedTrue(
                        eventId, RegistrationStatus.CONFIRMED
                );

        long notAttended = registrationRepository
                .countByEvent_IdAndStatusAndAttendedFalse(
                        eventId, RegistrationStatus.CONFIRMED
                );

        double attendanceRate = total == 0
                ? 0
                : (attended * 100.0) / total;

        return new AttendanceStatisticsResponse(
                total, attended, notAttended, attendanceRate
        );
    }



}