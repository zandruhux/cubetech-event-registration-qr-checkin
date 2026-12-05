package com.cubetech.eventqr.registration;

import com.cubetech.eventqr.events.EventResponse;
import com.cubetech.eventqr.events.EventService;
import com.cubetech.eventqr.shared.error.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Registration rules: the event must be open, the email new for this event, and a spot free. */
@Service
public class RegistrationService {

    private final EventService eventService;
    private final RegistrationRepository registrations;

    public RegistrationService(EventService eventService, RegistrationRepository registrations) {
        this.eventService = eventService;
        this.registrations = registrations;
    }

    /**
     * Everything runs in one transaction that holds a lock on the event. If two people go for
     * the last spot at the same moment, the second waits, then sees "full" and is turned away.
     */
    @Transactional
    public RegistrationResponse register(long eventId, RegistrationRequest request) {
        EventResponse event = eventService.getEventLockedForRegistration(eventId);

        if (event.ended()) {
            throw ApiException.conflict("Registration is closed for this event.");
        }
        // Checked before "full" so someone who already has a ticket hears that, not "full".
        if (registrations.existsActiveByEmail(eventId, request.email())) {
            throw ApiException.conflict("This email is already registered for this event.");
        }
        if (event.full()) {
            throw ApiException.conflict("This event is full.");
        }

        Registration registration = registrations.insert(
                eventId,
                request.fullName(),
                request.email(),
                request.mobile(),
                TicketCodes.generate(),
                RegistrationStatus.CONFIRMED);

        return RegistrationResponse.of(registration, event);
    }
}
