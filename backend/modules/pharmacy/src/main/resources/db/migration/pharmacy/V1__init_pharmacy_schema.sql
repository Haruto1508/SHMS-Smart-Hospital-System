-- Pharmacy Service isolated database schema (pharmacy_db)
-- Enforces non-negative stock invariants at the database level.
CREATE TABLE medications (
    id         UUID PRIMARY KEY,
    code       VARCHAR(60)  NOT NULL UNIQUE,
    name       VARCHAR(200) NOT NULL,
    unit       VARCHAR(40)  NOT NULL,
    active     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE medication_batches (
    id            UUID PRIMARY KEY,
    medication_id UUID        NOT NULL REFERENCES medications (id),
    batch_number  VARCHAR(80) NOT NULL,
    expiry_date   DATE        NOT NULL,
    recalled      BOOLEAN     NOT NULL DEFAULT FALSE,
    on_hand_qty   INT         NOT NULL CHECK (on_hand_qty >= 0),
    reserved_qty  INT         NOT NULL DEFAULT 0 CHECK (reserved_qty >= 0),
    version       INT         NOT NULL DEFAULT 0,
    CHECK (reserved_qty <= on_hand_qty),
    UNIQUE (medication_id, batch_number)
);

CREATE TABLE stock_reservations (
    id              UUID PRIMARY KEY,
    batch_id        UUID        NOT NULL REFERENCES medication_batches (id),
    prescription_id UUID        NOT NULL,
    qty             INT         NOT NULL CHECK (qty > 0),
    status          VARCHAR(30) NOT NULL DEFAULT 'RESERVED',
    expires_at      TIMESTAMPTZ NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE dispense_records (
    id              UUID PRIMARY KEY,
    prescription_id UUID         NOT NULL,
    idempotency_key VARCHAR(100) NOT NULL UNIQUE,
    pharmacist_id   UUID         NOT NULL,
    status          VARCHAR(30)  NOT NULL DEFAULT 'DISPENSED',
    dispensed_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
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
