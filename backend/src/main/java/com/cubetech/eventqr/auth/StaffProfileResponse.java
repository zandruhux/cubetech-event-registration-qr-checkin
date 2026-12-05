package com.cubetech.eventqr.auth;

/** Who is signed in, read from the token. */
public record StaffProfileResponse(String username, String fullName, String role) {
}
