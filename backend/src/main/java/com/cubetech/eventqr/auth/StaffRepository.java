package com.cubetech.eventqr.auth;

import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Database access for staff accounts. SQL only, no business rules. */
@Repository
public class StaffRepository {

    private final JdbcClient jdbc;

    public StaffRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Usernames are not case-sensitive. */
    public Optional<StaffUser> findByUsername(String username) {
        return jdbc.sql("""
                        SELECT id, username, password_hash, full_name, role
                        FROM staff_users
                        WHERE lower(username) = lower(:username)
                        """)
                .param("username", username)
                .query((rs, rowNum) -> new StaffUser(
                        rs.getLong("id"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getString("full_name"),
                        StaffRole.valueOf(rs.getString("role"))))
                .optional();
    }

    public void insert(String username, String passwordHash, String fullName, StaffRole role) {
        jdbc.sql("""
                        INSERT INTO staff_users (username, password_hash, full_name, role)
                        VALUES (:username, :passwordHash, :fullName, :role)
                        """)
                .param("username", username)
                .param("passwordHash", passwordHash)
                .param("fullName", fullName)
                .param("role", role.name())
                .update();
    }
}
