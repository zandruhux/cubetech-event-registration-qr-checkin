package com.cubetech.eventqr.tickets;

import java.time.OffsetDateTime;

import com.cubetech.eventqr.registration.RegistrationStatus;

/**
 * What the ticket page shows. Only the attendee's own name and the event details:
 * no email, mobile number or database ids.
 */
public record TicketResponse(
        String ticketCode,
        RegistrationStatus status,
        String fullName,
        String eventTitle,
        OffsetDateTime startsAt,
        OffsetDateTime endsAt,
        String venue,
        OffsetDateTime checkedInAt) {

    public static TicketResponse of(Ticket ticket) {
        return new TicketResponse(
                ticket.ticketCode(),
                ticket.status(),
                ticket.fullName(),
                ticket.eventTitle(),
                ticket.startsAt(),
                ticket.endsAt(),
                ticket.venue(),
                ticket.checkedInAt());
    }
}
