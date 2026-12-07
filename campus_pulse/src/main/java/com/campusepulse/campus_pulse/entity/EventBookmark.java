
package com.campusepulse.campus_pulse.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(
        name = "event_bookmarks",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"user_id", "event_id"}
                )
        }
)
public class EventBookmark {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    public EventBookmark() {
    }

    public UUID getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }
}
