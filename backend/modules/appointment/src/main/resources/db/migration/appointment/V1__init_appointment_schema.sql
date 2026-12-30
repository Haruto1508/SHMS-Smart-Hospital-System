-- Appointment Service isolated database schema (appointment_db)
-- Single authoritative owner of bookable slot capacity to prevent overbooking.
CREATE TABLE appointment_slots (
    id             UUID PRIMARY KEY,
    doctor_id      UUID        NOT NULL,
    department_id  UUID        NOT NULL,
    service_id     UUID        NOT NULL,
    room_id        UUID        NOT NULL,
    start_at       TIMESTAMPTZ NOT NULL,
    end_at         TIMESTAMPTZ NOT NULL,
    total_capacity INT         NOT NULL CHECK (total_capacity > 0),
    booked_count   INT         NOT NULL DEFAULT 0 CHECK (booked_count >= 0),
    held_count     INT         NOT NULL DEFAULT 0 CHECK (held_count >= 0),
    status         VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    version        INT         NOT NULL DEFAULT 0,
    CHECK (booked_count + held_count <= total_capacity),
    CHECK (end_at > start_at)
);

CREATE INDEX idx_slots_dept_start ON appointment_slots (department_id, start_at);

CREATE TABLE slot_holds (
    id              UUID PRIMARY KEY,
    slot_id         UUID         NOT NULL REFERENCES appointment_slots (id),
    patient_id      UUID         NOT NULL,
    idempotency_key VARCHAR(100) NOT NULL UNIQUE,
    expires_at      TIMESTAMPTZ  NOT NULL,
    status          VARCHAR(30)  NOT NULL DEFAULT 'HELD',
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_holds_status_expiry ON slot_holds (status, expires_at);

CREATE TABLE appointments (
    id                  UUID PRIMARY KEY,
    booking_code        VARCHAR(40)  NOT NULL UNIQUE,
    qr_token            VARCHAR(100) NOT NULL UNIQUE,
    slot_id             UUID         NOT NULL REFERENCES appointment_slots (id),
    patient_id          UUID         NOT NULL,
    doctor_id           UUID         NOT NULL,
    department_id       UUID         NOT NULL,
    service_id          UUID         NOT NULL,
    reason_for_visit    VARCHAR(500),
    cancellation_reason VARCHAR(300),
    status              VARCHAR(30)  NOT NULL DEFAULT 'CONFIRMED',
    idempotency_key     VARCHAR(100) NOT NULL UNIQUE,
    version             INT          NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_appointments_patient ON appointments (patient_id);
CREATE INDEX idx_appointments_status ON appointments (status);

CREATE TABLE outbox_events (
    id             UUID PRIMARY KEY,
    aggregate_type VARCHAR(80)  NOT NULL,
    aggregate_id   VARCHAR(80)  NOT NULL,
    event_type     VARCHAR(100) NOT NULL,
    event_version  INT          NOT NULL DEFAULT 1,
    payload        JSONB        NOT NULL,
    correlation_id VARCHAR(100),
    status         VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    published_at   TIMESTAMPTZ
);

CREATE TABLE inbox_events (
    event_id       UUID         NOT NULL,
    consumer_group VARCHAR(100) NOT NULL,
    processed_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    PRIMARY KEY (event_id, consumer_group)
);
