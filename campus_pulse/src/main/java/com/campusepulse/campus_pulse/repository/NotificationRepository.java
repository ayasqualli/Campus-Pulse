package com.campusepulse.campus_pulse.repository;

import com.campusepulse.campus_pulse.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NotificationRepository
        extends JpaRepository<Notification, UUID> {

    List<Notification> findByUser_IdOrderBySentAtDesc(UUID userId);
}