package com.cubetech.eventqr.registration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@IntegrationTest
class RegistrationControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    TestData data;
    OffsetDateTime now;

    @BeforeEach
    void setUp() {
        data = new TestData(jdbc);
        data.clear();
        now = OffsetDateTime.now(TimeConfig.CEBU);
    }

    @Test
    void registeringSavesAConfirmedTicketAndReturnsTheCode() throws Exception {
        long eventId = data.publishedEvent("Cebu Dev Meetup 2026", now.plusDays(5), 30);

        register(eventId, "Juan Dela Cruz", "Juan@Example.com", "09171234567")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ticketCode").value(org.hamcrest.Matchers.matchesPattern("TKT-[A-Z0-9]{4}-[A-Z0-9]{4}-[A-Z0-9]{4}")))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.fullName").value("Juan Dela Cruz"))
                .andExpect(jsonPath("$.eventTitle").value("Cebu Dev Meetup 2026"))
                .andExpect(jsonPath("$.venue").value("Test Venue"));

        assertThat(count("SELECT COUNT(*) FROM registrations WHERE event_id = " + eventId
                + " AND status = 'CONFIRMED' AND email = 'juan@example.com' AND mobile = '09171234567'"))
                .isEqualTo(1);
    }

    @Test
    void registeringUsesUpASpot() throws Exception {
        long eventId = data.publishedEvent("Meetup", now.plusDays(5), 2);

        register(eventId, "A", "a@example.com", "09171234567").andExpect(status().isCreated());

        mvcGetSpotsLeft(eventId, 1);
    }

    @Test
    void badEmailAndShortMobileBothShowFieldErrors() throws Exception {
        long eventId = data.publishedEvent("Meetup", now.plusDays(5), 30);

        register(eventId, "Juan", "not-an-email", "0917123456")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").value("Enter a valid email address."))
                .andExpect(jsonPath("$.errors.mobile").value("Enter an 11-digit mobile number starting with 09."))
                .andExpect(jsonPath("$.errors.fullName").doesNotExist());

        assertThat(count("SELECT COUNT(*) FROM registrations")).isZero();
    }

    @Test
    void emptyFieldsOnlyGetTheRequiredMessage() throws Exception {
        long eventId = data.publishedEvent("Meetup", now.plusDays(5), 30);

        register(eventId, "   ", "", "")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.fullName").value("Full name is required."))
                .andExpect(jsonPath("$.errors.email").value("Email is required."))
                .andExpect(jsonPath("$.errors.mobile").value("Mobile number is required."));
    }

    @Test
    void mobileMustStartWith09() throws Exception {
        long eventId = data.publishedEvent("Meetup", now.plusDays(5), 30);

        register(eventId, "Juan", "juan@example.com", "08171234567")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.mobile").exists());
    }

    @Test
    void sameEmailCannotRegisterTwiceForTheSameEvent_evenWithDifferentCapitals() throws Exception {
        long eventId = data.publishedEvent("Meetup", now.plusDays(5), 30);
        register(eventId, "Juan", "juan@example.com", "09171234567").andExpect(status().isCreated());

        register(eventId, "Juan Again", "JUAN@example.com", "09171234567")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("This email is already registered for this event."));

        assertThat(count("SELECT COUNT(*) FROM registrations")).isEqualTo(1);
    }

    @Test
    void sameEmailCanRegisterForADifferentEvent() throws Exception {
        long first = data.publishedEvent("First", now.plusDays(5), 30);
        long second = data.publishedEvent("Second", now.plusDays(6), 30);

        register(first, "Juan", "juan@example.com", "09171234567").andExpect(status().isCreated());
        register(second, "Juan", "juan@example.com", "09171234567").andExpect(status().isCreated());
    }

    @Test
    void aCancelledRegistrationDoesNotBlockRegisteringAgain() throws Exception {
        long eventId = data.publishedEvent("Meetup", now.plusDays(5), 30);
        data.registration(eventId, "juan@example.com", "CANCELLED");

        register(eventId, "Juan", "juan@example.com", "09171234567").andExpect(status().isCreated());
    }

    @Test
    void fullEventRejectsRegistration() throws Exception {
        long eventId = data.publishedEvent("Small", now.plusDays(5), 1);
        data.registration(eventId, "CONFIRMED");

        register(eventId, "Juan", "juan@example.com", "09171234567")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("This event is full."));
    }

    @Test
    void waitlistedAndCancelledPeopleDoNotUseUpSpots() throws Exception {
        long eventId = data.publishedEvent("Small", now.plusDays(5), 1);
        data.registration(eventId, "WAITLISTED");
        data.registration(eventId, "CANCELLED");

        register(eventId, "Juan", "juan@example.com", "09171234567").andExpect(status().isCreated());
    }

    @Test
    void endedEventRejectsRegistration() throws Exception {
        long eventId = data.publishedEvent("Last week", now.minusDays(7), 30);

        register(eventId, "Juan", "juan@example.com", "09171234567")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Registration is closed for this event."));
    }

    @Test
    void draftAndMissingEventsAreNotFound() throws Exception {
        long draftId = data.event("Draft", now.plusDays(5), 30, "DRAFT");

        register(draftId, "Juan", "juan@example.com", "09171234567").andExpect(status().isNotFound());
        register(999_999, "Juan", "juan@example.com", "09171234567").andExpect(status().isNotFound());
    }

    @Test
    void whenManyPeopleGoForTheLastSpotAtOnce_onlyOneGetsIt() throws Exception {
        long eventId = data.publishedEvent("One seat", now.plusDays(5), 1);
        int people = 8;

        ExecutorService pool = Executors.newFixedThreadPool(people);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<Integer>> results = new ArrayList<>();
        for (int i = 0; i < people; i++) {
            String email = "person" + i + "@example.com";
            results.add(pool.submit(() -> {
                go.await();
                return register(eventId, "Person", email, "09171234567").andReturn().getResponse().getStatus();
            }));
        }
        go.countDown();

        List<Integer> statuses = new ArrayList<>();
        for (Future<Integer> result : results) {
            statuses.add(result.get());
        }
        pool.shutdown();

        assertThat(statuses.stream().filter(s -> s == 201)).hasSize(1);
        assertThat(statuses.stream().filter(s -> s == 409)).hasSize(people - 1);
        assertThat(count("SELECT COUNT(*) FROM registrations WHERE event_id = " + eventId)).isEqualTo(1);
    }

    @Test
    void whenTheSameEmailIsSubmittedManyTimesAtOnce_onlyOneRegistrationIsSaved() throws Exception {
        long eventId = data.publishedEvent("Plenty of seats", now.plusDays(5), 30);
        int clicks = 6;

        ExecutorService pool = Executors.newFixedThreadPool(clicks);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<Integer>> results = new ArrayList<>();
        for (int i = 0; i < clicks; i++) {
            results.add(pool.submit(() -> {
                go.await();
                return register(eventId, "Juan", "juan@example.com", "09171234567")
                        .andReturn().getResponse().getStatus();
            }));
        }
        go.countDown();

        int created = 0;
        for (Future<Integer> result : results) {
            if (result.get() == 201) {
                created++;
            }
        }
        pool.shutdown();

        assertThat(created).isEqualTo(1);
        assertThat(count("SELECT COUNT(*) FROM registrations WHERE event_id = " + eventId)).isEqualTo(1);
    }

    private ResultActions register(long eventId, String fullName, String email, String mobile) throws Exception {
        String body = """
                {"fullName": "%s", "email": "%s", "mobile": "%s"}""".formatted(fullName, email, mobile);
        return mvc.perform(post("/api/events/{id}/registrations", eventId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private void mvcGetSpotsLeft(long eventId, int expected) throws Exception {
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/events/{id}", eventId))
                .andExpect(jsonPath("$.spotsLeft").value(expected));
    }

    private int count(String sql) {
        return jdbc.sql(sql).query(Integer.class).single();
    }
}
