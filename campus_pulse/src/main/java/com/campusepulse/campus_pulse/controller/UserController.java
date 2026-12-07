package com.campusepulse.campus_pulse.controller;

import com.campusepulse.campus_pulse.service.UserService;
import org.springframework.web.bind.annotation.*;
import com.campusepulse.campus_pulse.dto.RegisterRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.campusepulse.campus_pulse.entity.User;
import com.campusepulse.campus_pulse.dto.LoginRequest;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }


    @GetMapping("/test")
    public String test() {
        return "Campus Pulse API is working!";
    }

    @PostMapping("/register")
    public String register(@Valid @RequestBody RegisterRequest request) {
        User user = userService.registerUser(request);

        return "Registration successful! User ID: " + user.getId();
    }
    @PostMapping("/login")
    public String login(@Valid @RequestBody LoginRequest request) {

        String token = userService.loginUser(
                request.getEmail(),
                request.getPassword()
        );

        return token;
    }
    @GetMapping("/me")
    public java.util.Map<String, Object> me(
            @org.springframework.security.core.annotation.AuthenticationPrincipal User user) {
        return java.util.Map.of("id", user.getId(), "fullName", user.getFullName(),
                "email", user.getEmail(), "role", user.getRole());
    }

    @GetMapping("/protected-test")
    public String protectedTest() {
        return "You successfully accessed a protected endpoint!";
    }

}