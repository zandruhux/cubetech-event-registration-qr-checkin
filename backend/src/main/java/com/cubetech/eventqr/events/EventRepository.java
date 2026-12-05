package com.cubetech.eventqr.events;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import com.cubetech.eventqr.shared.time.TimeConfig;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Database access for events. SQL only, no business rules.
 * Spots taken = registrations that are CONFIRMED or CHECKED_IN (waitlisted and cancelled don't count).
 */
@Repository
public class EventRepository {

    private static final String SELECT_EVENTS_WITH_SPOTS_TAKEN = """
            SELECT e.id, e.title, e.description, e.venue, e.starts_at, e.ends_at, e.capacity, e.status,
                   COUNT(r.id) AS spots_taken
            FROM events e
            LEFT JOIN registrations r
                   ON r.event_id = e.id AND r.status IN ('CONFIRMED', 'CHECKED_IN')
            """;

    private final JdbcClient jdbc;

    public EventRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Published events that end after the given time, soonest first. */
    public List<Event> findPublishedEndingAfter(OffsetDateTime time) {
        return jdbc.sql(SELECT_EVENTS_WITH_SPOTS_TAKEN + """
                        WHERE e.status = 'PUBLISHED' AND e.ends_at > :time
                        GROUP BY e.id
                        ORDER BY e.starts_at
                        """)
                .param("time", time)
                .query(EventRepository::toEvent)
                .list();
    }

    /** One published event, including one that has already ended. */
    public Optional<Event> findPublishedById(long id) {
        return jdbc.sql(SELECT_EVENTS_WITH_SPOTS_TAKEN + """
                        WHERE e.status = 'PUBLISHED' AND e.id = :id
                        GROUP BY e.id
                        """)
                .param("id", id)
                .query(EventRepository::toEvent)
                .optional();
    }

    private static Event toEvent(ResultSet rs, int rowNum) throws SQLException {
        return new Event(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getString("venue"),
                cebuTime(rs, "starts_at"),
                cebuTime(rs, "ends_at"),
                rs.getInt("capacity"),
                rs.getString("status"),
                rs.getInt("spots_taken"));
    }

    private static OffsetDateTime cebuTime(ResultSet rs, String column) throws SQLException {
        return rs.getObject(column, OffsetDateTime.class)
                .atZoneSameInstant(TimeConfig.CEBU)
                .toOffsetDateTime();
    }
}
