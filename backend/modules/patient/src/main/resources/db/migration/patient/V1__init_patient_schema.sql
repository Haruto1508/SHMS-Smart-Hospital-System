-- Patient Service isolated database schema (patient_db)
CREATE TABLE patients (
    id                UUID PRIMARY KEY,
    mrn               VARCHAR(40)  NOT NULL UNIQUE,
    keycloak_user_id  VARCHAR(100) UNIQUE,
    full_name         VARCHAR(150) NOT NULL,
    date_of_birth     DATE         NOT NULL,
    gender            VARCHAR(20)  NOT NULL,
    phone             VARCHAR(30),
    email             VARCHAR(150),
    address           VARCHAR(300),
    emergency_contact_name  VARCHAR(150),
    emergency_contact_phone VARCHAR(30),
    identity_verified BOOLEAN      NOT NULL DEFAULT FALSE,
    status            VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',
    version           INT          NOT NULL DEFAULT 0,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_patients_phone ON patients (phone);
CREATE INDEX idx_patients_full_name_dob ON patients (LOWER(full_name), date_of_birth);

CREATE TABLE patient_identifiers (
    id               UUID PRIMARY KEY,
    patient_id       UUID        NOT NULL REFERENCES patients (id),
    identifier_type  VARCHAR(40) NOT NULL,
    identifier_value VARCHAR(100) NOT NULL,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (identifier_type, identifier_value)
);

CREATE TABLE patient_guardians (
    id                  UUID PRIMARY KEY,
    patient_id          UUID        NOT NULL REFERENCES patients (id),
    guardian_patient_id UUID        NOT NULL REFERENCES patients (id),
    relationship        VARCHAR(40) NOT NULL,
    access_scope        VARCHAR(40) NOT NULL DEFAULT 'READ_RECORD',
    valid_until         DATE,
    active              BOOLEAN     NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CHECK (patient_id <> guardian_patient_id)
);

CREATE INDEX idx_patient_guardians_patient ON patient_guardians (patient_id);

-- Transactional Outbox for reliable Kafka event publishing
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

CREATE INDEX idx_patient_outbox_status ON outbox_events (status, created_at);

-- Transactional Inbox for idempotent event consumption
CREATE TABLE inbox_events (
    event_id       UUID         NOT NULL,
    consumer_group VARCHAR(100) NOT NULL,
    processed_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    PRIMARY KEY (event_id, consumer_group)
);
