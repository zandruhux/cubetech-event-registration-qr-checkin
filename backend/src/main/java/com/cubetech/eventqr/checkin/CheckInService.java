package com.cubetech.eventqr.checkin;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Locale;

import com.cubetech.eventqr.auth.StaffRepository;
import com.cubetech.eventqr.events.EventService;
import com.cubetech.eventqr.shared.error.ApiException;
import com.cubetech.eventqr.shared.time.CebuTime;
import org.springframework.stereotype.Service;

/**
 * Check-in rules, in the order the brief gives them:
 * 1. the event must be happening today,
 * 2. the code must belong to THIS event (a made-up code and another event's code look the same),
 * 3. then the ticket's status decides: only a CONFIRMED ticket is checked in, and only once.
 */
@Service
public class CheckInService {

    private final CheckInRepository checkIns;
    private final EventService eventService;
    private final StaffRepository staff;
    private final Clock clock;

    public CheckInService(CheckInRepository checkIns, EventService eventService, StaffRepository staff, Clock clock) {
        this.checkIns = checkIns;
        this.eventService = eventService;
        this.staff = staff;
        this.clock = clock;
    }

    public CheckInResponse checkIn(long eventId, String ticketCode, String staffUsername) {
        if (!eventService.getStaffEvent(eventId).today()) {
            throw ApiException.conflict("Check-in is only open on the day of the event.");
        }
        long staffId = staff.findByUsername(staffUsername)
                .orElseThrow(() -> ApiException.unauthorized("Please sign in to continue."))
                .id();
        String code = ticketCode.toUpperCase(Locale.ROOT);

        // Try to be the one who checks it in. If that works, we're done.
        OffsetDateTime now = CebuTime.toCebu(OffsetDateTime.now(clock));
        var justCheckedIn = checkIns.checkInIfConfirmed(eventId, code, staffId, now);
        if (justCheckedIn.isPresent()) {
            return CheckInResponse.of(CheckInResult.CHECKED_IN, justCheckedIn.get().fullName(), justCheckedIn.get().checkedInAt());
        }

        // Otherwise find out why not.
        return checkIns.findInEvent(eventId, code)
                .map(CheckInService::explain)
                .orElseGet(CheckInResponse::invalid);
    }

    private static CheckInResponse explain(CheckInTicket ticket) {
        return switch (ticket.status()) {
            case CHECKED_IN -> CheckInResponse.of(CheckInResult.ALREADY_CHECKED_IN, ticket.fullName(), ticket.checkedInAt());
            case WAITLISTED -> CheckInResponse.of(CheckInResult.WAITLISTED, ticket.fullName(), null);
            case CANCELLED -> CheckInResponse.of(CheckInResult.CANCELLED, ticket.fullName(), null);
            // CONFIRMED can only get here if it was checked in between our two statements; show it as taken.
            case CONFIRMED -> CheckInResponse.of(CheckInResult.ALREADY_CHECKED_IN, ticket.fullName(), ticket.checkedInAt());
        };
    }
}
