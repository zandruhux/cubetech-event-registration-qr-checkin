-- People who run the event: they sign in with a username and password.
-- Only a bcrypt hash of the password is stored, never the password itself.
CREATE TABLE staff_users (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'STAFF',
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),

    CONSTRAINT staff_users_role_valid CHECK (role IN ('STAFF', 'ADMIN'))
);

-- Usernames are not case-sensitive: "Staff" and "staff" are the same person.
CREATE UNIQUE INDEX staff_users_username_unique ON staff_users (lower(username));

-- Now that staff exist, a check-in can point at who did it.
ALTER TABLE registrations
    ADD CONSTRAINT registrations_checked_in_by_fk FOREIGN KEY (checked_in_by) REFERENCES staff_users (id);
