-- V14: create analytics tables
-- PostgreSQL; executed by Flyway in a transaction.

CREATE TABLE analytics_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    profile_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    event_type VARCHAR(30) NOT NULL CHECK (event_type IN ('PAGE_VIEW','PROJECT_VIEW','BLOG_VIEW','RESUME_DOWNLOAD','CONTACT_SUBMIT','OUTBOUND_CLICK')),
    path VARCHAR(500) NOT NULL CHECK (BTRIM(path) <> ''),
    resource_id UUID,
    referrer_host VARCHAR(253),
    device_type VARCHAR(20) CHECK (device_type IN ('DESKTOP','MOBILE','TABLET','OTHER')),
    occurred_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_analytics_events_profile_time ON analytics_events (profile_id, occurred_at DESC);
CREATE INDEX idx_analytics_events_time ON analytics_events (occurred_at);
CREATE TABLE analytics_daily (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    profile_id UUID NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    event_date DATE NOT NULL,
    event_type VARCHAR(30) NOT NULL CHECK (event_type IN ('PAGE_VIEW','PROJECT_VIEW','BLOG_VIEW','RESUME_DOWNLOAD','CONTACT_SUBMIT','OUTBOUND_CLICK')),
    path VARCHAR(500) NOT NULL CHECK (BTRIM(path) <> ''),
    event_count BIGINT NOT NULL DEFAULT 0 CHECK (event_count >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0 CHECK (version >= 0),
    CHECK (updated_at >= created_at),
    UNIQUE (profile_id, event_date, event_type, path)
);
CREATE INDEX idx_analytics_daily_date ON analytics_daily (profile_id, event_date DESC);
COMMENT ON COLUMN analytics_events.path IS 'Normalized route only; exclude query strings and personal data';
COMMENT ON COLUMN analytics_daily.event_date IS 'UTC aggregation date';
