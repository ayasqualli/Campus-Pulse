
package com.campusepulse.campus_pulse.repository;

import com.campusepulse.campus_pulse.entity.GoogleCalendarConnection;
import com.campusepulse.campus_pulse.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface GoogleCalendarConnectionRepository
        extends JpaRepository<GoogleCalendarConnection, UUID> {

    Optional<GoogleCalendarConnection> findByUser(User user);
}
