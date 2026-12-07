
package com.campusepulse.campus_pulse.service;

import com.campusepulse.campus_pulse.entity.GoogleCalendarConnection;
import com.campusepulse.campus_pulse.entity.GoogleOAuthState;
import com.campusepulse.campus_pulse.entity.User;
import com.campusepulse.campus_pulse.repository.GoogleCalendarConnectionRepository;
import com.campusepulse.campus_pulse.repository.GoogleOAuthStateRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import java.time.ZoneId;
import java.util.HashMap;
import java.time.format.DateTimeFormatter;
import com.campusepulse.campus_pulse.entity.Event;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
public class GoogleCalendarOAuthService {

    private final GoogleCalendarConnectionRepository connectionRepository;
    private final GoogleOAuthStateRepository stateRepository;
    private final RestClient restClient;

    @Value("${GOOGLE_CLIENT_ID:}")
    private String clientId;

    @Value("${GOOGLE_CLIENT_SECRET:}")
    private String clientSecret;

    @Value("${campus.google.redirect-uri}")
    private String redirectUri;

    public GoogleCalendarOAuthService(
            GoogleCalendarConnectionRepository connectionRepository,
            GoogleOAuthStateRepository stateRepository) {

        this.connectionRepository = connectionRepository;
        this.stateRepository = stateRepository;
        this.restClient = RestClient.create();
    }

    private boolean enabled() { return !clientId.isBlank() && !clientSecret.isBlank(); }

    private void requireEnabled() {
        if (!enabled()) throw new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE,
                "Google Calendar is not configured. Use the calendar file export instead.");
    }

    public String generateAuthorizationUrl(User user) {
        requireEnabled();

        String state = UUID.randomUUID().toString();

        GoogleOAuthState oauthState = new GoogleOAuthState();
        oauthState.setState(state);
        oauthState.setUser(user);
        oauthState.setExpiresAt(LocalDateTime.now().plusMinutes(10));

        stateRepository.save(oauthState);

        return UriComponentsBuilder
                .fromUriString("https://accounts.google.com/o/oauth2/v2/auth")
                .queryParam("client_id", clientId)
                .queryParam("redirect_uri", redirectUri)
                .queryParam("response_type", "code")
                .queryParam("scope",
                        "openid profile email https://www.googleapis.com/auth/calendar.events")
                .queryParam("access_type", "offline")
                .queryParam("prompt", "consent")
                .queryParam("state", state)
                .build()
                .encode()
                .toUriString();
    }

    public void completeAuthorization(String code, String state) {
        requireEnabled();

        GoogleOAuthState oauthState = stateRepository.findByState(state)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid OAuth state"));

        if (oauthState.getExpiresAt().isBefore(LocalDateTime.now())) {
            stateRepository.delete(oauthState);
            throw new IllegalArgumentException("OAuth state has expired");
        }

        User user = oauthState.getUser();

        LinkedMultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("code", code);
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);
        form.add("redirect_uri", redirectUri);
        form.add("grant_type", "authorization_code");

        Map<String, Object> tokenResponse = restClient.post()
                .uri("https://oauth2.googleapis.com/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(Map.class);

        if (tokenResponse == null || tokenResponse.get("access_token") == null) {
            throw new IllegalStateException("Google did not return an access token");
        }

        String accessToken = (String) tokenResponse.get("access_token");
        String refreshToken = (String) tokenResponse.get("refresh_token");

        Map<String, Object> userInfo = restClient.get()
                .uri("https://openidconnect.googleapis.com/v1/userinfo")
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .body(Map.class);

        if (userInfo == null || userInfo.get("email") == null) {
            throw new IllegalStateException("Could not retrieve Google account email");
        }

        GoogleCalendarConnection connection =
                connectionRepository.findByUser(user)
                        .orElseGet(GoogleCalendarConnection::new);

        connection.setUser(user);
        connection.setGoogleEmail((String) userInfo.get("email"));
        connection.setAccessToken(accessToken);

        if (refreshToken != null) {
            connection.setRefreshToken(refreshToken);
        }

        connectionRepository.save(connection);
        stateRepository.delete(oauthState);
    }

    public void refreshAccessToken(User user) {
        requireEnabled();


        GoogleCalendarConnection connection =
                connectionRepository.findByUser(user)
                        .orElseThrow(() ->
                                new IllegalStateException("Google Calendar is not connected"));

        if (connection.getRefreshToken() == null) {
            throw new IllegalStateException("No refresh token available");
        }

        LinkedMultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);
        form.add("refresh_token", connection.getRefreshToken());
        form.add("grant_type", "refresh_token");

        Map<String, Object> tokenResponse = restClient.post()
                .uri("https://oauth2.googleapis.com/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(Map.class);

        if (tokenResponse == null || tokenResponse.get("access_token") == null) {
            throw new IllegalStateException("Could not refresh Google access token");
        }

        connection.setAccessToken((String) tokenResponse.get("access_token"));

        connectionRepository.save(connection);
    }
    public void createCalendarEvent(User user, Event event) {

        GoogleCalendarConnection connection =
                connectionRepository.findByUser(user)
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "Google Calendar is not connected"));

        // Refresh the access token before creating the event
        refreshAccessToken(user);

        GoogleCalendarConnection refreshedConnection =
                connectionRepository.findByUser(user)
                        .orElseThrow();

        ZoneId zone = ZoneId.of("Africa/Casablanca");

        Map<String, Object> start = new HashMap<>();
        start.put("dateTime",
                event.getStartDateTime()
                        .atZone(zone).format(
                                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX")
                        ));
        start.put("timeZone", "Africa/Casablanca");

        Map<String, Object> end = new HashMap<>();
        end.put("dateTime",
                event.getEndDateTime()
                        .atZone(zone).format(
                                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX")
                        ));
        end.put("timeZone", "Africa/Casablanca");

        Map<String, Object> googleEvent = new HashMap<>();
        googleEvent.put("summary", event.getTitle());
        googleEvent.put("description",
                event.getDescription() == null ? "" : event.getDescription());
        googleEvent.put("location",
                event.getLocation() == null ? "" : event.getLocation());
        googleEvent.put("start", start);
        googleEvent.put("end", end);
        System.out.println("Google Calendar event payload: " + googleEvent);

        restClient.post()
                .uri("https://www.googleapis.com/calendar/v3/calendars/primary/events")
                .headers(headers ->
                        headers.setBearerAuth(refreshedConnection.getAccessToken()))
                .contentType(MediaType.APPLICATION_JSON)
                .body(googleEvent)
                .retrieve()
                .toBodilessEntity();
    }
    public boolean isConnected(User user) {
        return enabled() && connectionRepository.findByUser(user).isPresent();
    }

}
