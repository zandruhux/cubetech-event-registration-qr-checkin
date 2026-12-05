package com.cubetech.eventqr.tickets;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;

import com.cubetech.eventqr.shared.time.TimeConfig;
import com.cubetech.eventqr.support.IntegrationTest;
import com.cubetech.eventqr.support.TestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@IntegrationTest
class TicketControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    TestData data;
    long eventId;
    String code;

    @BeforeEach
    void setUp() {
        data = new TestData(jdbc);
        data.clear();
        eventId = data.publishedEvent("Cebu Dev Meetup 2026", OffsetDateTime.now(TimeConfig.CEBU).plusDays(5), 30);
        code = data.registration(eventId, "juan@example.com", "CONFIRMED");
    }

    @Test
    void codeAndEmailShowTheTicket() throws Exception {
        lookup(code, "juan@example.com")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticketCode").value(code))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.fullName").value("Test Attendee"))
                .andExpect(jsonPath("$.eventTitle").value("Cebu Dev Meetup 2026"))
                .andExpect(jsonPath("$.venue").value("Test Venue"))
                .andExpect(jsonPath("$.startsAt").exists())
                .andExpect(jsonPath("$.endsAt").exists());
    }

    @Test
    void codeAndMobileShowTheTicket() throws Exception {
        lookup(code.toLowerCase(), "0917 123 4567")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticketCode").value(code));
    }

    @Test
    void theTicketNeverShowsEmailMobileOrDatabaseIds() throws Exception {
        lookup(code, "juan@example.com")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").doesNotExist())
                .andExpect(jsonPath("$.mobile").doesNotExist())
                .andExpect(jsonPath("$.id").doesNotExist())
                .andExpect(jsonPath("$.eventId").doesNotExist())
                .andExpect(content().string(not(containsString("juan@example.com"))))
                .andExpect(content().string(not(containsString("09171234567"))));
    }

    @Test
    void wrongEmailShowsTicketNotFoundAndNoDetails() throws Exception {
        lookup(code, "someone.else@example.com")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Ticket not found."))
                .andExpect(jsonPath("$.fullName").doesNotExist())
                .andExpect(content().string(not(containsString("Test Attendee"))))
                .andExpect(content().string(not(containsString("Cebu Dev Meetup"))));
    }

    @Test
    void anotherPersonsEmailDoesNotUnlockMyTicket() throws Exception {
        data.registration(eventId, "maria@example.com", "CONFIRMED");

        lookup(code, "maria@example.com")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Ticket not found."));
    }

    @Test
    void wrongMobileShowsTicketNotFound() throws Exception {
        lookup(code, "09000000000")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Ticket not found."));
    }

    @Test
    void unknownCodeGivesExactlyTheSameAnswerAsAWrongEmail() throws Exception {
        String wrongEmail = lookup(code, "nobody@example.com").andReturn().getResponse().getContentAsString();
        String unknownCode = lookup("TKT-ZZZZ-ZZZZ-ZZZZ", "juan@example.com").andReturn().getResponse().getContentAsString();

        org.assertj.core.api.Assertions.assertThat(unknownCode).isEqualTo(wrongEmail);
    }

    @Test
    void cancelledAndWaitlistedTicketsAreShownWithTheirStatus() throws Exception {
        String cancelled = data.registration(eventId, "cancelled@example.com", "CANCELLED");
        String waitlisted = data.registration(eventId, "waiting@example.com", "WAITLISTED");

        lookup(cancelled, "cancelled@example.com")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        lookup(waitlisted, "waiting@example.com")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WAITLISTED"));
    }

    @Test
    void blankFieldsAreRejectedWithFieldMessages() throws Exception {
        lookup("", "  ")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.ticketCode").value("Ticket code is required."))
                .andExpect(jsonPath("$.errors.contact").value("Email or mobile number is required."));
    }

    private ResultActions lookup(String ticketCode, String contact) throws Exception {
        String body = """
                {"ticketCode": "%s", "contact": "%s"}""".formatted(ticketCode, contact);
        return mvc.perform(post("/api/tickets/lookup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
