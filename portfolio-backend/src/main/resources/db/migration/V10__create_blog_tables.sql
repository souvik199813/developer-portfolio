-- V10: create blog tables
-- PostgreSQL; executed by Flyway in a transaction.

CREATE TABLE blog_posts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    profile_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    slug VARCHAR(150) NOT NULL CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),
    title VARCHAR(250) NOT NULL CHECK (BTRIM(title) <> ''),
    category VARCHAR(100) NOT NULL CHECK (BTRIM(category) <> ''),
    summary TEXT,
    body_markdown TEXT NOT NULL CHECK (BTRIM(body_markdown) <> ''),
    cover_image_id UUID REFERENCES media_assets(id) ON DELETE SET NULL,
    seo_title VARCHAR(250),
    meta_description VARCHAR(500),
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
CREATE INDEX idx_blog_posts_profile_status_order ON blog_posts (profile_id, status, display_order);
CREATE INDEX idx_blog_posts_published_at ON blog_posts (profile_id, published_at DESC) WHERE status = 'PUBLISHED';
CREATE INDEX idx_blog_posts_cover ON blog_posts (cover_image_id);
CREATE TABLE blog_tags (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    blog_post_id UUID NOT NULL REFERENCES blog_posts(id) ON DELETE CASCADE,
    tag_name VARCHAR(100) NOT NULL CHECK (BTRIM(tag_name) <> ''),
    tag_slug VARCHAR(150) NOT NULL CHECK (tag_slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),
    display_order INTEGER NOT NULL DEFAULT 0 CHECK (display_order >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0 CHECK (version >= 0),
    CHECK (updated_at >= created_at),
    UNIQUE (blog_post_id, tag_slug)
);
CREATE INDEX idx_blog_tags_slug ON blog_tags (tag_slug);
CREATE INDEX idx_blog_tags_order ON blog_tags (blog_post_id, display_order);
