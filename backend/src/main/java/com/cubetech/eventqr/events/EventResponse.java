package com.cubetech.eventqr.events;

import java.time.OffsetDateTime;

/**
 * An event as attendees see it. Times are in Cebu time (+08:00).
 * {@code canRegister} is false when the event is full or has ended.
 */
public record EventResponse(
        long id,
        String title,
        String description,
        String venue,
        OffsetDateTime startsAt,
        OffsetDateTime endsAt,
        int capacity,
        int spotsLeft,
        boolean full,
        boolean ended,
        boolean canRegister) {
}
