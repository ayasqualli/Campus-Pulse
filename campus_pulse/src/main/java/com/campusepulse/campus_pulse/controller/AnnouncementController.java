
package com.campusepulse.campus_pulse.controller;

import com.campusepulse.campus_pulse.dto.AnnouncementRequest;
import com.campusepulse.campus_pulse.entity.Announcement;
import com.campusepulse.campus_pulse.service.AnnouncementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @PostMapping
    public ResponseEntity<Announcement> publishAnnouncement(
            @Valid @RequestBody AnnouncementRequest request) {

        Announcement announcement =
                announcementService.publishAnnouncement(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(announcement);
    }

    @GetMapping
    public ResponseEntity<List<Announcement>> getAllAnnouncements() {
        return ResponseEntity.ok(
                announcementService.getAllAnnouncements()
        );
    }
}
