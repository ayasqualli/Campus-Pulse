
package com.campusepulse.campus_pulse.security;
import org.springframework.http.HttpMethod;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import com.campusepulse.campus_pulse.security.JwtAuthenticationFilter;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


@Configuration
public class SecurityConfig {
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                // We use JWT, not browser sessions
                .csrf(csrf -> csrf.disable())

                // Do not store login sessions on the server
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .exceptionHandling(errors -> errors.authenticationEntryPoint(
                        (request, response, exception) -> response.sendError(401, "Authentication required")))
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                )

                // Define which endpoints are accessible
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/", "/index.html", "/assets/**",
                                "/api/users/register",
                                "/api/users/login",
                                "/api/users/test", "/error",
                                "/uploads/**"
                        ).permitAll().requestMatchers("/api/events/*/approve", "/api/events/*/reject")
                        .hasRole("STUDENT_ACTIVITIES_ADMIN")
                        .requestMatchers("/api/events/*/request-edits").hasRole("STUDENT_ACTIVITIES_ADMIN")
                        .requestMatchers("/api/registrations/check-in")
                        .hasAnyRole("STUDENT_ACTIVITIES_ADMIN", "CLUB_LEADER")
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/registrations/*/attendance-statistics"
                        ).hasAnyRole("CLUB_LEADER", "STUDENT_ACTIVITIES_ADMIN")
                        .requestMatchers("/api/registrations/**")
                        .hasRole("STUDENT")
                        .requestMatchers(HttpMethod.GET, "/api/events").hasAnyRole("CLUB_LEADER", "STUDENT_ACTIVITIES_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/events")
                        .hasRole("CLUB_LEADER")
                        .requestMatchers(HttpMethod.POST, "/api/announcements")
                        .hasRole("STUDENT_ACTIVITIES_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/career-opportunities")
                        .hasRole("CAREER_STAFF")
                        .requestMatchers("/api/bookmarks/**").hasRole("STUDENT")
                        .requestMatchers("/api/notification-preferences/**")
                        .hasRole("STUDENT")
                        .requestMatchers("/api/notifications/**").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.POST, "/api/events/*/poster")
                        .hasAnyRole("CLUB_LEADER", "STUDENT_ACTIVITIES_ADMIN")
                        .requestMatchers("/api/calendar/google/callback").permitAll()
                        .anyRequest().authenticated()
                );

        return http.build();
    }
}
