package com.cubetech.eventqr.tickets;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Public endpoint: an attendee finds their own ticket again with their ticket code and email or mobile. */
@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    // POST, not GET, so the email never ends up in the address bar, browser history or server logs.
    @PostMapping("/lookup")
    public TicketResponse lookup(@Valid @RequestBody TicketLookupRequest request) {
        return ticketService.lookup(request);
    }
}
