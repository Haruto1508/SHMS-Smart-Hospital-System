-- Organization Service isolated database schema (organization_db)
CREATE TABLE hospitals (
    id         UUID PRIMARY KEY,
    code       VARCHAR(40)  NOT NULL UNIQUE,
    name       VARCHAR(200) NOT NULL,
    address    VARCHAR(300),
    phone      VARCHAR(30),
    active     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE specialties (
    id         UUID PRIMARY KEY,
    code       VARCHAR(40)  NOT NULL UNIQUE,
    name       VARCHAR(150) NOT NULL,
    active     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE departments (
    id           UUID PRIMARY KEY,
    hospital_id  UUID         NOT NULL REFERENCES hospitals (id),
    specialty_id UUID         REFERENCES specialties (id),
    code         VARCHAR(40)  NOT NULL UNIQUE,
    name         VARCHAR(150) NOT NULL,
    description  VARCHAR(500),
    active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE rooms (
    id            UUID PRIMARY KEY,
    department_id UUID        NOT NULL REFERENCES departments (id),
    room_number   VARCHAR(40) NOT NULL UNIQUE,
    room_type     VARCHAR(40) NOT NULL,
    floor         VARCHAR(20),
    status        VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
    created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE staff_profiles (
    id               UUID PRIMARY KEY,
    keycloak_user_id VARCHAR(100) UNIQUE,
    department_id    UUID         NOT NULL REFERENCES departments (id),
    specialty_id     UUID         REFERENCES specialties (id),
    staff_code       VARCHAR(40)  NOT NULL UNIQUE,
    full_name        VARCHAR(150) NOT NULL,
    position         VARCHAR(60)  NOT NULL,
    license_number   VARCHAR(80),
    active           BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE service_catalog (
    id               UUID PRIMARY KEY,
    department_id    UUID           NOT NULL REFERENCES departments (id),
    service_code     VARCHAR(40)    NOT NULL UNIQUE,
    name             VARCHAR(200)   NOT NULL,
    base_price       NUMERIC(19, 4) NOT NULL CHECK (base_price >= 0),
    currency         VARCHAR(10)    NOT NULL DEFAULT 'VND',
    payment_policy   VARCHAR(20)    NOT NULL DEFAULT 'PREPAY',
    duration_minutes INT            NOT NULL DEFAULT 15 CHECK (duration_minutes > 0),
    active           BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE TABLE business_policies (
    id             UUID PRIMARY KEY,
    policy_key     VARCHAR(120) NOT NULL,
    scope_type     VARCHAR(30)  NOT NULL DEFAULT 'HOSPITAL',
    scope_id       UUID,
    policy_value   VARCHAR(120) NOT NULL,
    policy_version INT          NOT NULL DEFAULT 1,
    effective_date DATE         NOT NULL,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    UNIQUE (policy_key, scope_type, scope_id, policy_version)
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
