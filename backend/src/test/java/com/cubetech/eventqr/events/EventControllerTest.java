package com.cubetech.eventqr.events;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;

import com.cubetech.eventqr.shared.time.TimeConfig;
import com.cubetech.eventqr.support.IntegrationTest;
import com.cubetech.eventqr.support.TestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

@IntegrationTest
class EventControllerTest {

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
    void listCountsOnlyConfirmedAndCheckedInTowardCapacity() throws Exception {
        long id = data.publishedEvent("Meetup", now.plusDays(3), 10);
        data.registration(id, "CONFIRMED");
        data.registration(id, "CONFIRMED");
        data.registration(id, "CHECKED_IN");
        data.registration(id, "WAITLISTED");
        data.registration(id, "CANCELLED");

        mvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Meetup"))
                .andExpect(jsonPath("$[0].venue").value("Test Venue"))
                .andExpect(jsonPath("$[0].capacity").value(10))
                .andExpect(jsonPath("$[0].spotsLeft").value(7))
                .andExpect(jsonPath("$[0].full").value(false))
                .andExpect(jsonPath("$[0].canRegister").value(true))
                .andExpect(jsonPath("$[0].startsAt").value(endsWith("+08:00")));
    }

    @Test
    void listShowsOnlyPublishedEventsThatHaveNotEnded_soonestFirst() throws Exception {
        data.publishedEvent("Later", now.plusDays(10), 30);
        data.publishedEvent("Sooner", now.plusDays(2), 30);
        data.publishedEvent("Happening now", now.minusHours(1), 30);
        data.publishedEvent("Ended yesterday", now.minusDays(1), 30);
        data.event("Draft", now.plusDays(5), 30, "DRAFT");
        data.event("Closed", now.plusDays(5), 30, "CLOSED");

        mvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].title").value("Happening now"))
                .andExpect(jsonPath("$[1].title").value("Sooner"))
                .andExpect(jsonPath("$[2].title").value("Later"));
    }

    @Test
    void fullEventCannotBeRegisteredFor() throws Exception {
        long id = data.publishedEvent("Small workshop", now.plusDays(3), 2);
        data.registration(id, "CONFIRMED");
        data.registration(id, "CHECKED_IN");

        mvc.perform(get("/api/events/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.spotsLeft").value(0))
                .andExpect(jsonPath("$.full").value(true))
                .andExpect(jsonPath("$.canRegister").value(false));
    }

    @Test
    void detailsIncludeTheDescription() throws Exception {
        long id = data.publishedEvent("Meetup", now.plusDays(3), 30);

        mvc.perform(get("/api/events/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("About Meetup"))
                .andExpect(jsonPath("$.ended").value(false))
                .andExpect(jsonPath("$.canRegister").value(true));
    }

    @Test
    void endedEventIsMarkedEnded() throws Exception {
        long id = data.publishedEvent("Last week", now.minusDays(7), 30);

        mvc.perform(get("/api/events/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ended").value(true))
                .andExpect(jsonPath("$.canRegister").value(false));
    }

    @Test
    void draftAndMissingEventsAreNotFound() throws Exception {
        long draftId = data.event("Draft", now.plusDays(3), 30, "DRAFT");

        mvc.perform(get("/api/events/{id}", draftId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Event not found."));

        mvc.perform(get("/api/events/{id}", 999_999))
                .andExpect(status().isNotFound());
    }
}
