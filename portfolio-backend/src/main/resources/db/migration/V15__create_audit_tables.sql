-- V15: create audit tables
-- PostgreSQL; executed by Flyway in a transaction.

CREATE TABLE audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    admin_user_id UUID REFERENCES admin_users(id) ON DELETE SET NULL,
    action VARCHAR(100) NOT NULL CHECK (BTRIM(action) <> ''),
    entity_type VARCHAR(100) NOT NULL CHECK (BTRIM(entity_type) <> ''),
    entity_id UUID,
    outcome VARCHAR(20) NOT NULL CHECK (outcome IN ('SUCCESS','FAILURE','DENIED')),
    request_id VARCHAR(100),
    details JSONB NOT NULL DEFAULT '{}'::jsonb CHECK (jsonb_typeof(details) = 'object'),
    occurred_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_audit_logs_admin_time ON audit_logs (admin_user_id, occurred_at DESC);
CREATE INDEX idx_audit_logs_entity ON audit_logs (entity_type, entity_id, occurred_at DESC);
CREATE INDEX idx_audit_logs_time ON audit_logs (occurred_at DESC);
COMMENT ON COLUMN audit_logs.details IS 'Redacted event metadata only; never passwords, tokens or raw request bodies';
