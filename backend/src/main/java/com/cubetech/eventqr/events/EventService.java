package com.cubetech.eventqr.events;

import java.time.Clock;
import java.time.LocalDate;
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

    /** Every published event for the staff screens, each marked with whether it is happening today. */
    public List<StaffEventResponse> listForStaff() {
        LocalDate today = LocalDate.now(clock);
        return events.findAllPublished().stream()
                .map(event -> toStaffResponse(event, today))
                .toList();
    }

    /** One published event as staff see it. */
    public StaffEventResponse getStaffEvent(long id) {
        LocalDate today = LocalDate.now(clock);
        return events.findPublishedById(id)
                .map(event -> toStaffResponse(event, today))
                .orElseThrow(() -> ApiException.notFound("Event not found."));
    }

    /**
     * Like {@link #getEvent}, but first locks the event until the caller's transaction ends.
     * Registering uses this so the "is there a spot left?" check and the insert can't be
     * interleaved with another registration. The lock is taken in its own statement so the
     * spot count that follows always sees registrations committed while we waited.
     * Must be called inside a transaction.
     */
    public EventResponse getEventLockedForRegistration(long id) {
        if (!events.lockPublishedById(id)) {
            throw ApiException.notFound("Event not found.");
        }
        return getEvent(id);
    }

    /** "Today" means today in Cebu. An event that runs past midnight counts as today on both days. */
    private static StaffEventResponse toStaffResponse(Event event, LocalDate today) {
        LocalDate firstDay = event.startsAt().toLocalDate();
        LocalDate lastDay = event.endsAt().minusNanos(1).toLocalDate();
        boolean happeningToday = !today.isBefore(firstDay) && !today.isAfter(lastDay);
        return new StaffEventResponse(
                event.id(), event.title(), event.venue(), event.startsAt(), event.endsAt(), event.capacity(), happeningToday);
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
