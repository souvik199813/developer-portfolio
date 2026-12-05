-- V16: create publishing tables
-- PostgreSQL; executed by Flyway in a transaction.

CREATE TABLE published_snapshots (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    profile_id UUID NOT NULL REFERENCES profiles(id) ON DELETE RESTRICT,
    revision BIGINT NOT NULL CHECK (revision > 0),
    schema_version INTEGER NOT NULL DEFAULT 1 CHECK (schema_version > 0),
    payload JSONB NOT NULL CHECK (jsonb_typeof(payload) = 'object'),
    published_by UUID REFERENCES admin_users(id) ON DELETE SET NULL,
    published_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_current BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE (profile_id, revision)
);
CREATE UNIQUE INDEX uq_published_snapshots_current ON published_snapshots(profile_id) WHERE is_current;
CREATE INDEX idx_published_snapshots_admin ON published_snapshots (published_by);
COMMENT ON COLUMN published_snapshots.payload IS 'Immutable public DTO snapshot, excluding all private fields and secrets';
COMMENT ON COLUMN published_snapshots.is_current IS 'Current public revision; changed atomically by publishing service';
