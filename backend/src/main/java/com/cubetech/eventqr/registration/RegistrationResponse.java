package com.cubetech.eventqr.registration;

import java.time.OffsetDateTime;

import com.cubetech.eventqr.events.EventResponse;

/** What the attendee gets back after registering: their ticket code and the event details. */
public record RegistrationResponse(
        String ticketCode,
        RegistrationStatus status,
        String fullName,
        long eventId,
        String eventTitle,
        OffsetDateTime startsAt,
        OffsetDateTime endsAt,
        String venue) {

    public static RegistrationResponse of(Registration registration, EventResponse event) {
        return new RegistrationResponse(
                registration.ticketCode(),
                registration.status(),
                registration.fullName(),
                event.id(),
                event.title(),
                event.startsAt(),
                event.endsAt(),
                event.venue());
    }
}
