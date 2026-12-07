package com.campusepulse.campus_pulse.service;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import org.springframework.stereotype.Service;
import com.campusepulse.campus_pulse.entity.DeviceToken;
import com.campusepulse.campus_pulse.entity.User;
import java.util.List;

@Service
public class PushNotificationService {
    @org.springframework.beans.factory.annotation.Value("${campus.firebase.enabled:false}")
    private boolean enabled;
    private final DeviceTokenService deviceTokenService;

    public PushNotificationService(DeviceTokenService deviceTokenService) {
        this.deviceTokenService = deviceTokenService;
    }
    public void sendPushNotification(String token, String title, String body) {

        if (!enabled) return;
        Message message = Message.builder()
                .setToken(token)
                .setNotification(
                        Notification.builder()
                                .setTitle(title)
                                .setBody(body)
                                .build()
                )
                .build();

        try {
            FirebaseMessaging.getInstance().send(message);
        } catch (Exception e) {
            System.err.println("Failed to send push notification: " + e.getMessage());
        }
    }
    public void sendToUser(User user, String title, String body) {

        List<DeviceToken> tokens = deviceTokenService.getUserTokens(user);

        for (DeviceToken deviceToken : tokens) {
            sendPushNotification(deviceToken.getToken(), title, body);
        }
    }

}