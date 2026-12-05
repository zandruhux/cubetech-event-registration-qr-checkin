package com.cubetech.eventqr.tickets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cubetech.eventqr.support.TestDatabaseConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Its own app with a limit of 3 lookups per minute, so the 4th one is turned away. */
@SpringBootTest(properties = {"app.demo-data.enabled=false", "app.rate-limit.lookup-per-minute=3",
        "app.cors.allowed-origins=https://frontend.example"})
@AutoConfigureMockMvc
@Import(TestDatabaseConfig.class)
class TicketLookupRateLimitTest {

    @Autowired
    MockMvc mvc;

    @Test
    void afterThreeAttemptsTheFourthIsTurnedAway() throws Exception {
        for (int attempt = 1; attempt <= 3; attempt++) {
            lookup().andExpect(status().isNotFound());
        }

        lookup()
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.detail").value("Too many attempts. Please wait a minute and try again."));
    }

    @Test
    void browserPreChecksDoNotCountAsAttempts() throws Exception {
        for (int i = 0; i < 10; i++) {
            mvc.perform(options("/api/tickets/lookup")
                            .header("Origin", "https://frontend.example")
                            .header("Access-Control-Request-Method", "POST"))
                    .andExpect(status().isOk());
        }
    }

    private org.springframework.test.web.servlet.ResultActions lookup() throws Exception {
        return mvc.perform(post("/api/tickets/lookup")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"ticketCode\": \"TKT-AAAA-BBBB-CCCC\", \"contact\": \"a@example.com\"}"));
    }
}
