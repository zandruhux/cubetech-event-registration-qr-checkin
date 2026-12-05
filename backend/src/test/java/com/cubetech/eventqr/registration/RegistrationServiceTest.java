package com.cubetech.eventqr.registration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;

import com.cubetech.eventqr.events.EventResponse;
import com.cubetech.eventqr.events.EventService;
import com.cubetech.eventqr.shared.error.ApiException;
import org.junit.jupiter.api.Test;

/** The registration rules, tested without a database. */
class RegistrationServiceTest {

    static final OffsetDateTime START = OffsetDateTime.parse("2026-12-19T13:00:00+08:00");

    EventService eventService = mock(EventService.class);
    RegistrationRepository repository = mock(RegistrationRepository.class);
    RegistrationService service = new RegistrationService(eventService, repository);

    RegistrationRequest request = new RegistrationRequest("Juan Dela Cruz", "juan@example.com", "09171234567");

    @Test
    void registersAConfirmedTicketForAnOpenEvent() {
        when(eventService.getEventLockedForRegistration(1)).thenReturn(event(false, false));
        when(repository.existsActiveByEmail(1, "juan@example.com")).thenReturn(false);
        when(repository.insert(eq(1L), eq("Juan Dela Cruz"), eq("juan@example.com"), eq("09171234567"),
                any(), eq(RegistrationStatus.CONFIRMED)))
                .thenAnswer(call -> new Registration(10, 1, "Juan Dela Cruz", "juan@example.com", "09171234567",
                        call.getArgument(4), RegistrationStatus.CONFIRMED, START, null));

        RegistrationResponse response = service.register(1, request);

        assertThat(response.ticketCode()).startsWith("TKT-");
        assertThat(response.status()).isEqualTo(RegistrationStatus.CONFIRMED);
        assertThat(response.fullName()).isEqualTo("Juan Dela Cruz");
        assertThat(response.eventTitle()).isEqualTo("Cebu Dev Meetup 2026");
    }

    @Test
    void fullEventIsRejected() {
        when(eventService.getEventLockedForRegistration(1)).thenReturn(event(true, false));

        assertThatThrownBy(() -> service.register(1, request))
                .isInstanceOf(ApiException.class)
                .hasMessage("This event is full.");
        verify(repository, never()).insert(any(Long.class), any(), any(), any(), any(), any());
    }

    @Test
    void endedEventIsRejected() {
        when(eventService.getEventLockedForRegistration(1)).thenReturn(event(false, true));

        assertThatThrownBy(() -> service.register(1, request))
                .isInstanceOf(ApiException.class)
                .hasMessage("Registration is closed for this event.");
    }

    @Test
    void sameEmailTwiceIsRejected() {
        when(eventService.getEventLockedForRegistration(1)).thenReturn(event(false, false));
        when(repository.existsActiveByEmail(1, "juan@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.register(1, request))
                .isInstanceOf(ApiException.class)
                .hasMessage("This email is already registered for this event.");
        verify(repository, never()).insert(any(Long.class), any(), any(), any(), any(), any());
    }

    @Test
    void anExistingTicketHolderOfAFullEventHearsTheyAreAlreadyRegistered() {
        when(eventService.getEventLockedForRegistration(1)).thenReturn(event(true, false));
        when(repository.existsActiveByEmail(1, "juan@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.register(1, request))
                .hasMessage("This email is already registered for this event.");
    }

    @Test
    void requestTrimsSpacesAndLowerCasesTheEmail() {
        RegistrationRequest messy = new RegistrationRequest("  Juan  ", "  Juan@Example.COM ", " 09171234567 ");

        assertThat(messy.fullName()).isEqualTo("Juan");
        assertThat(messy.email()).isEqualTo("juan@example.com");
        assertThat(messy.mobile()).isEqualTo("09171234567");
    }

    private static EventResponse event(boolean full, boolean ended) {
        return new EventResponse(1, "Cebu Dev Meetup 2026", "About", "Ayala Center Cebu", START,
                START.plusHours(4), 30, full ? 0 : 5, full, ended, !full && !ended);
    }
}
