package com.campusepulse.campus_pulse.controller;

import com.campusepulse.campus_pulse.dto.NotificationResponse;
import com.campusepulse.campus_pulse.entity.User;
import com.campusepulse.campus_pulse.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/my")
    public ResponseEntity<List<NotificationResponse>> getMyNotifications(
            @AuthenticationPrincipal User user) {

        return ResponseEntity.ok(
                notificationService.getMyNotifications(user.getEmail())
        );
    }
}