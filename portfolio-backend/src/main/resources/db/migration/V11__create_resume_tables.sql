-- V11: create resume tables
-- PostgreSQL; executed by Flyway in a transaction.

CREATE TABLE resumes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    profile_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    title VARCHAR(200) NOT NULL CHECK (BTRIM(title) <> ''),
    version_label VARCHAR(100) NOT NULL CHECK (BTRIM(version_label) <> ''),
    document_id UUID NOT NULL REFERENCES media_assets(id) ON DELETE RESTRICT,
    is_current BOOLEAN NOT NULL DEFAULT FALSE,
    description TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT','PUBLISHED','ARCHIVED')),
    published_at TIMESTAMPTZ,
    CHECK (status <> 'PUBLISHED' OR published_at IS NOT NULL),
    CHECK (published_at IS NULL OR published_at >= created_at),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0 CHECK (version >= 0),
    CHECK (updated_at >= created_at),
    UNIQUE (profile_id, version_label),
    CHECK (NOT is_current OR status = 'PUBLISHED')
);
CREATE UNIQUE INDEX uq_resumes_current ON resumes(profile_id) WHERE is_current;
CREATE INDEX idx_resumes_document ON resumes (document_id);
CREATE INDEX idx_resumes_profile_status ON resumes (profile_id, status);
