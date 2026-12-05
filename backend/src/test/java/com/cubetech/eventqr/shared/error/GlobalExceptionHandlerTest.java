package com.cubetech.eventqr.shared.error;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cubetech.eventqr.shared.time.TimeConfig;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

// This test is about the error format, not security, so the security filters are switched off.
@WebMvcTest(controllers = GlobalExceptionHandlerTest.SampleController.class)
@AutoConfigureMockMvc(addFilters = false)
// TimeConfig supplies the Clock that the rate-limit config (picked up by the web slice) needs.
@Import({GlobalExceptionHandlerTest.SampleController.class, TimeConfig.class})
class GlobalExceptionHandlerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void apiExceptionKeepsItsStatusAndMessage() throws Exception {
        mvc.perform(get("/test/conflict"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Already registered."));
    }

    @Test
    void unexpectedErrorHidesInternalDetails() throws Exception {
        mvc.perform(get("/test/crash"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Something went wrong. Please try again."));
    }

    @Test
    void validationErrorsAreListedPerField() throws Exception {
        mvc.perform(post("/test/form")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("Name is required."))
                .andExpect(jsonPath("$.errors.email").value("Enter a valid email."));
    }

    record SampleForm(
            @NotBlank(message = "Name is required.") String name,
            @Email(message = "Enter a valid email.") String email) {
    }

    @RestController
    static class SampleController {

        @GetMapping("/test/conflict")
        void conflict() {
            throw ApiException.conflict("Already registered.");
        }

        @GetMapping("/test/crash")
        void crash() {
            throw new IllegalStateException("database password is hunter2");
        }

        @PostMapping("/test/form")
        void form(@Valid @RequestBody SampleForm form) {
        }
    }
}
