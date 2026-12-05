package com.cubetech.eventqr.tickets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;
import java.util.Optional;

import com.cubetech.eventqr.registration.RegistrationStatus;
import com.cubetech.eventqr.shared.error.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

/** The lookup rules, tested without a database. */
class TicketServiceTest {

    static final OffsetDateTime START = OffsetDateTime.parse("2026-12-19T13:00:00+08:00");

    TicketRepository repository = mock(TicketRepository.class);
    TicketService service = new TicketService(repository);

    TicketServiceTest() {
        when(repository.findByTicketCode("TKT-ABCD-2345-WXYZ")).thenReturn(Optional.of(
                new Ticket("TKT-ABCD-2345-WXYZ", RegistrationStatus.CONFIRMED, "Juan Dela Cruz",
                        "juan@example.com", "09171234567", null, "Cebu Dev Meetup 2026", "Ayala Center Cebu",
                        START, START.plusHours(4))));
        when(repository.findByTicketCode("TKT-NOPE-NOPE-NOPE")).thenReturn(Optional.empty());
    }

    @Test
    void codeAndEmailMatch() {
        TicketResponse response = service.lookup(new TicketLookupRequest("TKT-ABCD-2345-WXYZ", "juan@example.com"));

        assertThat(response.fullName()).isEqualTo("Juan Dela Cruz");
        assertThat(response.eventTitle()).isEqualTo("Cebu Dev Meetup 2026");
        assertThat(response.status()).isEqualTo(RegistrationStatus.CONFIRMED);
    }

    @Test
    void emailCapitalsDontMatter() {
        assertThat(service.lookup(new TicketLookupRequest("TKT-ABCD-2345-WXYZ", "JUAN@Example.COM")).ticketCode())
                .isEqualTo("TKT-ABCD-2345-WXYZ");
    }

    @Test
    void ticketCodeCapitalsAndSpacesDontMatter() {
        assertThat(service.lookup(new TicketLookupRequest("  tkt-abcd-2345-wxyz ", "juan@example.com")).ticketCode())
                .isEqualTo("TKT-ABCD-2345-WXYZ");
    }

    @Test
    void mobileNumberWorksInsteadOfEmail_evenWithSpacesOrDashes() {
        assertThat(service.lookup(new TicketLookupRequest("TKT-ABCD-2345-WXYZ", "09171234567")).fullName())
                .isEqualTo("Juan Dela Cruz");
        assertThat(service.lookup(new TicketLookupRequest("TKT-ABCD-2345-WXYZ", "0917 123 4567")).fullName())
                .isEqualTo("Juan Dela Cruz");
        assertThat(service.lookup(new TicketLookupRequest("TKT-ABCD-2345-WXYZ", "0917-123-4567")).fullName())
                .isEqualTo("Juan Dela Cruz");
    }

    @Test
    void wrongEmailWrongMobileAndUnknownCodeAllGiveTheSameAnswer() {
        TicketLookupRequest wrongEmail = new TicketLookupRequest("TKT-ABCD-2345-WXYZ", "maria@example.com");
        TicketLookupRequest wrongMobile = new TicketLookupRequest("TKT-ABCD-2345-WXYZ", "09999999999");
        TicketLookupRequest unknownCode = new TicketLookupRequest("TKT-NOPE-NOPE-NOPE", "juan@example.com");

        for (TicketLookupRequest request : new TicketLookupRequest[] {wrongEmail, wrongMobile, unknownCode}) {
            assertThatThrownBy(() -> service.lookup(request))
                    .isInstanceOf(ApiException.class)
                    .hasMessage("Ticket not found.")
                    .extracting(e -> ((ApiException) e).getStatus())
                    .isEqualTo(HttpStatus.NOT_FOUND);
        }
    }

    @Test
    void anEmailThatOnlyStartsLikeTheRealOneDoesNotMatch() {
        assertThatThrownBy(() -> service.lookup(new TicketLookupRequest("TKT-ABCD-2345-WXYZ", "juan@example.co")))
                .hasMessage("Ticket not found.");
    }
}
