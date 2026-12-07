package com.campusepulse.campus_pulse.repository;

import com.campusepulse.campus_pulse.entity.EventRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;
import com.campusepulse.campus_pulse.entity.RegistrationStatus;

import java.util.UUID;

public interface EventRegistrationRepository
        extends JpaRepository<EventRegistration, UUID> {
    //Check duplicate registration
    boolean existsByUser_IdAndEvent_Id(UUID userId, UUID eventId);
    //Count registrations
    long countByEvent_Id(UUID eventId);
    Optional<EventRegistration> findByUser_EmailAndEvent_Id(
            String email, UUID eventId);
    List<EventRegistration> findByUser_Email(String email);
    Optional<EventRegistration> findByTicketCode(String ticketCode);
    long countByEvent_IdAndStatus(
            UUID eventId,
            RegistrationStatus status
    );
    long countByEvent_IdAndStatusAndAttendedTrue(
            UUID eventId,
            RegistrationStatus status
    );

    long countByEvent_IdAndStatusAndAttendedFalse(
            UUID eventId,
            RegistrationStatus status
    );
}