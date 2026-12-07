
package com.campusepulse.campus_pulse.controller;
import org.springframework.http.ResponseEntity;

import com.campusepulse.campus_pulse.dto.NotificationPreferenceRequest;
import com.campusepulse.campus_pulse.entity.User;
import com.campusepulse.campus_pulse.service.NotificationPreferenceService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.UUID;

import java.util.List;
import org.springframework.web.bind.annotation.PutMapping;
import com.campusepulse.campus_pulse.dto.NotificationPreferenceResponse;

@RestController
@RequestMapping("/api/notification-preferences")
public class NotificationPreferenceController {

    private final NotificationPreferenceService preferenceService;

    public NotificationPreferenceController(
            NotificationPreferenceService preferenceService) {
        this.preferenceService = preferenceService;
    }

    @PostMapping
    public NotificationPreferenceResponse createPreference(@RequestBody NotificationPreferenceRequest request,
            @AuthenticationPrincipal User user) {

        return preferenceService.createPreference(
                user.getEmail(),
                request
        );
    }

    @GetMapping("/my")
    public List<NotificationPreferenceResponse> getMyPreferences(
            @AuthenticationPrincipal User user) {

        return preferenceService.getMyPreferences(user.getEmail());
    }
    @PutMapping("/{id}")
    public ResponseEntity<NotificationPreferenceResponse> updatePreference(
            @PathVariable UUID id,
            @RequestBody NotificationPreferenceRequest request,
            @AuthenticationPrincipal User user) {

        return ResponseEntity.ok(
                preferenceService.updatePreference(
                        user.getEmail(),
                        id,
                        request
                )
        );
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePreference(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {

        preferenceService.deletePreference(user.getEmail(), id);

        return ResponseEntity.noContent().build();
    }
}
