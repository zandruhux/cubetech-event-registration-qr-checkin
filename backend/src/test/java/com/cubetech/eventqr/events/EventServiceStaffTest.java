package com.cubetech.eventqr.events;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

/** What "today" means for check-in, tested without a database. The clock is fixed at Dec 19, 11:30 PM in Cebu. */
class EventServiceStaffTest {

    static final ZoneId CEBU = ZoneId.of("Asia/Manila");
    Clock clock = Clock.fixed(Instant.parse("2026-12-19T15:30:00Z"), CEBU); // 11:30 PM Dec 19 in Cebu
    EventRepository repository = mock(EventRepository.class);
    EventService service = new EventService(repository, clock);

    @Test
    void anEventToday_isToday() {
        assertThat(isToday("2026-12-19T13:00:00+08:00", "2026-12-19T17:00:00+08:00")).isTrue();
    }

    @Test
    void anEventThatRunsPastMidnightIsStillToday_beforeAndAfterMidnight() {
        assertThat(isToday("2026-12-19T20:00:00+08:00", "2026-12-20T02:00:00+08:00")).isTrue();
        assertThat(isToday("2026-12-18T20:00:00+08:00", "2026-12-20T02:00:00+08:00")).isTrue();
    }

    @Test
    void anEventThatEndedExactlyAtMidnightLastNightIsNotToday() {
        assertThat(isToday("2026-12-18T20:00:00+08:00", "2026-12-19T00:00:00+08:00")).isFalse();
    }

    @Test
    void tomorrowAndYesterdayAreNotToday() {
        assertThat(isToday("2026-12-20T09:00:00+08:00", "2026-12-20T12:00:00+08:00")).isFalse();
        assertThat(isToday("2026-12-18T09:00:00+08:00", "2026-12-18T12:00:00+08:00")).isFalse();
    }

    private boolean isToday(String startsAt, String endsAt) {
        Event event = new Event(1, "E", "d", "v", OffsetDateTime.parse(startsAt), OffsetDateTime.parse(endsAt), 30, "PUBLISHED", 0);
        when(repository.findAllPublished()).thenReturn(List.of(event));
        when(repository.findPublishedById(1)).thenReturn(Optional.of(event));
        return service.listForStaff().get(0).today() && service.getStaffEvent(1).today();
    }
}
