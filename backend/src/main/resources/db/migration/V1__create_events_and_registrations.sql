-- Events that attendees can register for. All times are stored as timestamptz (an exact instant)
-- and shown in Cebu time (Asia/Manila) by the app.
CREATE TABLE events (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title       VARCHAR(150) NOT NULL,
    description TEXT         NOT NULL,
    venue       VARCHAR(200) NOT NULL,
    starts_at   TIMESTAMPTZ  NOT NULL,
    ends_at     TIMESTAMPTZ  NOT NULL,
    capacity    INTEGER      NOT NULL,
    status      VARCHAR(20)  NOT NULL DEFAULT 'DRAFT',
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),

    CONSTRAINT events_capacity_positive CHECK (capacity >= 1),
    CONSTRAINT events_end_after_start   CHECK (ends_at > starts_at),
    CONSTRAINT events_status_valid      CHECK (status IN ('DRAFT', 'PUBLISHED', 'CLOSED'))
);

-- One row per attendee per event. Only CONFIRMED and CHECKED_IN count toward capacity.
CREATE TABLE registrations (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    event_id      BIGINT       NOT NULL REFERENCES events (id),
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(254) NOT NULL,
    mobile        VARCHAR(11)  NOT NULL,
    ticket_code   VARCHAR(30)  NOT NULL,
    status        VARCHAR(20)  NOT NULL,
    registered_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    checked_in_at TIMESTAMPTZ,
    checked_in_by BIGINT, -- staff user who checked them in (foreign key added with the staff table)

    CONSTRAINT registrations_ticket_code_unique UNIQUE (ticket_code),
    CONSTRAINT registrations_status_valid CHECK (status IN ('CONFIRMED', 'CHECKED_IN', 'WAITLISTED', 'CANCELLED'))
);

-- The database itself blocks a second active registration for the same email and event.
-- Cancelled registrations are left out, so a cancelled attendee can register again.
CREATE UNIQUE INDEX registrations_one_active_per_email
    ON registrations (event_id, lower(email))
    WHERE status <> 'CANCELLED';

CREATE INDEX registrations_event_status ON registrations (event_id, status);
