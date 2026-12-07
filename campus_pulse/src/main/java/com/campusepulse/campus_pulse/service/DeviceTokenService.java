package com.campusepulse.campus_pulse.service;

import com.campusepulse.campus_pulse.entity.DeviceToken;
import com.campusepulse.campus_pulse.entity.User;
import com.campusepulse.campus_pulse.repository.DeviceTokenRepository;
import org.springframework.stereotype.Service;

@Service
public class DeviceTokenService {

    private final DeviceTokenRepository deviceTokenRepository;

    public DeviceTokenService(DeviceTokenRepository deviceTokenRepository) {
        this.deviceTokenRepository = deviceTokenRepository;
    }
    public void saveToken(String token, User user) {
        deviceTokenRepository.deleteByToken(token);

        DeviceToken deviceToken = new DeviceToken();

        deviceToken.setToken(token);
        deviceToken.setUser(user);

        deviceTokenRepository.save(deviceToken);
    }
    public java.util.List<DeviceToken> getUserTokens(User user) {
        return deviceTokenRepository.findByUser(user);
    }
}