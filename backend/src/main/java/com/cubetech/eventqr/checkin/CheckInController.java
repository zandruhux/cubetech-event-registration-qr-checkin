package com.cubetech.eventqr.checkin;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Staff only (everything under /api/staff needs a sign-in). All five scan outcomes come back as
 * a normal 200 answer with a "result"; real problems (no such event, not the event day) are errors.
 */
@RestController
@RequestMapping("/api/staff/events/{eventId}/check-ins")
public class CheckInController {

    private final CheckInService checkInService;

    public CheckInController(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    @PostMapping
    public CheckInResponse checkIn(
            @PathVariable long eventId, @Valid @RequestBody CheckInRequest request, @AuthenticationPrincipal Jwt token) {
        return checkInService.checkIn(eventId, request.ticketCode(), token.getSubject());
    }
}
