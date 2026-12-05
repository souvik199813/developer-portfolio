-- V8: create certification tables
-- PostgreSQL; executed by Flyway in a transaction.

CREATE TABLE certifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    profile_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    slug VARCHAR(150) NOT NULL CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),
    title VARCHAR(250) NOT NULL CHECK (BTRIM(title) <> ''),
    issuer VARCHAR(200) NOT NULL CHECK (BTRIM(issuer) <> ''),
    issued_on DATE,
    expires_on DATE,
    completion_label VARCHAR(100),
    credential_id VARCHAR(200),
    verification_url VARCHAR(2048) CHECK (verification_url IS NULL OR verification_url ~ '^https://[^[:space:]]+$'),
    image_id UUID REFERENCES media_assets(id) ON DELETE SET NULL,
    document_id UUID REFERENCES media_assets(id) ON DELETE SET NULL,
    featured BOOLEAN NOT NULL DEFAULT FALSE,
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
    CHECK (issued_on IS NULL OR expires_on IS NULL OR expires_on >= issued_on)
);
CREATE INDEX idx_certifications_profile_status_order ON certifications (profile_id, status, display_order);
CREATE INDEX idx_certifications_image ON certifications (image_id);
CREATE INDEX idx_certifications_document ON certifications (document_id);
