
package com.campusepulse.campus_pulse.repository;
import com.campusepulse.campus_pulse.entity.EventStatus;
import com.campusepulse.campus_pulse.entity.EventType;
import java.util.List;

import com.campusepulse.campus_pulse.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface EventRepository extends JpaRepository<Event, UUID> {
    List<Event> findByStatus(EventStatus status);
    List<Event> findByStatusAndEventType(EventStatus status, EventType eventType);
    List<Event> findByStatusAndTitleContainingIgnoreCase(
            EventStatus status, String keyword);
    List<Event> findByStatusAndEventTypeAndTitleContainingIgnoreCase(
            EventStatus status, EventType eventType, String keyword);
}
