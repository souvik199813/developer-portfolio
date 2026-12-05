-- V13: create website settings
-- PostgreSQL; executed by Flyway in a transaction.

CREATE TABLE website_settings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    profile_id UUID NOT NULL UNIQUE REFERENCES profiles(id) ON DELETE CASCADE,
    tagline VARCHAR(300),
    logo_id UUID REFERENCES media_assets(id) ON DELETE SET NULL,
    favicon_id UUID REFERENCES media_assets(id) ON DELETE SET NULL,
    default_theme VARCHAR(10) NOT NULL DEFAULT 'SYSTEM' CHECK (default_theme IN ('DARK','LIGHT','SYSTEM')),
    accent_color VARCHAR(7) CHECK (accent_color IS NULL OR accent_color ~ '^#[0-9a-fA-F]{6}$'),
    navigation JSONB NOT NULL DEFAULT '[]'::jsonb CHECK (jsonb_typeof(navigation) = 'array'),
    homepage JSONB NOT NULL DEFAULT '{}'::jsonb CHECK (jsonb_typeof(homepage) = 'object'),
    contact_email VARCHAR(254),
    contact_form_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    seo_title VARCHAR(250),
    meta_description VARCHAR(500),
    seo_keywords JSONB NOT NULL DEFAULT '[]'::jsonb CHECK (jsonb_typeof(seo_keywords) = 'array'),
    social_image_id UUID REFERENCES media_assets(id) ON DELETE SET NULL,
    remember_sessions BOOLEAN NOT NULL DEFAULT FALSE,
    contact_notifications BOOLEAN NOT NULL DEFAULT FALSE,
    activity_notifications BOOLEAN NOT NULL DEFAULT FALSE,
    publishing_notes TEXT,
    maintenance_mode BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0 CHECK (version >= 0),
    CHECK (updated_at >= created_at)
);
CREATE INDEX idx_website_settings_logo_id ON website_settings (logo_id);
CREATE INDEX idx_website_settings_favicon_id ON website_settings (favicon_id);
CREATE INDEX idx_website_settings_social_image_id ON website_settings (social_image_id);
