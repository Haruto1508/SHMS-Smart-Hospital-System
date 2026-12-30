-- Billing Service isolated database schema (billing_db)
-- All monetary amounts strictly use NUMERIC(19, 4).
CREATE TABLE charge_items (
    id              UUID PRIMARY KEY,
    visit_id        UUID           NOT NULL,
    source_type     VARCHAR(40)    NOT NULL,
    source_id       UUID           NOT NULL,
    idempotency_key VARCHAR(100)   NOT NULL UNIQUE,
    description     VARCHAR(250)   NOT NULL,
    amount          NUMERIC(19, 4) NOT NULL CHECK (amount >= 0),
    currency        VARCHAR(10)    NOT NULL DEFAULT 'VND',
    status          VARCHAR(30)    NOT NULL DEFAULT 'PENDING',
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE TABLE invoices (
    id           UUID PRIMARY KEY,
    invoice_no   VARCHAR(50)    NOT NULL UNIQUE,
    visit_id     UUID           NOT NULL,
    patient_id   UUID           NOT NULL,
    total_amount NUMERIC(19, 4) NOT NULL CHECK (total_amount >= 0),
    paid_amount  NUMERIC(19, 4) NOT NULL DEFAULT 0 CHECK (paid_amount >= 0),
    currency     VARCHAR(10)    NOT NULL DEFAULT 'VND',
    status       VARCHAR(30)    NOT NULL DEFAULT 'UNPAID',
    version      INT            NOT NULL DEFAULT 0,
    created_at   TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE TABLE payments (
    id              UUID PRIMARY KEY,
    invoice_id      UUID           NOT NULL REFERENCES invoices (id),
    idempotency_key VARCHAR(100)   NOT NULL UNIQUE,
    method          VARCHAR(30)    NOT NULL,
    amount          NUMERIC(19, 4) NOT NULL CHECK (amount > 0),
    status          VARCHAR(30)    NOT NULL DEFAULT 'SUCCESS',
    cashier_id      UUID,
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE TABLE refunds (
    id           UUID PRIMARY KEY,
    payment_id   UUID           NOT NULL REFERENCES payments (id),
    amount       NUMERIC(19, 4) NOT NULL CHECK (amount > 0),
    reason       VARCHAR(300)   NOT NULL,
    status       VARCHAR(30)    NOT NULL DEFAULT 'REQUESTED',
    requested_by UUID           NOT NULL,
    approved_by  UUID,
    created_at   TIMESTAMPTZ    NOT NULL DEFAULT NOW()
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
