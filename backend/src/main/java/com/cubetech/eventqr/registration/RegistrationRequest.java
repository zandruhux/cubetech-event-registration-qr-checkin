package com.cubetech.eventqr.registration;

import java.util.Locale;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * What the attendee submits. Surrounding spaces are removed and the email is lower-cased
 * before validation. The patterns also accept an empty value so a blank field only gets
 * the "required" message, not two messages.
 */
public record RegistrationRequest(

        @NotBlank(message = "Full name is required.")
        @Size(max = 100, message = "Full name must be 100 characters or fewer.")
        String fullName,

        @NotBlank(message = "Email is required.")
        @Size(max = 254, message = "Email must be 254 characters or fewer.")
        @Pattern(regexp = "^(|[^@\\s]+@[^@\\s]+\\.[^@\\s]+)$", message = "Enter a valid email address.")
        String email,

        @NotBlank(message = "Mobile number is required.")
        @Pattern(regexp = "^(|09\\d{9})$", message = "Enter an 11-digit mobile number starting with 09.")
        String mobile) {

    public RegistrationRequest {
        fullName = fullName == null ? null : fullName.strip();
        email = email == null ? null : email.strip().toLowerCase(Locale.ROOT);
        mobile = mobile == null ? null : mobile.strip();
    }
}
