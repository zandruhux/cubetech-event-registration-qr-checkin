package com.cubetech.eventqr.auth;

import java.time.Instant;

/** The token the frontend sends with every staff request, plus who just signed in. */
public record LoginResponse(String token, Instant expiresAt, String username, String fullName, StaffRole role) {
}
