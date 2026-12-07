
package com.campusepulse.campus_pulse.factory;

import com.campusepulse.campus_pulse.entity.Event;
import com.campusepulse.campus_pulse.entity.EventStatus;
import com.campusepulse.campus_pulse.dto.EventRequest;
import org.springframework.stereotype.Component;

@Component
public class EventFactory {

    public Event createEvent(EventRequest request) {

        Event event = new Event();

        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setLocation(request.getLocation());
        event.setStartDateTime(request.getStartDateTime());
        event.setEndDateTime(request.getEndDateTime());
        event.setCapacity(request.getCapacity());
        event.setEventType(request.getEventType());

        event.setStatus(EventStatus.PENDING);

        return event;
    }
}
