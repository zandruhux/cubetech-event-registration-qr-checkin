package com.cubetech.eventqr.registration;

import java.time.OffsetDateTime;

/** A registration row from the database. Times are in Cebu time; checkedInAt is null until check-in. */
public record Registration(
        long id,
        long eventId,
        String fullName,
        String email,
        String mobile,
        String ticketCode,
        RegistrationStatus status,
        OffsetDateTime registeredAt,
        OffsetDateTime checkedInAt) {
}
