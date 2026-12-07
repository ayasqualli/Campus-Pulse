package com.campusepulse.campus_pulse.service;

import com.campusepulse.campus_pulse.repository.UserRepository;
import org.springframework.stereotype.Service;
import com.campusepulse.campus_pulse.entity.User;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.campusepulse.campus_pulse.dto.RegisterRequest;
import com.campusepulse.campus_pulse.entity.UserRole;
import com.campusepulse.campus_pulse.security.JwtService;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    public User saveUser(User user) {
        return userRepository.save(user);
    }
    public User registerUser(RegisterRequest request) {

        //  Check whether the email already exists
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new EmailAlreadyExistsException("Email already registered");
        }

        // Create a new User object
        User user = new User();

        // Copy the registration information
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());

        //  Hash the password
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Assign the default role
        user.setRole(UserRole.STUDENT);

        // Save the user in MySQL
        return userRepository.save(user);
    }

    public String loginUser(String email, String password) {

        //  Find the user by email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        //  Verify the password
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        //  Generate a JWT token
        String token = jwtService.generateToken(user.getEmail());

        //  Return the token
        return token;
    }
    public void resetPassword(String email, String newPassword) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);
        System.out.println("Password reset completed for: " + email);
    }

}