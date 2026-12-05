package com.cubetech.eventqr.tickets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.Optional;

import com.cubetech.eventqr.registration.RegistrationStatus;
import com.cubetech.eventqr.shared.time.CebuTime;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Database access for tickets. SQL only, no business rules. */
@Repository
public class TicketRepository {

    private final JdbcClient jdbc;

    public TicketRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Ticket> findByTicketCode(String ticketCode) {
        return jdbc.sql("""
                        SELECT r.ticket_code, r.status, r.full_name, r.email, r.mobile, r.checked_in_at,
                               e.title, e.venue, e.starts_at, e.ends_at
                        FROM registrations r
                        JOIN events e ON e.id = r.event_id
                        WHERE r.ticket_code = :ticketCode
                        """)
                .param("ticketCode", ticketCode)
                .query(TicketRepository::toTicket)
                .optional();
    }

    private static Ticket toTicket(ResultSet rs, int rowNum) throws SQLException {
        return new Ticket(
                rs.getString("ticket_code"),
                RegistrationStatus.valueOf(rs.getString("status")),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("mobile"),
                CebuTime.toCebu(rs.getObject("checked_in_at", OffsetDateTime.class)),
                rs.getString("title"),
                rs.getString("venue"),
                CebuTime.toCebu(rs.getObject("starts_at", OffsetDateTime.class)),
                CebuTime.toCebu(rs.getObject("ends_at", OffsetDateTime.class)));
    }
}
