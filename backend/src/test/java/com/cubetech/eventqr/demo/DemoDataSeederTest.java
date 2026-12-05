package com.cubetech.eventqr.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import com.cubetech.eventqr.shared.time.TimeConfig;
import com.cubetech.eventqr.support.IntegrationTest;
import com.cubetech.eventqr.support.TestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

@IntegrationTest
class DemoDataSeederTest {

    @Autowired
    DemoDataSeeder seeder;

    @Autowired
    JdbcClient jdbc;

    @BeforeEach
    void setUp() {
        new TestData(jdbc).clear();
    }

    @Test
    void seedsTheRequiredDemoEventsOnlyOnce() {
        seeder.seed();
        seeder.seed();

        assertThat(count("SELECT COUNT(*) FROM events")).isEqualTo(4);
        assertThat(count("SELECT COUNT(*) FROM events WHERE title = 'Cebu Dev Meetup 2026' "
                + "AND capacity = 30 AND venue = 'Ayala Center Cebu, Function Room 2' AND status = 'PUBLISHED'"))
                .isEqualTo(1);
    }

    @Test
    void fullEventHasAsManyConfirmedRegistrationsAsSeats() {
        seeder.seed();
        seeder.seed();

        int confirmed = count("""
                SELECT COUNT(*) FROM registrations r JOIN events e ON e.id = r.event_id
                WHERE e.title = 'Intro to Spring Boot Workshop' AND r.status = 'CONFIRMED'""");
        int capacity = count("SELECT capacity FROM events WHERE title = 'Intro to Spring Boot Workshop'");

        assertThat(confirmed).isEqualTo(capacity).isEqualTo(30);
        assertThat(count("SELECT COUNT(DISTINCT ticket_code) FROM registrations")).isEqualTo(30);
    }

    @Test
    void practiceEventIsAlwaysToday() {
        jdbc.sql("""
                INSERT INTO events (title, description, venue, starts_at, ends_at, capacity, status)
                VALUES ('Check-in Practice Day', 'x', 'x', now() - interval '30 days',
                        now() - interval '30 days' + interval '1 hour', 30, 'PUBLISHED')""").update();

        seeder.seed();

        OffsetDateTime startsAt = jdbc.sql("SELECT starts_at FROM events WHERE title = 'Check-in Practice Day'")
                .query(OffsetDateTime.class)
                .single();
        assertThat(startsAt.atZoneSameInstant(TimeConfig.CEBU).toLocalDate())
                .isEqualTo(LocalDate.now(TimeConfig.CEBU));
    }

    private int count(String sql) {
        return jdbc.sql(sql).query(Integer.class).single();
    }
}
