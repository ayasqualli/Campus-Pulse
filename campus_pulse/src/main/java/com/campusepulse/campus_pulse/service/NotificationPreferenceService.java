
package com.campusepulse.campus_pulse.service;
import com.campusepulse.campus_pulse.exception.DuplicateNotificationPreferenceException;

import com.campusepulse.campus_pulse.dto.NotificationPreferenceRequest;
import com.campusepulse.campus_pulse.entity.NotificationPreference;
import com.campusepulse.campus_pulse.repository.NotificationPreferenceRepository;
import com.campusepulse.campus_pulse.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import com.campusepulse.campus_pulse.dto.NotificationPreferenceResponse;

@Service
public class NotificationPreferenceService {

    private final NotificationPreferenceRepository preferenceRepository;
    private final UserRepository userRepository;

    public NotificationPreferenceService(
            NotificationPreferenceRepository preferenceRepository,
            UserRepository userRepository) {

        this.preferenceRepository = preferenceRepository;
        this.userRepository = userRepository;
    }

    public NotificationPreferenceResponse createPreference(
            String email,
            NotificationPreferenceRequest request) {

        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean alreadyExists =
                preferenceRepository.existsByUser_IdAndChannelAndInterestTag(
                        user.getId(),
                        request.getChannel(),
                        request.getInterestTag()
                );

        if (alreadyExists) {
            throw new DuplicateNotificationPreferenceException(
                    "This notification preference already exists"
            );
        }

        NotificationPreference preference = new NotificationPreference();

        preference.setUser(user);
        preference.setChannel(request.getChannel());
        preference.setInterestTag(request.getInterestTag());
        preference.setEnabled(request.isEnabled());

        var saved = preferenceRepository.save(preference);

        return new NotificationPreferenceResponse(
                saved.getId(),
                saved.getChannel(),
                saved.getInterestTag(),
                saved.isEnabled()
        );
    }

    public List<NotificationPreferenceResponse> getMyPreferences(String email) {

        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return preferenceRepository.findByUser_Id(user.getId())
                .stream()
                .map(preference -> new NotificationPreferenceResponse(
                        preference.getId(),
                        preference.getChannel(),
                        preference.getInterestTag(),
                        preference.isEnabled()
                ))
                .toList();
    }
    public NotificationPreferenceResponse updatePreference(
            String email,
            UUID preferenceId,
            NotificationPreferenceRequest request) {

        NotificationPreference preference = preferenceRepository.findById(preferenceId)
                .orElseThrow(() -> new RuntimeException("Preference not found"));

        if (!preference.getUser().getEmail().equals(email)) {
            throw new RuntimeException("You cannot update another user's preference");
        }

        boolean duplicate = preferenceRepository
                .existsByUser_IdAndChannelAndInterestTagAndIdNot(
                        preference.getUser().getId(),
                        request.getChannel(),
                        request.getInterestTag(),
                        preferenceId
                );

        if (duplicate) {
            throw new DuplicateNotificationPreferenceException(
                    "This notification preference already exists"
            );
        }

        preference.setChannel(request.getChannel());
        preference.setInterestTag(request.getInterestTag());
        preference.setEnabled(request.isEnabled());

        NotificationPreference updated = preferenceRepository.save(preference);

        return new NotificationPreferenceResponse(
                updated.getId(),
                updated.getChannel(),
                updated.getInterestTag(),
                updated.isEnabled()
        );
    }
    public void deletePreference(String email, UUID preferenceId) {

        NotificationPreference preference = preferenceRepository.findById(preferenceId)
                .orElseThrow(() -> new RuntimeException("Preference not found"));

        if (!preference.getUser().getEmail().equals(email)) {
            throw new RuntimeException("You cannot delete another user's preference");
        }

        preferenceRepository.delete(preference);
    }
}
