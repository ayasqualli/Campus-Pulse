
package com.campusepulse.campus_pulse.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class FeedItem {

    private UUID id;
    private String title;
    private String description;
    private String contentType;
    private LocalDateTime publishedAt;
    private String category;
    private boolean priority;
    private UUID hostId;
    private String hostName;

    public FeedItem(UUID id, String title, String description,
                    String contentType, LocalDateTime publishedAt,
                    String category, boolean priority,
                    UUID hostId, String hostName) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.contentType = contentType;
        this.publishedAt = publishedAt;
        this.category = category;
        this.priority = priority;
        this.hostId = hostId;
        this.hostName = hostName;
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getContentType() {
        return contentType;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public String getCategory() {
        return category;
    }

    public boolean isPriority() {
        return priority;
    }
    public UUID getHostId() {
        return hostId;
    }

    public void setHostId(UUID hostId) {
        this.hostId = hostId;
    }

    public String getHostName() {
        return hostName;
    }

    public void setHostName(String hostName) {
        this.hostName = hostName;
    }
}
