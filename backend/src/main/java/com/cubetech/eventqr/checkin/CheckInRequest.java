package com.cubetech.eventqr.checkin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** The ticket code typed in (or read from a QR scanner). */
public record CheckInRequest(

        @NotBlank(message = "Ticket code is required.")
        @Size(max = 50, message = "Invalid ticket")
        String ticketCode) {

    public CheckInRequest {
        ticketCode = ticketCode == null ? null : ticketCode.strip();
    }
}
