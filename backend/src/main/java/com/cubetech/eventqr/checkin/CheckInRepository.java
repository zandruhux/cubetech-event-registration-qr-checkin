package com.cubetech.eventqr.checkin;

import java.time.OffsetDateTime;
import java.util.Optional;

import com.cubetech.eventqr.registration.RegistrationStatus;
import com.cubetech.eventqr.shared.time.CebuTime;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Database access for check-in. SQL only, no business rules. */
@Repository
public class CheckInRepository {

    private final JdbcClient jdbc;

    public CheckInRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Checks a ticket in, but only if it is CONFIRMED and belongs to this event. This is ONE statement,
     * so when two phones scan the same ticket at the same moment the database lets one of them
     * change the row; the other then sees it is no longer CONFIRMED and updates nothing.
     * Returns the ticket when this call did the check-in, or empty when it did not.
     */
    public Optional<CheckInTicket> checkInIfConfirmed(long eventId, String ticketCode, long staffId, OffsetDateTime now) {
        return jdbc.sql("""
                        UPDATE registrations
                        SET status = 'CHECKED_IN', checked_in_at = :now, checked_in_by = :staffId
                        WHERE event_id = :eventId AND ticket_code = :ticketCode AND status = 'CONFIRMED'
                        RETURNING full_name, status, checked_in_at
                        """)
                .param("now", now)
                .param("staffId", staffId)
                .param("eventId", eventId)
                .param("ticketCode", ticketCode)
                .query((rs, rowNum) -> toTicket(rs.getString("full_name"), rs.getString("status"),
                        rs.getObject("checked_in_at", OffsetDateTime.class)))
                .optional();
    }

    /** The ticket with this code, but only if it belongs to this event. */
    public Optional<CheckInTicket> findInEvent(long eventId, String ticketCode) {
        return jdbc.sql("""
                        SELECT full_name, status, checked_in_at
                        FROM registrations
                        WHERE event_id = :eventId AND ticket_code = :ticketCode
                        """)
                .param("eventId", eventId)
                .param("ticketCode", ticketCode)
                .query((rs, rowNum) -> toTicket(rs.getString("full_name"), rs.getString("status"),
                        rs.getObject("checked_in_at", OffsetDateTime.class)))
                .optional();
    }

    private static CheckInTicket toTicket(String fullName, String status, OffsetDateTime checkedInAt) {
        return new CheckInTicket(fullName, RegistrationStatus.valueOf(status), CebuTime.toCebu(checkedInAt));
    }
}
