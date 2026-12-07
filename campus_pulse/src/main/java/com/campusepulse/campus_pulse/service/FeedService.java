
package com.campusepulse.campus_pulse.service;

import com.campusepulse.campus_pulse.dto.FeedItem;
import com.campusepulse.campus_pulse.entity.*;
import com.campusepulse.campus_pulse.repository.*;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.time.LocalDate;
import java.util.UUID;


@Service
public class FeedService {

    private final EventRepository eventRepository;
    private final AnnouncementRepository announcementRepository;
    private final CareerOpportunityRepository careerOpportunityRepository;

    public FeedService(
            EventRepository eventRepository,
            AnnouncementRepository announcementRepository,
            CareerOpportunityRepository careerOpportunityRepository) {

        this.eventRepository = eventRepository;
        this.announcementRepository = announcementRepository;
        this.careerOpportunityRepository = careerOpportunityRepository;
    }

    public List<FeedItem> getDiscoveryFeed() {

        List<FeedItem> feed = new ArrayList<>();

        // 1. Add approved events
        List<Event> events = eventRepository.findByStatus(EventStatus.APPROVED);

        for (Event event : events) {
            feed.add(new FeedItem(
                    event.getId(),
                    event.getTitle(),
                    event.getDescription(),
                    "EVENT",
                    event.getStartDateTime(),
                    event.getEventType().name(),
                    false,
                    event.getHost() != null ? event.getHost().getId() : null,
                    event.getHost() != null ? event.getHost().getFullName() : null
            ));
        }

        // 2. Add announcements
        List<Announcement> announcements =
                announcementRepository.findAllByOrderByPublishedAtDesc();

        for (Announcement announcement : announcements) {
            feed.add(new FeedItem(
                    announcement.getId(),
                    announcement.getTitle(),
                    announcement.getBody(),
                    "ANNOUNCEMENT",
                    announcement.getPublishedAt(),
                    "ANNOUNCEMENT",
                    announcement.isPriority(),
                    null,
                    null
            ));
        }

        // 3. Add career opportunities
        List<CareerOpportunity> opportunities =
                careerOpportunityRepository.findAllByOrderByPublishedAtDesc();

        for (CareerOpportunity opportunity : opportunities) {
            feed.add(new FeedItem(
                    opportunity.getId(),
                    opportunity.getTitle(),
                    opportunity.getDescription(),
                    "CAREER",
                    opportunity.getPublishedAt(),
                    opportunity.getIndustrySector(),
                    false,
                    null,
                    null
            ));
        }

        // 4. Sort all content by date, newest first
        feed.sort(
                Comparator.comparing(
                        FeedItem::getPublishedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())
                )
        );

        return feed;
    }

    public List<FeedItem> getDiscoveryFeedByCategory(String category) {

        return getDiscoveryFeed().stream()
                .filter(item -> item.getCategory() != null &&
                        item.getCategory().equalsIgnoreCase(category))
                .toList();
    }

    public List<FeedItem> getDiscoveryFeedByDateRange(
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Start date and end date are required");
        }

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date");
        }

        return getDiscoveryFeed().stream()
                .filter(item -> item.getPublishedAt() != null)
                .filter(item -> {
                    LocalDate itemDate = item.getPublishedAt().toLocalDate();

                    return !itemDate.isBefore(startDate)
                            && !itemDate.isAfter(endDate);
                })
                .toList();
    }
    public List<FeedItem> getDiscoveryFeedByHost(UUID hostId) {

        if (hostId == null) {
            throw new IllegalArgumentException("Host ID is required");
        }

        return getDiscoveryFeed().stream()
                .filter(item -> item.getHostId() != null)
                .filter(item -> item.getHostId().equals(hostId))
                .toList();
    }


}
