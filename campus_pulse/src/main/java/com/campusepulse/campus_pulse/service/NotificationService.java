package com.campusepulse.campus_pulse.service;
import com.campusepulse.campus_pulse.service.EmailService;
import com.campusepulse.campus_pulse.dto.NotificationResponse;
import com.campusepulse.campus_pulse.entity.User;
import com.campusepulse.campus_pulse.entity.UserRole;
import com.campusepulse.campus_pulse.repository.NotificationRepository;
import com.campusepulse.campus_pulse.repository.UserRepository;
import org.springframework.stereotype.Service;
import com.campusepulse.campus_pulse.repository.NotificationPreferenceRepository;

import java.util.List;
import com.campusepulse.campus_pulse.entity.Notification;
import java.time.LocalDateTime;
import com.campusepulse.campus_pulse.entity.NotificationPreference;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final NotificationPreferenceRepository preferenceRepository;
    private final PushNotificationService pushNotificationService;
    private final EmailService emailService;

    public  NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository,
            NotificationPreferenceRepository preferenceRepository,
            PushNotificationService pushNotificationService,EmailService emailService) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.preferenceRepository = preferenceRepository;
        this.pushNotificationService = pushNotificationService;
    }

    public List<NotificationResponse> getMyNotifications(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return notificationRepository
                .findByUser_IdOrderBySentAtDesc(user.getId())
                .stream()
                .map(notification -> new NotificationResponse(
                        notification.getId(),
                        notification.getMessage(),
                        notification.getSentAt(),
                        notification.isPriority()
                ))
                .toList();
    }
    public void sendNotification(User user, String message, boolean priority) {

        Notification notification = new Notification();

        notification.setUser(user);
        notification.setMessage(message);
        notification.setSentAt(LocalDateTime.now());
        notification.setPriority(priority);

        notificationRepository.save(notification);

        pushNotificationService.sendToUser(user, "Campus Pulse", message);

// Send email only if the student enabled email notifications
        List<NotificationPreference> emailPreferences =
                preferenceRepository.findByUser_IdAndChannelAndEnabledTrue(
                        user.getId(),
                        "EMAIL"
                );

        if (!emailPreferences.isEmpty()
                && user.getEmail() != null
                && !user.getEmail().isBlank()) {

            emailService.sendEmail(
                    user.getEmail(),
                    "Campus Pulse Notification",
                    message
            );
        }
    }

    public void sendTargetedNotification(
            List<String> interestTags,
            String message,
            boolean priority) {

        Set<UUID> notifiedUsers = new HashSet<>();

        List<NotificationPreference> preferences =
                preferenceRepository.findByEnabledTrue();

        for (NotificationPreference preference : preferences) {

            boolean matches = interestTags.stream()
                    .anyMatch(tag -> tag.equalsIgnoreCase(
                            preference.getInterestTag()
                    ));

            UUID userId = preference.getUser().getId();

            if (matches && notifiedUsers.add(userId)) {
                sendNotification(preference.getUser(), message, priority);
            }

        }
    }
    public void sendNotificationToAllStudents(
            String message,
            boolean priority) {

        List<User> students = userRepository.findAll()
                .stream()
                .filter(user -> user.getRole() == UserRole.STUDENT)
                .toList();

        for (User student : students) {
            sendNotification(student, message, priority);
        }
    }
}