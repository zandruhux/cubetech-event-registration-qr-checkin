package com.cubetech.eventqr.checkin;

import java.time.OffsetDateTime;

import com.cubetech.eventqr.registration.RegistrationStatus;

/** A ticket as the check-in sees it: who it is for, where it stands, and when it was checked in. */
public record CheckInTicket(String fullName, RegistrationStatus status, OffsetDateTime checkedInAt) {
}
