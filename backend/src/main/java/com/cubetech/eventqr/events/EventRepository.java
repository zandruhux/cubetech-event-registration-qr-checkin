package com.cubetech.eventqr.events;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import com.cubetech.eventqr.shared.time.CebuTime;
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

    /** Every published event, past or future, soonest first. For the staff screens. */
    public List<Event> findAllPublished() {
        return jdbc.sql(SELECT_EVENTS_WITH_SPOTS_TAKEN + """
                        WHERE e.status = 'PUBLISHED'
                        GROUP BY e.id
                        ORDER BY e.starts_at
                        """)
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

    /**
     * Locks the event row until the current transaction ends, so only one registration for this
     * event runs at a time. Anyone else registering for the same event waits here.
     * Must be called inside a transaction. Returns false if there is no such published event.
     */
    public boolean lockPublishedById(long id) {
        return jdbc.sql("SELECT id FROM events WHERE id = :id AND status = 'PUBLISHED' FOR UPDATE")
                .param("id", id)
                .query(Long.class)
                .optional()
                .isPresent();
    }

    private static Event toEvent(ResultSet rs, int rowNum) throws SQLException {
        return new Event(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getString("venue"),
                CebuTime.toCebu(rs.getObject("starts_at", OffsetDateTime.class)),
                CebuTime.toCebu(rs.getObject("ends_at", OffsetDateTime.class)),
                rs.getInt("capacity"),
                rs.getString("status"),
                rs.getInt("spots_taken"));
    }
}
