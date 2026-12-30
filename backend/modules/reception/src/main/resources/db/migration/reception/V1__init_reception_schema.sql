-- Reception and Queue Service isolated database schema (reception_db)
CREATE TABLE check_in_records (
    id              UUID PRIMARY KEY,
    appointment_id  UUID UNIQUE,
    patient_id      UUID         NOT NULL,
    department_id   UUID         NOT NULL,
    room_id         UUID         NOT NULL,
    source          VARCHAR(30)  NOT NULL,
    idempotency_key VARCHAR(100) NOT NULL UNIQUE,
    receptionist_id UUID,
    checked_in_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE queue_tickets (
    id                UUID PRIMARY KEY,
    check_in_id       UUID        NOT NULL REFERENCES check_in_records (id),
    patient_visit_id  UUID,
    workflow_task_id  UUID,
    department_id     UUID        NOT NULL,
    room_id           UUID        NOT NULL,
    queue_number      VARCHAR(20) NOT NULL,
    priority          INT         NOT NULL DEFAULT 0,
    status            VARCHAR(30) NOT NULL DEFAULT 'WAITING',
    missed_count      INT         NOT NULL DEFAULT 0,
    requeue_reason    VARCHAR(300),
    assigned_staff_id UUID,
    version           INT         NOT NULL DEFAULT 0,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    called_at         TIMESTAMPTZ,
    started_at        TIMESTAMPTZ,
    completed_at      TIMESTAMPTZ
);

CREATE INDEX idx_queue_dept_status ON queue_tickets (department_id, status, priority DESC, created_at ASC);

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
