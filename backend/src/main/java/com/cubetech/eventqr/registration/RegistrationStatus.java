package com.cubetech.eventqr.registration;

/**
 * Where a registration stands. Only CONFIRMED and CHECKED_IN use up a spot.
 */
public enum RegistrationStatus {
    CONFIRMED,
    CHECKED_IN,
    WAITLISTED,
    CANCELLED
}
