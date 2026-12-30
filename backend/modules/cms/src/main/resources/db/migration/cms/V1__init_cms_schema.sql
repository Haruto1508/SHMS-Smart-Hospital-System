-- CMS Service isolated database schema (cms_db)
CREATE TABLE cms_contents (
    id           UUID PRIMARY KEY,
    content_type VARCHAR(30)  NOT NULL,
    slug         VARCHAR(150) NOT NULL UNIQUE,
    title        VARCHAR(250) NOT NULL,
    body         TEXT         NOT NULL,
    published    BOOLEAN      NOT NULL DEFAULT FALSE,
    published_at TIMESTAMPTZ,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);
