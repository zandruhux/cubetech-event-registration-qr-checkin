package com.cubetech.eventqr.events;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;

import com.cubetech.eventqr.shared.error.ApiException;
import org.springframework.stereotype.Service;

/** Event rules: spots left, full, ended, and whether registration is open. */
@Service
public class EventService {

    private final EventRepository events;
    private final Clock clock;

    public EventService(EventRepository events, Clock clock) {
        this.events = events;
        this.clock = clock;
    }

    /** Published events that haven't ended yet, soonest first. */
    public List<EventResponse> listUpcoming() {
        OffsetDateTime now = OffsetDateTime.now(clock);
        return events.findPublishedEndingAfter(now).stream()
                .map(event -> toResponse(event, now))
                .toList();
    }

    /** One published event. Ended events are still shown, marked as ended. */
    public EventResponse getEvent(long id) {
        OffsetDateTime now = OffsetDateTime.now(clock);
        return events.findPublishedById(id)
                .map(event -> toResponse(event, now))
                .orElseThrow(() -> ApiException.notFound("Event not found."));
    }

    private static EventResponse toResponse(Event event, OffsetDateTime now) {
        int spotsLeft = Math.max(0, event.capacity() - event.spotsTaken());
        boolean full = spotsLeft == 0;
        boolean ended = !event.endsAt().isAfter(now);

        return new EventResponse(
                event.id(),
                event.title(),
                event.description(),
                event.venue(),
                event.startsAt(),
                event.endsAt(),
                event.capacity(),
                spotsLeft,
                full,
                ended,
                !full && !ended);
    }
}
