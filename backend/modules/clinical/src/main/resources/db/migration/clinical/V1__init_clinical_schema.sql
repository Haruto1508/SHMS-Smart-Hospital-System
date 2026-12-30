-- Clinical Service isolated database schema (clinical_db)
-- Tracks 4 independent completion dimensions on patient_visits.
CREATE TABLE patient_visits (
    id                 UUID PRIMARY KEY,
    patient_id         UUID        NOT NULL,
    appointment_id     UUID UNIQUE,
    source             VARCHAR(30) NOT NULL,
    clinical_status    VARCHAR(40) NOT NULL DEFAULT 'REGISTERED',
    financial_status   VARCHAR(40) NOT NULL DEFAULT 'PENDING',
    pharmacy_status    VARCHAR(40) NOT NULL DEFAULT 'PENDING',
    operational_status VARCHAR(40) NOT NULL DEFAULT 'OPEN',
    version            INT         NOT NULL DEFAULT 0,
    created_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE encounters (
    id               UUID PRIMARY KEY,
    visit_id         UUID        NOT NULL REFERENCES patient_visits (id),
    doctor_id        UUID        NOT NULL,
    department_id    UUID        NOT NULL,
    symptoms         TEXT,
    clinical_note    TEXT,
    prelim_diagnosis TEXT,
    final_diagnosis  TEXT,
    treatment_plan   TEXT,
    status           VARCHAR(40) NOT NULL DEFAULT 'WAITING',
    version          INT         NOT NULL DEFAULT 0,
    started_at       TIMESTAMPTZ,
    completed_at     TIMESTAMPTZ,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE vital_signs (
    id               UUID PRIMARY KEY,
    encounter_id     UUID        NOT NULL REFERENCES encounters (id),
    recorded_by      UUID        NOT NULL,
    height_cm        NUMERIC(5, 2),
    weight_kg        NUMERIC(5, 2),
    temperature_c    NUMERIC(4, 1),
    blood_pressure   VARCHAR(20),
    heart_rate_bpm   INT,
    recorded_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE service_requests (
    id                       UUID PRIMARY KEY,
    encounter_id             UUID        NOT NULL REFERENCES encounters (id),
    visit_id                 UUID        NOT NULL,
    service_id               UUID        NOT NULL,
    department_id            UUID        NOT NULL,
    ordering_doctor_id       UUID        NOT NULL,
    clinical_reason          VARCHAR(400),
    priority                 VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    required_flag            BOOLEAN     NOT NULL DEFAULT TRUE,
    payment_policy           VARCHAR(20) NOT NULL DEFAULT 'PREPAY',
    status                   VARCHAR(30) NOT NULL DEFAULT 'REQUESTED',
    created_at               TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE prescriptions (
    id           UUID PRIMARY KEY,
    encounter_id UUID        NOT NULL REFERENCES encounters (id),
    visit_id     UUID        NOT NULL,
    patient_id   UUID        NOT NULL,
    doctor_id    UUID        NOT NULL,
    status       VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    signed_at    TIMESTAMPTZ,
    notes        VARCHAR(500),
    version      INT         NOT NULL DEFAULT 0,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE prescription_items (
    id              UUID PRIMARY KEY,
    prescription_id UUID         NOT NULL REFERENCES prescriptions (id),
    medication_code VARCHAR(60)  NOT NULL,
    medication_name VARCHAR(200) NOT NULL,
    dosage          VARCHAR(100) NOT NULL,
    frequency       VARCHAR(100) NOT NULL,
    duration_days   INT          NOT NULL CHECK (duration_days > 0),
    quantity        INT          NOT NULL CHECK (quantity > 0),
    instructions    VARCHAR(400)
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
