package com.cubetech.eventqr.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** What the sign-in form sends. The password is never trimmed or changed. */
public record LoginRequest(

        @NotBlank(message = "Username is required.")
        @Size(max = 50, message = "Incorrect username or password.")
        String username,

        @NotBlank(message = "Password is required.")
        @Size(max = 72, message = "Incorrect username or password.")
        String password) {

    public LoginRequest {
        username = username == null ? null : username.strip();
    }
}
