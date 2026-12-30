-- Diagnostic Service isolated database schema (diagnostic_db)
CREATE TABLE diagnostic_orders (
    id                 UUID PRIMARY KEY,
    service_request_id UUID        NOT NULL UNIQUE,
    visit_id           UUID        NOT NULL,
    patient_id         UUID        NOT NULL,
    order_type         VARCHAR(30) NOT NULL,
    payment_policy     VARCHAR(20) NOT NULL DEFAULT 'PREPAY',
    status             VARCHAR(30) NOT NULL,
    version            INT         NOT NULL DEFAULT 0,
    created_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE specimens (
    id             UUID PRIMARY KEY,
    order_id       UUID         NOT NULL REFERENCES diagnostic_orders (id),
    specimen_code  VARCHAR(60)  NOT NULL UNIQUE,
    specimen_type  VARCHAR(60)  NOT NULL,
    quality_status VARCHAR(30)  NOT NULL DEFAULT 'COLLECTED',
    collected_by   UUID         NOT NULL,
    collected_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE diagnostic_results (
    id                 UUID PRIMARY KEY,
    order_id           UUID         NOT NULL REFERENCES diagnostic_orders (id),
    result_version     INT          NOT NULL DEFAULT 1,
    status             VARCHAR(30)  NOT NULL DEFAULT 'PENDING_VERIFICATION',
    summary            TEXT         NOT NULL,
    object_storage_key VARCHAR(300),
    submitted_by       UUID         NOT NULL,
    verified_by        UUID,
    verified_at        TIMESTAMPTZ,
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    UNIQUE (order_id, result_version)
);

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
