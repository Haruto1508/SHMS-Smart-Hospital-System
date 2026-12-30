-- Reporting Service isolated read-model database schema (reporting_db)
-- Populated asynchronously from Kafka domain events (never queries other services' databases).
CREATE TABLE daily_operational_stats (
    stat_date            DATE PRIMARY KEY,
    appointments_booked  INT NOT NULL DEFAULT 0,
    walk_ins_registered  INT NOT NULL DEFAULT 0,
    visits_completed     INT NOT NULL DEFAULT 0,
    no_shows             INT NOT NULL DEFAULT 0,
    updated_at           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE daily_financial_stats (
    stat_date      DATE PRIMARY KEY,
    total_invoiced NUMERIC(19, 4) NOT NULL DEFAULT 0,
    total_paid     NUMERIC(19, 4) NOT NULL DEFAULT 0,
    total_refunded NUMERIC(19, 4) NOT NULL DEFAULT 0,
    currency       VARCHAR(10)    NOT NULL DEFAULT 'VND',
    updated_at     TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE TABLE inbox_events (
    event_id       UUID         NOT NULL,
    consumer_group VARCHAR(100) NOT NULL,
    processed_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    PRIMARY KEY (event_id, consumer_group)
);
