
package com.campusepulse.campus_pulse.repository;

import com.campusepulse.campus_pulse.entity.GoogleOAuthState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface GoogleOAuthStateRepository
        extends JpaRepository<GoogleOAuthState, UUID> {

    Optional<GoogleOAuthState> findByState(String state);
}

