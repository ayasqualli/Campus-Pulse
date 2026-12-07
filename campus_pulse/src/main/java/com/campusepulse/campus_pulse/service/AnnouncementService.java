
package com.campusepulse.campus_pulse.service;

import com.campusepulse.campus_pulse.dto.AnnouncementRequest;
import com.campusepulse.campus_pulse.entity.Announcement;
import com.campusepulse.campus_pulse.repository.AnnouncementRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final NotificationService notificationService;

    public AnnouncementService(
            AnnouncementRepository announcementRepository,
            NotificationService notificationService) {

        this.announcementRepository = announcementRepository;
        this.notificationService = notificationService;
    }

    public Announcement publishAnnouncement(AnnouncementRequest request) {
        Announcement announcement = new Announcement();

        announcement.setTitle(request.getTitle());
        announcement.setBody(request.getBody());
        announcement.setPriority(request.isPriority());
        announcement.setPublishedAt(LocalDateTime.now());

        Announcement savedAnnouncement = announcementRepository.save(announcement);

        notificationService.sendNotificationToAllStudents(
                savedAnnouncement.getTitle() + ": " + savedAnnouncement.getBody(),
                savedAnnouncement.isPriority()
        );

        return savedAnnouncement;
    }

    public List<Announcement> getAllAnnouncements() {
        return announcementRepository.findAllByOrderByPublishedAtDesc();
    }
}
