package com.cubetech.eventqr.events;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Optional;

import com.cubetech.eventqr.shared.error.ApiException;
import com.cubetech.eventqr.shared.time.TimeConfig;
import org.junit.jupiter.api.Test;

/** The event rules, tested without a database and with a fixed "now". */
class EventServiceTest {

    static final OffsetDateTime NOW = OffsetDateTime.parse("2026-12-10T10:00:00+08:00");

    EventRepository repository = mock(EventRepository.class);
    EventService service = new EventService(repository, Clock.fixed(NOW.toInstant(), TimeConfig.CEBU));

    @Test
    void spotsLeftIsCapacityMinusSpotsTaken() {
        when(repository.findPublishedById(1)).thenReturn(Optional.of(event(NOW.plusDays(1), 30, 12)));

        EventResponse response = service.getEvent(1);

        assertThat(response.spotsLeft()).isEqualTo(18);
        assertThat(response.full()).isFalse();
        assertThat(response.canRegister()).isTrue();
    }

    @Test
    void fullEventCannotBeRegisteredFor() {
        when(repository.findPublishedById(1)).thenReturn(Optional.of(event(NOW.plusDays(1), 30, 30)));

        EventResponse response = service.getEvent(1);

        assertThat(response.spotsLeft()).isZero();
        assertThat(response.full()).isTrue();
        assertThat(response.canRegister()).isFalse();
    }

    @Test
    void eventThatHasEndedCannotBeRegisteredFor() {
        when(repository.findPublishedById(1)).thenReturn(Optional.of(event(NOW.minusHours(4), 30, 0)));

        EventResponse response = service.getEvent(1);

        assertThat(response.ended()).isTrue();
        assertThat(response.canRegister()).isFalse();
    }

    @Test
    void missingEventIsNotFound() {
        when(repository.findPublishedById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getEvent(99))
                .isInstanceOf(ApiException.class)
                .hasMessage("Event not found.");
    }

    /** A 3-hour event. */
    private static Event event(OffsetDateTime startsAt, int capacity, int spotsTaken) {
        return new Event(1, "Meetup", "About", "Venue", startsAt, startsAt.plusHours(3),
                capacity, "PUBLISHED", spotsTaken);
    }
}
