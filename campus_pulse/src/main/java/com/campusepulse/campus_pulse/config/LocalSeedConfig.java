package com.campusepulse.campus_pulse.config;

import com.campusepulse.campus_pulse.entity.*;
import com.campusepulse.campus_pulse.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDateTime;

@Configuration
@Profile("local")
@ConditionalOnProperty(name="campus.seed.enabled", havingValue="true")
public class LocalSeedConfig {
    @Bean
    CommandLineRunner seedLocalData(UserRepository users, EventRepository events,
            AnnouncementRepository announcements, CareerOpportunityRepository careers,
            PasswordEncoder encoder) {
        return args -> {
            User student = account(users, encoder, "student@campuspulse.test", "Alex Student", UserRole.STUDENT);
            User club = account(users, encoder, "club@campuspulse.test", "Campus Club", UserRole.CLUB_LEADER);
            account(users, encoder, "admin@campuspulse.test", "Campus Admin", UserRole.STUDENT_ACTIVITIES_ADMIN);
            account(users, encoder, "career@campuspulse.test", "Career Office", UserRole.CAREER_STAFF);
            if (events.count() == 0) {
                event(events, club, "Creative coding workshop", "A practical introduction to building interactive projects. Bring your laptop and curiosity.", "Innovation Lab", 2, EventType.WORKSHOP, EventStatus.APPROVED);
                event(events, club, "Campus career connections", "Meet employers, explore career paths and practice networking.", "Main Auditorium", 4, EventType.CAREER, EventStatus.APPROVED);
                event(events, club, "Volleyball social", "A friendly campus tournament. All skill levels welcome.", "Sports Center", 6, EventType.SPORTS, EventStatus.APPROVED);
                event(events, club, "Research exchange", "Discover student research and share ideas with other disciplines.", "Library", 8, EventType.ACADEMIC, EventStatus.APPROVED);
                event(events, club, "Campus culture night", "An evening of student performances and community activities.", "Student Center", 10, EventType.SOCIAL, EventStatus.APPROVED);
                event(events, club, "Design thinking meetup", "A collaborative introduction to design thinking.", "Innovation Lab", 12, EventType.WORKSHOP, EventStatus.PENDING);
            }
            if (announcements.count() == 0) {
                Announcement a = new Announcement(); a.setTitle("Welcome to Campus Pulse");
                a.setBody("Discover events, explore opportunities and stay connected with your campus. This is sample content for local development.");
                a.setPriority(true); a.setPublishedAt(LocalDateTime.now()); announcements.save(a);
            }
            if (careers.count() == 0) {
                CareerOpportunity c = new CareerOpportunity(); c.setTitle("Sample software engineering internship");
                c.setDescription("Illustrative listing for testing the career hub, not a real vacancy.");
                c.setIndustrySector("Technology"); c.setJobType("Internship"); c.setApplicableMajors("Computer Science, Engineering");
                c.setPublishedAt(LocalDateTime.now()); careers.save(c);
            }
        };
    }
    private User account(UserRepository users, PasswordEncoder encoder, String email, String name, UserRole role) {
        return users.findByEmail(email).orElseGet(() -> {
            User user = new User(); user.setEmail(email); user.setFullName(name); user.setRole(role);
            user.setPassword(encoder.encode("CampusPulse2026!")); return users.save(user);
        });
    }
    private void event(EventRepository events, User host, String title, String description, String location, int days, EventType type, EventStatus status) {
        Event e = new Event(); e.setTitle(title); e.setDescription(description); e.setLocation(location); e.setHost(host);
        e.setStartDateTime(LocalDateTime.now().plusDays(days).withHour(14).withMinute(0).withSecond(0).withNano(0));
        e.setEndDateTime(e.getStartDateTime().plusHours(2)); e.setCapacity(60); e.setEventType(type); e.setStatus(status); events.save(e);
    }
}
