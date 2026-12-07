
package com.campusepulse.campus_pulse.controller;

import com.campusepulse.campus_pulse.entity.User;
import com.campusepulse.campus_pulse.service.GoogleCalendarOAuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/calendar/google")
public class GoogleCalendarController {

    private final GoogleCalendarOAuthService googleCalendarOAuthService;

    public GoogleCalendarController(
            GoogleCalendarOAuthService googleCalendarOAuthService) {
        this.googleCalendarOAuthService = googleCalendarOAuthService;
    }

    @GetMapping("/connect")
    public ResponseEntity<Map<String, String>> connect(
            Authentication authentication) {

        User user = (User) authentication.getPrincipal();

        String authorizationUrl =
                googleCalendarOAuthService.generateAuthorizationUrl(user);

        return ResponseEntity.ok(
                Map.of("authorizationUrl", authorizationUrl)
        );
    }

    @GetMapping("/callback")
    public ResponseEntity<String> callback(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String error) {

        if (error != null) {
            return ResponseEntity.badRequest()
                    .body("Google Calendar connection was cancelled or denied.");
        }

        if (code == null || state == null) {
            return ResponseEntity.badRequest()
                    .body("Missing Google authorization code or state.");
        }

        googleCalendarOAuthService.completeAuthorization(code, state);

        return ResponseEntity.ok(
                "Google Calendar connected successfully!"
        );
    }

    @GetMapping("/refresh")
    public ResponseEntity<String> refresh(Authentication authentication) {

        User user = (User) authentication.getPrincipal();

        googleCalendarOAuthService.refreshAccessToken(user);

        return ResponseEntity.ok("Google access token refreshed successfully!");
    }

}
