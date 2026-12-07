package com.cubetech.eventqr.checkin;

/** The five things a scan can show. Which colour each one gets is decided on the screen. */
public enum CheckInResult {
    /** Green: a valid ticket, checked in just now. */
    CHECKED_IN("Checked in"),
    /** Yellow: this ticket was already used. */
    ALREADY_CHECKED_IN("Already checked in"),
    /** Red: the person is on the waitlist and has no seat. */
    WAITLISTED("On waitlist — not confirmed"),
    /** Red: the registration was cancelled. */
    CANCELLED("Cancelled"),
    /** Red: no such code, or the code belongs to a different event. */
    INVALID("Invalid ticket");

    private final String message;

    CheckInResult(String message) {
        this.message = message;
    }

    public String message() {
        return message;
    }
}
