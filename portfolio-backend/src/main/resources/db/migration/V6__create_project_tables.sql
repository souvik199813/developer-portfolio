-- V6: create project tables
-- PostgreSQL; executed by Flyway in a transaction.

CREATE TABLE projects (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    profile_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    slug VARCHAR(150) NOT NULL CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),
    title VARCHAR(250) NOT NULL CHECK (BTRIM(title) <> ''),
    category VARCHAR(100) NOT NULL CHECK (BTRIM(category) <> ''),
    short_description TEXT NOT NULL CHECK (BTRIM(short_description) <> ''),
    overview TEXT,
    thumbnail_id UUID REFERENCES media_assets(id) ON DELETE SET NULL,
    github_url VARCHAR(2048) CHECK (github_url IS NULL OR github_url ~ '^https://[^[:space:]]+$'),
    demo_url VARCHAR(2048) CHECK (demo_url IS NULL OR demo_url ~ '^https://[^[:space:]]+$'),
    start_date DATE,
    end_date DATE,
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
    CHECK (start_date IS NULL OR end_date IS NULL OR end_date >= start_date)
);
CREATE INDEX idx_projects_profile_status_order ON projects (profile_id, status, display_order);
CREATE INDEX idx_projects_thumbnail ON projects (thumbnail_id);
CREATE TABLE project_contributions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    contribution TEXT NOT NULL CHECK (BTRIM(contribution) <> ''),
    display_order INTEGER NOT NULL DEFAULT 0 CHECK (display_order >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0 CHECK (version >= 0),
    CHECK (updated_at >= created_at)
);
CREATE INDEX idx_project_contributions_parent_order ON project_contributions (project_id, display_order);
CREATE TABLE project_technologies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    technology_name VARCHAR(150) NOT NULL CHECK (BTRIM(technology_name) <> ''),
    display_order INTEGER NOT NULL DEFAULT 0 CHECK (display_order >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0 CHECK (version >= 0),
    CHECK (updated_at >= created_at)
);
CREATE INDEX idx_project_technologies_parent_order ON project_technologies (project_id, display_order);
CREATE UNIQUE INDEX uq_project_technology_ci ON project_technologies (project_id, LOWER(BTRIM(technology_name)));
CREATE TABLE project_media (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    media_asset_id UUID NOT NULL REFERENCES media_assets(id) ON DELETE RESTRICT,
    caption VARCHAR(500),
    display_order INTEGER NOT NULL DEFAULT 0 CHECK (display_order >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0 CHECK (version >= 0),
    CHECK (updated_at >= created_at),
    UNIQUE (project_id, media_asset_id)
);
CREATE INDEX idx_project_media_order ON project_media (project_id, display_order);
CREATE INDEX idx_project_media_asset ON project_media (media_asset_id);
