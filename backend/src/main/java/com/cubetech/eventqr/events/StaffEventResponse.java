package com.cubetech.eventqr.events;

import java.time.OffsetDateTime;

/** An event in the staff pickers. {@code today} is true when the event is happening today (Cebu time). */
public record StaffEventResponse(
        long id,
        String title,
        String venue,
        OffsetDateTime startsAt,
        OffsetDateTime endsAt,
        int capacity,
        boolean today) {
}
