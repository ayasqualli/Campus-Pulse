
package com.campusepulse.campus_pulse.dto;

import java.util.UUID;

public class NotificationPreferenceResponse {

    private UUID id;
    private String channel;
    private String interestTag;
    private boolean enabled;

    public NotificationPreferenceResponse(
            UUID id,
            String channel,
            String interestTag,
            boolean enabled) {

        this.id = id;
        this.channel = channel;
        this.interestTag = interestTag;
        this.enabled = enabled;
    }

    public UUID getId() {
        return id;
    }

    public String getChannel() {
        return channel;
    }

    public String getInterestTag() {
        return interestTag;
    }

    public boolean isEnabled() {
        return enabled;
    }
}
