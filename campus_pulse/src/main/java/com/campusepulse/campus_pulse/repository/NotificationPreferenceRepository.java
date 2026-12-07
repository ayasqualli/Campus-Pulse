
package com.campusepulse.campus_pulse.repository;

import com.campusepulse.campus_pulse.entity.NotificationPreference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NotificationPreferenceRepository
        extends JpaRepository<NotificationPreference, UUID> {

    List<NotificationPreference> findByUser_Id(UUID userId);
    boolean existsByUser_IdAndChannelAndInterestTag(
            UUID userId,
            String channel,
            String interestTag
    );
    boolean existsByUser_IdAndChannelAndInterestTagAndIdNot(
            UUID userId,
            String channel,
            String interestTag,
            UUID id
    );
    List<NotificationPreference> findByEnabledTrue();
    List<NotificationPreference> findByUser_IdAndChannelAndEnabledTrue(
            UUID userId,
            String channel
    );
}
