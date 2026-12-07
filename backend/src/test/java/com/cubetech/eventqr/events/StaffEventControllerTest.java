package com.cubetech.eventqr.events;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;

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

@IntegrationTest
class StaffEventControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    String token;

    @BeforeEach
    void setUp() throws Exception {
        TestData data = new TestData(jdbc);
        data.clear();
        data.staff("staff", "Correct-Horse-9");
        OffsetDateTime now = OffsetDateTime.now(TimeConfig.CEBU);
        data.publishedEvent("Happening Today", now.minusHours(1), 30);
        data.publishedEvent("Next Week", now.plusDays(7), 40);
        data.publishedEvent("Last Week", now.minusDays(7), 20);
        data.event("Still A Draft", now.minusHours(1), 10, "DRAFT");

        String login = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"staff\", \"password\": \"Correct-Horse-9\"}"))
                .andReturn().getResponse().getContentAsString();
        token = JsonPath.read(login, "$.token");
    }

    @Test
    void staffSeeEveryPublishedEventAndWhichOneIsToday() throws Exception {
        mvc.perform(get("/api/staff/events").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[?(@.title=='Happening Today')].today").value(true))
                .andExpect(jsonPath("$[?(@.title=='Next Week')].today").value(false))
                .andExpect(jsonPath("$[?(@.title=='Last Week')].today").value(false))
                .andExpect(jsonPath("$[?(@.title=='Still A Draft')]").isEmpty());
    }

    @Test
    void theListIsSoonestFirst() throws Exception {
        mvc.perform(get("/api/staff/events").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$[0].title").value("Last Week"))
                .andExpect(jsonPath("$[2].title").value("Next Week"));
    }

    @Test
    void signedOutVisitorsCannotSeeTheStaffList() throws Exception {
        mvc.perform(get("/api/staff/events")).andExpect(status().isUnauthorized());
    }
}
