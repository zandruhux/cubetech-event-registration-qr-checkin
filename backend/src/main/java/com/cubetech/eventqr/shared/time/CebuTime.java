package com.cubetech.eventqr.shared.time;

import java.time.OffsetDateTime;

/** Converts database times (exact instants) to Cebu time (+08:00) for the API. */
public final class CebuTime {

    private CebuTime() {
    }

    /** Returns null for null, so optional columns such as checked_in_at can use it too. */
    public static OffsetDateTime toCebu(OffsetDateTime time) {
        return time == null ? null : time.atZoneSameInstant(TimeConfig.CEBU).toOffsetDateTime();
    }
}
