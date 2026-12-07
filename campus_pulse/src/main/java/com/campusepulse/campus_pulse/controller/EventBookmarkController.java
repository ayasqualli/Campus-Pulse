
package com.campusepulse.campus_pulse.controller;

import com.campusepulse.campus_pulse.dto.EventBookmarkResponse;
import com.campusepulse.campus_pulse.entity.User;
import com.campusepulse.campus_pulse.service.EventBookmarkService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/bookmarks")
public class EventBookmarkController {

    private final EventBookmarkService bookmarkService;

    public EventBookmarkController(EventBookmarkService bookmarkService) {
        this.bookmarkService = bookmarkService;
    }

    @PostMapping("/{eventId}")
    public ResponseEntity<EventBookmarkResponse> bookmarkEvent(
            @PathVariable UUID eventId,
            @AuthenticationPrincipal User user) {

        EventBookmarkResponse bookmark = bookmarkService.bookmarkEvent(
                user.getId(), eventId
        );

        return ResponseEntity.ok(bookmark);
    }

    @GetMapping
    public ResponseEntity<List<EventBookmarkResponse>> getMyBookmarks(
            @AuthenticationPrincipal User user) {

        return ResponseEntity.ok(
                bookmarkService.getMyBookmarks(user.getId())
        );
    }

    @DeleteMapping("/{eventId}")
    public ResponseEntity<Void> removeBookmark(
            @PathVariable UUID eventId,
            @AuthenticationPrincipal User user) {

        bookmarkService.removeBookmark(user.getId(), eventId);

        return ResponseEntity.noContent().build();
    }
}
