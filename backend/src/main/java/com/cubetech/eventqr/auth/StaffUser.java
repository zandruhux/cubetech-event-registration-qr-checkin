package com.cubetech.eventqr.auth;

/** One row of staff_users. The password is only ever kept as a bcrypt hash. */
public record StaffUser(long id, String username, String passwordHash, String fullName, StaffRole role) {
}
