package com.cubetech.eventqr.events;

import java.time.OffsetDateTime;

/**
 * An event row from the database, plus how many spots are already taken
 * (registrations that are CONFIRMED or CHECKED_IN). Times are in Cebu time.
 */
public record Event(
        long id,
        String title,
        String description,
        String venue,
        OffsetDateTime startsAt,
        OffsetDateTime endsAt,
        int capacity,
        String status,
        int spotsTaken) {
}
