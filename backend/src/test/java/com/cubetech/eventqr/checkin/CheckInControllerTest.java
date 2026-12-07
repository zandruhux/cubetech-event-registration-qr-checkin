package com.cubetech.eventqr.checkin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.cubetech.eventqr.shared.time.TimeConfig;
import com.cubetech.eventqr.support.IntegrationTest;
import com.cubetech.eventqr.support.TestData;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@IntegrationTest
class CheckInControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    TestData data;
    OffsetDateTime now;
    String token;
    long todayEvent;

    @BeforeEach
    void setUp() throws Exception {
        data = new TestData(jdbc);
        data.clear();
        data.staff("staff", "Correct-Horse-9");
        now = OffsetDateTime.now(TimeConfig.CEBU);
        todayEvent = data.publishedEvent("Check-in Day", now.minusHours(1), 30);

        String login = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"staff\", \"password\": \"Correct-Horse-9\"}"))
                .andReturn().getResponse().getContentAsString();
        token = JsonPath.read(login, "$.token");
    }

    // ---- the five results ----

    @Test
    void aConfirmedTicketIsCheckedInAndTheTimeAndStaffAreSaved() throws Exception {
        String code = data.registration(todayEvent, "CONFIRMED");

        checkIn(todayEvent, code)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("CHECKED_IN"))
                .andExpect(jsonPath("$.message").value("Checked in"))
                .andExpect(jsonPath("$.fullName").value("Test Attendee"))
                .andExpect(jsonPath("$.checkedInAt").exists());

        var row = jdbc.sql("SELECT status, checked_in_at, checked_in_by FROM registrations WHERE ticket_code = :c")
                .param("c", code).query().singleRow();
        assertThat(row.get("status")).isEqualTo("CHECKED_IN");
        assertThat(row.get("checked_in_at")).isNotNull();
        long staffId = jdbc.sql("SELECT id FROM staff_users WHERE username = 'staff'").query(Long.class).single();
        assertThat(((Number) row.get("checked_in_by")).longValue()).isEqualTo(staffId);
    }

    @Test
    void theSameTicketAgainShowsAlreadyCheckedInWithTheFirstTime() throws Exception {
        String code = data.registration(todayEvent, "CONFIRMED");
        String first = checkIn(todayEvent, code).andReturn().getResponse().getContentAsString();
        String firstTime = JsonPath.read(first, "$.checkedInAt");

        checkIn(todayEvent, code)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("ALREADY_CHECKED_IN"))
                .andExpect(jsonPath("$.message").value("Already checked in"))
                .andExpect(jsonPath("$.fullName").value("Test Attendee"))
                .andExpect(jsonPath("$.checkedInAt").value(firstTime));
    }

    @Test
    void aMadeUpCodeIsInvalidAndShowsNoDetails() throws Exception {
        data.registration(todayEvent, "CONFIRMED");

        checkIn(todayEvent, "TKT-AAAA-BBBB-CCCC")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("INVALID"))
                .andExpect(jsonPath("$.message").value("Invalid ticket"))
                .andExpect(jsonPath("$.fullName").doesNotExist())
                .andExpect(jsonPath("$.checkedInAt").doesNotExist());
    }

    @Test
    void aRealCodeFromADifferentEventIsInvalidAndStaysUnused() throws Exception {
        long otherEvent = data.publishedEvent("Other Event", now.minusHours(1), 30);
        String otherCode = data.registration(otherEvent, "CONFIRMED");

        checkIn(todayEvent, otherCode)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("INVALID"))
                .andExpect(jsonPath("$.fullName").doesNotExist())
                .andExpect(content().string(not(containsString("Test Attendee"))));

        assertThat(statusOf(otherCode)).isEqualTo("CONFIRMED");
    }

    @Test
    void waitlistedAndCancelledTicketsAreNotCheckedIn() throws Exception {
        String waitlisted = data.registration(todayEvent, "WAITLISTED");
        String cancelled = data.registration(todayEvent, "CANCELLED");

        checkIn(todayEvent, waitlisted)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("WAITLISTED"))
                .andExpect(jsonPath("$.message").value("On waitlist — not confirmed"))
                .andExpect(jsonPath("$.checkedInAt").doesNotExist());
        checkIn(todayEvent, cancelled)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("CANCELLED"))
                .andExpect(jsonPath("$.message").value("Cancelled"));

        assertThat(statusOf(waitlisted)).isEqualTo("WAITLISTED");
        assertThat(statusOf(cancelled)).isEqualTo("CANCELLED");
    }

    @Test
    void codeCapitalsAndSpacesDontMatter() throws Exception {
        String code = data.registration(todayEvent, "CONFIRMED");

        checkIn(todayEvent, "  " + code.toLowerCase() + " ")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("CHECKED_IN"));
    }

    // ---- the event rules ----

    @Test
    void checkInIsRefusedWhenTheEventIsNotToday() throws Exception {
        long future = data.publishedEvent("Next Week", now.plusDays(5), 30);
        long past = data.publishedEvent("Last Week", now.minusDays(5), 30);
        String futureCode = data.registration(future, "CONFIRMED");
        String pastCode = data.registration(past, "CONFIRMED");

        checkIn(future, futureCode)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Check-in is only open on the day of the event."));
        checkIn(past, pastCode).andExpect(status().isConflict());

        assertThat(statusOf(futureCode)).isEqualTo("CONFIRMED");
        assertThat(statusOf(pastCode)).isEqualTo("CONFIRMED");
    }

    @Test
    void draftAndMissingEventsAreNotFound() throws Exception {
        long draft = data.event("Draft", now.minusHours(1), 30, "DRAFT");

        checkIn(draft, "TKT-AAAA-BBBB-CCCC").andExpect(status().isNotFound());
        checkIn(999_999, "TKT-AAAA-BBBB-CCCC").andExpect(status().isNotFound());
    }

    // ---- who may do it, and bad input ----

    @Test
    void signedOutVisitorsCannotCheckAnyoneIn() throws Exception {
        String code = data.registration(todayEvent, "CONFIRMED");

        mvc.perform(post("/api/staff/events/" + todayEvent + "/check-ins")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ticketCode\": \"" + code + "\"}"))
                .andExpect(status().isUnauthorized());

        assertThat(statusOf(code)).isEqualTo("CONFIRMED");
    }

    @Test
    void aBlankCodeIsRejectedWithAFieldMessage() throws Exception {
        checkIn(todayEvent, "  ")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.ticketCode").value("Ticket code is required."));
    }

    // ---- two phones at once ----

    @Test
    void whenManyPhonesScanTheSameTicketAtOnce_onlyOneShowsCheckedIn() throws Exception {
        String code = data.registration(todayEvent, "CONFIRMED");
        int phones = 8;

        ExecutorService pool = Executors.newFixedThreadPool(phones);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<String>> results = new ArrayList<>();
        for (int i = 0; i < phones; i++) {
            results.add(pool.submit(() -> {
                go.await();
                String body = checkIn(todayEvent, code).andReturn().getResponse().getContentAsString();
                return JsonPath.<String>read(body, "$.result");
            }));
        }
        go.countDown();

        List<String> outcomes = new ArrayList<>();
        for (Future<String> result : results) {
            outcomes.add(result.get());
        }
        pool.shutdown();

        assertThat(outcomes.stream().filter("CHECKED_IN"::equals)).hasSize(1);
        assertThat(outcomes.stream().filter("ALREADY_CHECKED_IN"::equals)).hasSize(phones - 1);
    }

    // ---- helpers ----

    private ResultActions checkIn(long eventId, String ticketCode) throws Exception {
        return mvc.perform(post("/api/staff/events/" + eventId + "/check-ins")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"ticketCode\": \"" + ticketCode + "\"}"));
    }

    private String statusOf(String ticketCode) {
        return jdbc.sql("SELECT status FROM registrations WHERE ticket_code = :c")
                .param("c", ticketCode).query(String.class).single();
    }
}
