-- V5: create experience tables
-- PostgreSQL; executed by Flyway in a transaction.

CREATE TABLE experiences (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    profile_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    slug VARCHAR(150) NOT NULL CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),
    company_name VARCHAR(200) NOT NULL CHECK (BTRIM(company_name) <> ''),
    job_title VARCHAR(200) NOT NULL CHECK (BTRIM(job_title) <> ''),
    company_logo_id UUID REFERENCES media_assets(id) ON DELETE SET NULL,
    employment_type VARCHAR(30) CHECK (employment_type IN ('FULL_TIME','PART_TIME','INTERNSHIP','CONTRACT','FREELANCE','OTHER')),
    location VARCHAR(200),
    start_date DATE,
    end_date DATE,
    is_current BOOLEAN NOT NULL DEFAULT FALSE,
    timeline_label VARCHAR(100),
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
    CHECK (start_date IS NULL OR end_date IS NULL OR end_date >= start_date),
    CHECK (NOT is_current OR end_date IS NULL)
);
CREATE INDEX idx_experiences_profile_status_order ON experiences (profile_id, status, display_order);
CREATE INDEX idx_experiences_company_logo ON experiences (company_logo_id);
CREATE TABLE experience_responsibilities (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    experience_id UUID NOT NULL REFERENCES experiences(id) ON DELETE CASCADE,
    responsibility TEXT NOT NULL CHECK (BTRIM(responsibility) <> ''),
    display_order INTEGER NOT NULL DEFAULT 0 CHECK (display_order >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0 CHECK (version >= 0),
    CHECK (updated_at >= created_at)
);
CREATE INDEX idx_experience_responsibilities_parent_order ON experience_responsibilities (experience_id, display_order);
CREATE TABLE experience_technologies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    experience_id UUID NOT NULL REFERENCES experiences(id) ON DELETE CASCADE,
    technology_name VARCHAR(150) NOT NULL CHECK (BTRIM(technology_name) <> ''),
    display_order INTEGER NOT NULL DEFAULT 0 CHECK (display_order >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0 CHECK (version >= 0),
    CHECK (updated_at >= created_at)
);
CREATE INDEX idx_experience_technologies_parent_order ON experience_technologies (experience_id, display_order);
CREATE UNIQUE INDEX uq_experience_technology_ci ON experience_technologies (experience_id, LOWER(BTRIM(technology_name)));
CREATE TABLE experience_achievements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    experience_id UUID NOT NULL REFERENCES experiences(id) ON DELETE CASCADE,
    achievement TEXT NOT NULL CHECK (BTRIM(achievement) <> ''),
    display_order INTEGER NOT NULL DEFAULT 0 CHECK (display_order >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0 CHECK (version >= 0),
    CHECK (updated_at >= created_at)
);
CREATE INDEX idx_experience_achievements_parent_order ON experience_achievements (experience_id, display_order);
