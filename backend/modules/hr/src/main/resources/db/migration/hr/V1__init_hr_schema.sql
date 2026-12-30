-- HR Service isolated database schema (hr_db)
CREATE TABLE leave_requests (
    id          UUID PRIMARY KEY,
    staff_id    UUID        NOT NULL,
    start_date  DATE        NOT NULL,
    end_date    DATE        NOT NULL,
    reason      VARCHAR(400),
    status      VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    approved_by UUID,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CHECK (end_date >= start_date)
);

CREATE TABLE payrolls (
    id           UUID PRIMARY KEY,
    period_code  VARCHAR(20)    NOT NULL UNIQUE,
    total_amount NUMERIC(19, 4) NOT NULL DEFAULT 0 CHECK (total_amount >= 0),
    currency     VARCHAR(10)    NOT NULL DEFAULT 'VND',
    status       VARCHAR(30)    NOT NULL DEFAULT 'DRAFT',
    approved_by  UUID,
    created_at   TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE TABLE inbox_events (
    event_id       UUID         NOT NULL,
    consumer_group VARCHAR(100) NOT NULL,
    processed_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    PRIMARY KEY (event_id, consumer_group)
);
