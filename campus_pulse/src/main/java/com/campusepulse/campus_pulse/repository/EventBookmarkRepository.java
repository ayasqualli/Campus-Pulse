
package com.campusepulse.campus_pulse.repository;

import com.campusepulse.campus_pulse.entity.EventBookmark;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EventBookmarkRepository
        extends JpaRepository<EventBookmark, UUID> {

    boolean existsByUser_IdAndEvent_Id(UUID userId, UUID eventId);

    List<EventBookmark> findByUser_Id(UUID userId);

    void deleteByUser_IdAndEvent_Id(UUID userId, UUID eventId);
}
