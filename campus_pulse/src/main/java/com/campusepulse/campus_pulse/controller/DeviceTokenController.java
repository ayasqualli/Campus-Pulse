package com.campusepulse.campus_pulse.controller;

import com.campusepulse.campus_pulse.dto.DeviceTokenRequest;
import com.campusepulse.campus_pulse.entity.User;
import com.campusepulse.campus_pulse.service.DeviceTokenService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/device-tokens")
public class DeviceTokenController {

    private final DeviceTokenService deviceTokenService;

    public DeviceTokenController(DeviceTokenService deviceTokenService) {
        this.deviceTokenService = deviceTokenService;
    }

    @PostMapping
    public ResponseEntity<String> registerToken(
            @Valid @RequestBody DeviceTokenRequest request,
            Authentication authentication) {

        User user = (User) authentication.getPrincipal();

        deviceTokenService.saveToken(request.getToken(), user);

        return ResponseEntity.ok("Device token registered successfully!");
    }
}