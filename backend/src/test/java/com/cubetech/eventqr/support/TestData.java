package com.cubetech.eventqr.support;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.cubetech.eventqr.registration.TicketCodes;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** Small helpers to put rows in the test database. */
public class TestData {

    private final JdbcClient jdbc;

    public TestData(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void clear() {
        jdbc.sql("TRUNCATE registrations, events, staff_users RESTART IDENTITY CASCADE").update();
    }

    /** A staff account whose password is stored hashed, like the real thing. */
    public void staff(String username, String password) {
        jdbc.sql("""
                        INSERT INTO staff_users (username, password_hash, full_name, role)
                        VALUES (:username, :hash, 'Test Staff', 'STAFF')
                        """)
                .param("username", username)
                .param("hash", new BCryptPasswordEncoder().encode(password))
                .update();
    }

    /** A 3-hour event. */
    public long event(String title, OffsetDateTime startsAt, int capacity, String status) {
        return jdbc.sql("""
                        INSERT INTO events (title, description, venue, starts_at, ends_at, capacity, status)
                        VALUES (:title, 'About ' || :title, 'Test Venue', :startsAt, :endsAt, :capacity, :status)
                        RETURNING id
                        """)
                .param("title", title)
                .param("startsAt", startsAt)
                .param("endsAt", startsAt.plusHours(3))
                .param("capacity", capacity)
                .param("status", status)
                .query(Long.class)
                .single();
    }

    public long publishedEvent(String title, OffsetDateTime startsAt, int capacity) {
        return event(title, startsAt, capacity, "PUBLISHED");
    }

    /** A registration with a unique email and a real ticket code. Returns the ticket code. */
    public String registration(long eventId, String status) {
        return registration(eventId, UUID.randomUUID() + "@example.com", status);
    }

    /** A registration for a specific email. Returns the ticket code. */
    public String registration(long eventId, String email, String status) {
        String ticketCode = TicketCodes.generate();
        jdbc.sql("""
                        INSERT INTO registrations (event_id, full_name, email, mobile, ticket_code, status)
                        VALUES (:eventId, 'Test Attendee', :email, '09171234567', :ticketCode, :status)
                        """)
                .param("eventId", eventId)
                .param("email", email)
                .param("ticketCode", ticketCode)
                .param("status", status)
                .update();
        return ticketCode;
    }
}
