package com.cubetech.eventqr.tickets;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * What the attendee types to find their ticket: the ticket code, plus either their email or their
 * mobile number. This is sent in the request body (not the address) so it stays out of logs and history.
 */
public record TicketLookupRequest(

        @NotBlank(message = "Ticket code is required.")
        @Size(max = 50, message = "Ticket not found.")
        String ticketCode,

        @NotBlank(message = "Email or mobile number is required.")
        @Size(max = 254, message = "Ticket not found.")
        String contact) {

    public TicketLookupRequest {
        ticketCode = ticketCode == null ? null : ticketCode.strip();
        contact = contact == null ? null : contact.strip();
    }
}
