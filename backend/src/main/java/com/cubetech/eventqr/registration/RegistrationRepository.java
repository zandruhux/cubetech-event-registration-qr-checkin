package com.cubetech.eventqr.registration;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;

import com.cubetech.eventqr.shared.time.CebuTime;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Database access for registrations. SQL only, no business rules. */
@Repository
public class RegistrationRepository {

    private static final String COLUMNS =
            "id, event_id, full_name, email, mobile, ticket_code, status, registered_at, checked_in_at";

    private final JdbcClient jdbc;

    public RegistrationRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** True if this email already has a registration for the event that isn't cancelled. */
    public boolean existsActiveByEmail(long eventId, String email) {
        return jdbc.sql("""
                        SELECT EXISTS (
                            SELECT 1 FROM registrations
                            WHERE event_id = :eventId AND lower(email) = lower(:email) AND status <> 'CANCELLED')
                        """)
                .param("eventId", eventId)
                .param("email", email)
                .query(Boolean.class)
                .single();
    }

    public Registration insert(long eventId, String fullName, String email, String mobile,
                               String ticketCode, RegistrationStatus status) {
        return jdbc.sql("""
                        INSERT INTO registrations (event_id, full_name, email, mobile, ticket_code, status)
                        VALUES (:eventId, :fullName, :email, :mobile, :ticketCode, :status)
                        RETURNING\s""" + COLUMNS)
                .param("eventId", eventId)
                .param("fullName", fullName)
                .param("email", email)
                .param("mobile", mobile)
                .param("ticketCode", ticketCode)
                .param("status", status.name())
                .query(RegistrationRepository::toRegistration)
                .single();
    }

    private static Registration toRegistration(ResultSet rs, int rowNum) throws SQLException {
        return new Registration(
                rs.getLong("id"),
                rs.getLong("event_id"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("mobile"),
                rs.getString("ticket_code"),
                RegistrationStatus.valueOf(rs.getString("status")),
                CebuTime.toCebu(rs.getObject("registered_at", OffsetDateTime.class)),
                CebuTime.toCebu(rs.getObject("checked_in_at", OffsetDateTime.class)));
    }
}
