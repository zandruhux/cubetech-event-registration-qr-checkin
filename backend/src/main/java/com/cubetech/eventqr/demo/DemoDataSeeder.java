package com.cubetech.eventqr.demo;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.Optional;

import com.cubetech.eventqr.registration.TicketCodes;
import com.cubetech.eventqr.shared.time.TimeConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Fills an empty database with demo events on startup, so the app can be tried right away:
 * <ul>
 *   <li>Cebu Dev Meetup 2026 (capacity 30) and a second upcoming event</li>
 *   <li>a fully booked event, to see "Full" without registering 30 times</li>
 *   <li>an event that is always dated today, because check-in only works on the event day</li>
 * </ul>
 * Safe to run on every start: events that already exist are left alone.
 * Turn it off with DEMO_DATA_ENABLED=false.
 */
@Component
public class DemoDataSeeder implements ApplicationRunner {

    public static final String CEBU_DEV_MEETUP = "Cebu Dev Meetup 2026";
    public static final String FULL_EVENT = "Intro to Spring Boot Workshop";
    public static final String TODAY_EVENT = "Check-in Practice Day";

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final JdbcClient jdbc;
    private final Clock clock;
    private final boolean enabled;

    public DemoDataSeeder(JdbcClient jdbc, Clock clock, @Value("${app.demo-data.enabled}") boolean enabled) {
        this.jdbc = jdbc;
        this.clock = clock;
        this.enabled = enabled;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (enabled) {
            seed();
        }
    }

    /** Moves the practice event to the new day at midnight Cebu time, in case the server stays up. */
    @Scheduled(cron = "0 0 0 * * *", zone = "Asia/Manila")
    public void keepPracticeEventOnToday() {
        if (enabled) {
            moveToToday(TODAY_EVENT);
        }
    }

    @Transactional
    public void seed() {
        LocalDate today = LocalDate.now(clock);

        createIfMissing(CEBU_DEV_MEETUP,
                "An afternoon of lightning talks and networking for Cebu's developer community. "
                        + "Bring a laptop for the hands-on session after the talks.",
                "Ayala Center Cebu, Function Room 2",
                today.plusDays(14), LocalTime.of(13, 0), LocalTime.of(17, 0), 30);

        createIfMissing("Cebu UI/UX Design Night",
                "Designers and developers share how they test ideas with real users, "
                        + "followed by portfolio reviews in small groups.",
                "Cebu IT Park, Event Hall A",
                today.plusDays(21), LocalTime.of(18, 0), LocalTime.of(21, 0), 40);

        long fullEventId = createIfMissing(FULL_EVENT,
                "A hands-on morning building a small REST API with Spring Boot. "
                        + "(Demo: this event is already fully booked.)",
                "Ayala Center Cebu, Function Room 1",
                today.plusDays(7), LocalTime.of(9, 0), LocalTime.of(12, 0), 30);
        fillWithDemoAttendees(fullEventId, 30);

        createIfMissing(TODAY_EVENT,
                "A demo event that is always scheduled for today, so door check-in can be tried at any time.",
                "Ayala Center Cebu, Function Room 2",
                today, LocalTime.of(8, 0), LocalTime.of(23, 59), 30);
        moveToToday(TODAY_EVENT);
    }

    private long createIfMissing(String title, String description, String venue,
                                 LocalDate date, LocalTime start, LocalTime end, int capacity) {
        Optional<Long> existing = jdbc.sql("SELECT id FROM events WHERE title = :title")
                .param("title", title)
                .query(Long.class)
                .optional();
        if (existing.isPresent()) {
            return existing.get();
        }

        log.info("Seeding demo event: {}", title);
        return jdbc.sql("""
                        INSERT INTO events (title, description, venue, starts_at, ends_at, capacity, status)
                        VALUES (:title, :description, :venue, :startsAt, :endsAt, :capacity, 'PUBLISHED')
                        RETURNING id
                        """)
                .param("title", title)
                .param("description", description)
                .param("venue", venue)
                .param("startsAt", cebuTime(date, start))
                .param("endsAt", cebuTime(date, end))
                .param("capacity", capacity)
                .query(Long.class)
                .single();
    }

    private void fillWithDemoAttendees(long eventId, int count) {
        int existing = jdbc.sql("SELECT COUNT(*) FROM registrations WHERE event_id = :eventId")
                .param("eventId", eventId)
                .query(Integer.class)
                .single();
        if (existing > 0) {
            return;
        }

        for (int i = 1; i <= count; i++) {
            jdbc.sql("""
                            INSERT INTO registrations (event_id, full_name, email, mobile, ticket_code, status)
                            VALUES (:eventId, :fullName, :email, :mobile, :ticketCode, 'CONFIRMED')
                            """)
                    .param("eventId", eventId)
                    .param("fullName", "Demo Attendee %02d".formatted(i))
                    .param("email", "attendee%02d@example.com".formatted(i))
                    .param("mobile", "091700000%02d".formatted(i))
                    .param("ticketCode", TicketCodes.generate())
                    .update();
        }
    }

    private void moveToToday(String title) {
        LocalDate today = LocalDate.now(clock);
        jdbc.sql("UPDATE events SET starts_at = :startsAt, ends_at = :endsAt WHERE title = :title")
                .param("startsAt", cebuTime(today, LocalTime.of(8, 0)))
                .param("endsAt", cebuTime(today, LocalTime.of(23, 59)))
                .param("title", title)
                .update();
    }

    private static OffsetDateTime cebuTime(LocalDate date, LocalTime time) {
        return date.atTime(time).atZone(TimeConfig.CEBU).toOffsetDateTime();
    }
}
