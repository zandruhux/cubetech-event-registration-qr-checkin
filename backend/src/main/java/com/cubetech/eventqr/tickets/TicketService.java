package com.cubetech.eventqr.tickets;

import java.util.Locale;

import com.cubetech.eventqr.shared.error.ApiException;
import org.springframework.stereotype.Service;

/**
 * Ticket lookup rules. A ticket is only shown when the code AND the email (or mobile number) match.
 * Every way of getting it wrong gives the same "Ticket not found." so nobody can learn whether a
 * code exists, or whose email goes with it.
 */
@Service
public class TicketService {

    private static final String NOT_FOUND = "Ticket not found.";

    private final TicketRepository tickets;

    public TicketService(TicketRepository tickets) {
        this.tickets = tickets;
    }

    public TicketResponse lookup(TicketLookupRequest request) {
        String ticketCode = request.ticketCode().toUpperCase(Locale.ROOT);

        return tickets.findByTicketCode(ticketCode)
                .filter(ticket -> matchesContact(ticket, request.contact()))
                .map(TicketResponse::of)
                .orElseThrow(() -> ApiException.notFound(NOT_FOUND));
    }

    /** Something with an @ is an email (any capitals); anything else is a mobile number (spaces and dashes ignored). */
    private static boolean matchesContact(Ticket ticket, String contact) {
        if (contact.contains("@")) {
            return ticket.email().equalsIgnoreCase(contact);
        }
        return ticket.mobile().equals(contact.replaceAll("[\\s-]", ""));
    }
}
