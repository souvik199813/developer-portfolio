-- V7: create education tables
-- PostgreSQL; executed by Flyway in a transaction.

CREATE TABLE education (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    profile_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    slug VARCHAR(150) NOT NULL CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),
    qualification VARCHAR(200) NOT NULL CHECK (BTRIM(qualification) <> ''),
    institution VARCHAR(250) NOT NULL CHECK (BTRIM(institution) <> ''),
    specialization VARCHAR(200),
    board_or_university VARCHAR(250),
    start_year SMALLINT CHECK (start_year BETWEEN 1900 AND 2200),
    end_year SMALLINT CHECK (end_year BETWEEN 1900 AND 2200),
    timeline_label VARCHAR(100),
    grade VARCHAR(100),
    location VARCHAR(200),
    description TEXT,
    display_order INTEGER NOT NULL DEFAULT 0 CHECK (display_order >= 0),
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT','PUBLISHED','ARCHIVED')),
    published_at TIMESTAMPTZ,
    CHECK (status <> 'PUBLISHED' OR published_at IS NOT NULL),
    CHECK (published_at IS NULL OR published_at >= created_at),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0 CHECK (version >= 0),
    CHECK (updated_at >= created_at),
    UNIQUE (profile_id, slug),
    CHECK (start_year IS NULL OR end_year IS NULL OR end_year >= start_year)
);
CREATE INDEX idx_education_profile_status_order ON education (profile_id, status, display_order);
