
package com.campusepulse.campus_pulse.service;

import com.campusepulse.campus_pulse.dto.EventBookmarkResponse;
import com.campusepulse.campus_pulse.entity.Event;
import com.campusepulse.campus_pulse.entity.EventBookmark;
import com.campusepulse.campus_pulse.dto.EventBookmarkResponse;
import com.campusepulse.campus_pulse.entity.User;
import com.campusepulse.campus_pulse.repository.EventBookmarkRepository;
import com.campusepulse.campus_pulse.repository.EventRepository;
import com.campusepulse.campus_pulse.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.campusepulse.campus_pulse.exception.DuplicateBookmarkException;

import java.util.List;
import java.util.UUID;

@Service
public class EventBookmarkService {

    private final EventBookmarkRepository bookmarkRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public EventBookmarkService(
            EventBookmarkRepository bookmarkRepository,
            EventRepository eventRepository,
            UserRepository userRepository) {
        this.bookmarkRepository = bookmarkRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    public EventBookmarkResponse bookmarkEvent(UUID userId, UUID eventId) {

        if (bookmarkRepository.existsByUser_IdAndEvent_Id(userId, eventId)) {
            throw new DuplicateBookmarkException("Event is already bookmarked");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        EventBookmark bookmark = new EventBookmark();
        bookmark.setUser(user);
        bookmark.setEvent(event);

        EventBookmark savedBookmark = bookmarkRepository.save(bookmark);

        return convertToResponse(savedBookmark);
    }

    public List<EventBookmarkResponse> getMyBookmarks(UUID userId) {

        return bookmarkRepository.findByUser_Id(userId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }
    @Transactional
    public void removeBookmark(UUID userId, UUID eventId) {
        bookmarkRepository.deleteByUser_IdAndEvent_Id(userId, eventId);
    }

    private EventBookmarkResponse convertToResponse(EventBookmark bookmark) {

        return new EventBookmarkResponse(
                bookmark.getId(),
                bookmark.getEvent().getId(),
                bookmark.getEvent().getTitle(),
                bookmark.getEvent().getStartDateTime()
        );
    }
}
