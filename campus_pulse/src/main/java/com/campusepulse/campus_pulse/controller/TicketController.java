
package com.campusepulse.campus_pulse.controller;

import com.campusepulse.campus_pulse.service.EventRegistrationService;
import com.campusepulse.campus_pulse.entity.User;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final EventRegistrationService registrationService;

    public TicketController(EventRegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping("/{registrationId}/qr")
    public ResponseEntity<byte[]> getQrCode(
            @PathVariable UUID registrationId,
            @AuthenticationPrincipal User user) throws Exception {

        byte[] qrImage = registrationService.getTicketQrCode(
                registrationId,
                user.getId()
        );

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(qrImage);
    }
}
