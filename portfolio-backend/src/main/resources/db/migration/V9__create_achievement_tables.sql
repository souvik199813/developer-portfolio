-- V9: create achievement tables
-- PostgreSQL; executed by Flyway in a transaction.

CREATE TABLE achievements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    profile_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    slug VARCHAR(150) NOT NULL CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),
    title VARCHAR(250) NOT NULL CHECK (BTRIM(title) <> ''),
    organization VARCHAR(200),
    achieved_on DATE,
    description TEXT,
    category VARCHAR(30) CHECK (category IN ('PROFESSIONAL','ACADEMIC','TECHNICAL','OTHER')),
    attachment_id UUID REFERENCES media_assets(id) ON DELETE SET NULL,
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
    UNIQUE (profile_id, slug)
);
CREATE INDEX idx_achievements_profile_status_order ON achievements (profile_id, status, display_order);
CREATE INDEX idx_achievements_attachment ON achievements (attachment_id);
