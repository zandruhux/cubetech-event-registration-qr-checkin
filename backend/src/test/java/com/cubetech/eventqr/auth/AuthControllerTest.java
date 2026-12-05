package com.cubetech.eventqr.auth;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import com.cubetech.eventqr.support.IntegrationTest;
import com.cubetech.eventqr.support.TestData;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@IntegrationTest
class AuthControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Autowired
    JwtEncoder encoder;

    @BeforeEach
    void setUp() {
        TestData data = new TestData(jdbc);
        data.clear();
        data.staff("staff", "Correct-Horse-9");
    }

    // ---- signing in ----

    @Test
    void correctUsernameAndPasswordGiveATokenAndNeverTheHash() throws Exception {
        login("staff", "Correct-Horse-9")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.username").value("staff"))
                .andExpect(jsonPath("$.fullName").value("Test Staff"))
                .andExpect(jsonPath("$.role").value("STAFF"))
                .andExpect(jsonPath("$.expiresAt").exists())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(content().string(not(containsString("$2"))));
    }

    @Test
    void usernameCapitalsDontMatter() throws Exception {
        login("  STAFF ", "Correct-Horse-9").andExpect(status().isOk());
    }

    @Test
    void wrongPasswordAndUnknownUsernameGiveExactlyTheSameAnswer() throws Exception {
        String wrongPassword = login("staff", "wrong").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Incorrect username or password."))
                .andReturn().getResponse().getContentAsString();
        String unknownUser = login("nobody", "Correct-Horse-9").andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();

        org.assertj.core.api.Assertions.assertThat(unknownUser).isEqualTo(wrongPassword);
    }

    @Test
    void passwordsAreStoredHashedNeverAsPlainText() {
        String stored = jdbc.sql("SELECT password_hash FROM staff_users WHERE username = 'staff'")
                .query(String.class).single();

        assertNotEquals("Correct-Horse-9", stored);
        assertTrue(stored.startsWith("$2"), "expected a bcrypt hash but got: " + stored);
    }

    @Test
    void blankFieldsAreRejectedWithFieldMessages() throws Exception {
        login("", " ")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.username").value("Username is required."))
                .andExpect(jsonPath("$.errors.password").value("Password is required."));
    }

    // ---- staff pages are protected on the server ----

    @Test
    void staffEndpointWithoutATokenIsRefused() throws Exception {
        mvc.perform(get("/api/staff/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Please sign in to continue."));
    }

    @Test
    void refusalsStillCarryCorsHeadersSoTheBrowserCanReadThem() throws Exception {
        // Without these the browser hides the 401 and the app can't send the user back to sign in.
        mvc.perform(get("/api/staff/me").header("Origin", "http://localhost:5173"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
        mvc.perform(get("/api/staff/me").header("Origin", "http://localhost:5173")
                        .header("Authorization", "Bearer not.a.token"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }

    @Test
    void staffEndpointWithAValidTokenShowsWhoIsSignedIn() throws Exception {
        mvc.perform(get("/api/staff/me").header("Authorization", "Bearer " + tokenFromLogin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("staff"))
                .andExpect(jsonPath("$.fullName").value("Test Staff"))
                .andExpect(jsonPath("$.role").value("STAFF"));
    }

    @Test
    void aGarbageTokenIsRefused() throws Exception {
        mvc.perform(get("/api/staff/me").header("Authorization", "Bearer not.a.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void aTokenWithATamperedSignatureIsRefused() throws Exception {
        String token = tokenFromLogin();
        String tampered = token.substring(0, token.length() - 2) + (token.endsWith("AA") ? "BB" : "AA");

        mvc.perform(get("/api/staff/me").header("Authorization", "Bearer " + tampered))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void anExpiredTokenIsRefused() throws Exception {
        String expired = tokenFor("STAFF", Instant.now().minus(2, ChronoUnit.HOURS), Instant.now().minus(1, ChronoUnit.HOURS));

        mvc.perform(get("/api/staff/me").header("Authorization", "Bearer " + expired))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void aValidTokenWithoutAStaffRoleIsForbidden() throws Exception {
        String token = tokenFor("ATTENDEE", Instant.now(), Instant.now().plus(1, ChronoUnit.HOURS));

        mvc.perform(get("/api/staff/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("You are not allowed to do that."));
    }

    @Test
    void thePublicPagesStillWorkWithoutSigningIn() throws Exception {
        mvc.perform(get("/api/events")).andExpect(status().isOk());
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    @Test
    void anythingNotListedAsPublicIsDeniedByDefault() throws Exception {
        mvc.perform(get("/api/something-new")).andExpect(status().isUnauthorized());
        mvc.perform(get("/actuator/env")).andExpect(status().isUnauthorized());
    }

    // ---- helpers ----

    private ResultActions login(String username, String password) throws Exception {
        return mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username": "%s", "password": "%s"}""".formatted(username, password)));
    }

    private String tokenFromLogin() throws Exception {
        String body = login("staff", "Correct-Horse-9").andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    /** A properly signed token, so only the role or the dates are wrong. */
    private String tokenFor(String role, Instant issuedAt, Instant expiresAt) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject("staff").claim("name", "Test Staff").claim("role", role)
                .issuedAt(issuedAt).expiresAt(expiresAt).build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }
}
