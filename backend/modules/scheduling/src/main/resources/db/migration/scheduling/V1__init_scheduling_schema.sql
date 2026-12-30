-- Scheduling Service isolated database schema (scheduling_db)
CREATE TABLE working_shifts (
    id            UUID PRIMARY KEY,
    department_id UUID        NOT NULL,
    room_id       UUID        NOT NULL,
    shift_date    DATE        NOT NULL,
    start_time    TIME        NOT NULL,
    end_time      TIME        NOT NULL,
    status        VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    notes         VARCHAR(400),
    version       INT         NOT NULL DEFAULT 0,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CHECK (end_time > start_time)
);

CREATE INDEX idx_shifts_room_date ON working_shifts (room_id, shift_date);
CREATE INDEX idx_shifts_dept_date ON working_shifts (department_id, shift_date);

CREATE TABLE staff_assignments (
    id            UUID PRIMARY KEY,
    shift_id      UUID        NOT NULL REFERENCES working_shifts (id),
    staff_id      UUID        NOT NULL,
    assigned_role VARCHAR(40) NOT NULL,
    status        VARCHAR(30) NOT NULL DEFAULT 'ASSIGNED',
    absence_reason VARCHAR(300),
    created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (shift_id, staff_id)
);

CREATE INDEX idx_assignments_staff ON staff_assignments (staff_id);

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
