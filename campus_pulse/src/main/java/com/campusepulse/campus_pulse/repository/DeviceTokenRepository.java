package com.campusepulse.campus_pulse.repository;

import com.campusepulse.campus_pulse.entity.DeviceToken;
import com.campusepulse.campus_pulse.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DeviceTokenRepository extends JpaRepository<DeviceToken, UUID> {

    List<DeviceToken> findByUser(User user);

    void deleteByToken(String token);
}