
package com.campusepulse.campus_pulse.controller;

import com.campusepulse.campus_pulse.dto.FeedItem;
import com.campusepulse.campus_pulse.service.FeedService;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/feed")
public class FeedController {

    private final FeedService feedService;

    public FeedController(FeedService feedService) {
        this.feedService = feedService;
    }

    @GetMapping
    public List<FeedItem> getDiscoveryFeed() {
        return feedService.getDiscoveryFeed();
    }

    @GetMapping("/category")
    public List<FeedItem> getFeedByCategory(
            @RequestParam String category) {

        return feedService.getDiscoveryFeedByCategory(category);
    }

    @GetMapping("/date")
    public List<FeedItem> getFeedByDateRange(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {

        return feedService.getDiscoveryFeedByDateRange(
                startDate,
                endDate
        );
    }
    @GetMapping("/host/{hostId}")
    public List<FeedItem> getFeedByHost(
            @PathVariable UUID hostId) {

        return feedService.getDiscoveryFeedByHost(hostId);
    }


}
