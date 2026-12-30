-- Workflow Service isolated database schema (workflow_db)
CREATE TABLE workflow_instances (
    id                 UUID PRIMARY KEY,
    visit_id           UUID         NOT NULL UNIQUE,
    patient_id         UUID         NOT NULL,
    definition_code    VARCHAR(80)  NOT NULL,
    definition_version INT          NOT NULL DEFAULT 1,
    status             VARCHAR(30)  NOT NULL DEFAULT 'RUNNING',
    correlation_id     VARCHAR(100),
    started_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    completed_at       TIMESTAMPTZ
);

CREATE TABLE workflow_tasks (
    id                UUID PRIMARY KEY,
    instance_id       UUID        NOT NULL REFERENCES workflow_instances (id),
    task_type         VARCHAR(60) NOT NULL,
    department_id     UUID,
    room_id           UUID,
    assigned_staff_id UUID,
    required_flag     BOOLEAN     NOT NULL DEFAULT TRUE,
    priority          INT         NOT NULL DEFAULT 0,
    status            VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    retry_count       INT         NOT NULL DEFAULT 0,
    skip_reason       VARCHAR(400),
    approved_by       UUID,
    version           INT         NOT NULL DEFAULT 0,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    completed_at      TIMESTAMPTZ
);

CREATE INDEX idx_wf_tasks_instance ON workflow_tasks (instance_id);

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
