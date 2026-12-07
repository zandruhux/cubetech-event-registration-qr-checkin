package com.cubetech.eventqr.checkin;

import java.time.OffsetDateTime;

/**
 * What the check-in screen shows. {@code fullName} is left out for an invalid ticket, and
 * {@code checkedInAt} is only set when the ticket has been checked in (now, or earlier).
 */
public record CheckInResponse(CheckInResult result, String message, String fullName, OffsetDateTime checkedInAt) {

    public static CheckInResponse of(CheckInResult result, String fullName, OffsetDateTime checkedInAt) {
        return new CheckInResponse(result, result.message(), fullName, checkedInAt);
    }

    public static CheckInResponse invalid() {
        return of(CheckInResult.INVALID, null, null);
    }
}
