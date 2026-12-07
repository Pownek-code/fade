-- Never edit this file once it is merged: Flyway stores its checksum in
-- flyway_schema_history and refuses to start if it changes. Add V2__… instead.
CREATE TABLE waitlist_entry (
    id          BIGSERIAL PRIMARY KEY,
    email       TEXT        NOT NULL UNIQUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
