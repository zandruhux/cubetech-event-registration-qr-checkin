package com.cubetech.eventqr.auth;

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
import org.springframework.test.web.servlet.ResultActions;

/** Its own app with 3 sign-in attempts per minute, so the 4th password guess is turned away. */
@SpringBootTest(properties = {"app.demo-data.enabled=false", "app.rate-limit.login-per-minute=3"})
@AutoConfigureMockMvc
@Import(TestDatabaseConfig.class)
class LoginRateLimitTest {

    @Autowired
    MockMvc mvc;

    @Test
    void afterThreeWrongGuessesTheFourthIsTurnedAway() throws Exception {
        for (int attempt = 1; attempt <= 3; attempt++) {
            attempt().andExpect(status().isUnauthorized());
        }

        attempt()
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.detail").value("Too many attempts. Please wait a minute and try again."));
    }

    private ResultActions attempt() throws Exception {
        return mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\": \"staff\", \"password\": \"guess\"}"));
    }
}
