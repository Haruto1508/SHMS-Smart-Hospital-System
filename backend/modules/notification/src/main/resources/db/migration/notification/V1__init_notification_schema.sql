-- Notification Service isolated database schema (notification_db)
CREATE TABLE notifications (
    id         UUID PRIMARY KEY,
    user_id    UUID         NOT NULL,
    channel    VARCHAR(30)  NOT NULL,
    title_key  VARCHAR(120) NOT NULL,
    body_key   VARCHAR(120) NOT NULL,
    status     VARCHAR(30)  NOT NULL DEFAULT 'SENT',
    read_at    TIMESTAMPTZ,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE medication_reminders (
    id              UUID PRIMARY KEY,
    patient_id      UUID         NOT NULL,
    prescription_id UUID         NOT NULL,
    medication_name VARCHAR(200) NOT NULL,
    scheduled_at    TIMESTAMPTZ  NOT NULL,
    taken_at        TIMESTAMPTZ,
    status          VARCHAR(30)  NOT NULL DEFAULT 'SCHEDULED',
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE inbox_events (
    event_id       UUID         NOT NULL,
    consumer_group VARCHAR(100) NOT NULL,
    processed_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    PRIMARY KEY (event_id, consumer_group)
);
