package com.cubetech.eventqr.tickets;

import java.time.OffsetDateTime;

import com.cubetech.eventqr.registration.RegistrationStatus;

/** A registration together with its event's details. Email and mobile are kept for checking the lookup only. */
public record Ticket(
        String ticketCode,
        RegistrationStatus status,
        String fullName,
        String email,
        String mobile,
        OffsetDateTime checkedInAt,
        String eventTitle,
        String venue,
        OffsetDateTime startsAt,
        OffsetDateTime endsAt) {
}
