
package com.campusepulse.campus_pulse;
import com.campusepulse.campus_pulse.dto.EventRequest;

import com.campusepulse.campus_pulse.entity.*;
import com.campusepulse.campus_pulse.repository.EventRepository;
import com.campusepulse.campus_pulse.factory.EventFactory;
import com.campusepulse.campus_pulse.service.EventService;
import com.campusepulse.campus_pulse.service.NotificationService;
import com.campusepulse.campus_pulse.service.FileStorageService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private EventFactory eventFactory;

    @Mock
    private NotificationService notificationService;

    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private EventService eventService;

    @Test
    void getAllEventsShouldReturnAllEvents() {

        when(eventRepository.findAll())
                .thenReturn(java.util.List.of(new Event(), new Event()));

        var result = eventService.getAllEvents();

        assertEquals(2, result.size());

        verify(eventRepository).findAll();
    }

    @Test
    void approveEventShouldApprovePendingEvent() {

        UUID eventId = UUID.randomUUID();

        Event event = new Event();
        event.setStatus(EventStatus.PENDING);
        event.setEventType(EventType.WORKSHOP);
        event.setTitle("Java Workshop");

        when(eventRepository.findById(eventId))
                .thenReturn(Optional.of(event));

        when(eventRepository.save(event))
                .thenReturn(event);

        Event result = eventService.approveEvent(eventId);

        assertEquals(EventStatus.APPROVED, result.getStatus());

        verify(eventRepository).save(event);

        verify(notificationService).sendTargetedNotification(
                java.util.List.of("WORKSHOP"),
                "New approved event: Java Workshop",
                false
        );
    }

    @Test
    void approveEventShouldFailWhenEventDoesNotExist() {

        UUID eventId = UUID.randomUUID();

        when(eventRepository.findById(eventId))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> eventService.approveEvent(eventId)
        );

        verify(eventRepository, never()).save(any());
    }
    @Test
    void createEventShouldFailWhenCapacityIsZero() {

        EventRequest request = new EventRequest();
        request.setCapacity(0);

        User host = new User();

        assertThrows(
                RuntimeException.class,
                () -> eventService.createEvent(request, host)
        );

        verify(eventRepository, never()).save(any());
        verify(eventFactory, never()).createEvent(any());
    }
}
