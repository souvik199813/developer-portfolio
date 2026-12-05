-- V12: create contact tables
-- PostgreSQL; executed by Flyway in a transaction.

CREATE TABLE contact_messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    profile_id UUID NOT NULL REFERENCES profiles(id) ON DELETE RESTRICT,
    sender_name VARCHAR(150) NOT NULL CHECK (BTRIM(sender_name) <> ''),
    sender_email VARCHAR(254) NOT NULL CHECK (sender_email = LOWER(BTRIM(sender_email)) AND sender_email <> ''),
    subject VARCHAR(250),
    message TEXT NOT NULL CHECK (BTRIM(message) <> ''),
    status VARCHAR(20) NOT NULL DEFAULT 'NEW' CHECK (status IN ('NEW','READ','REPLIED','SPAM','ARCHIVED')),
    starred BOOLEAN NOT NULL DEFAULT FALSE,
    read_at TIMESTAMPTZ,
    replied_at TIMESTAMPTZ,
    reply_notes TEXT,
    handled_by UUID REFERENCES admin_users(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0 CHECK (version >= 0),
    CHECK (updated_at >= created_at),
    CHECK (read_at IS NULL OR read_at >= created_at),
    CHECK (replied_at IS NULL OR replied_at >= created_at),
    CHECK (status <> 'REPLIED' OR replied_at IS NOT NULL)
);
CREATE INDEX idx_contact_messages_inbox ON contact_messages (profile_id, status, created_at DESC);
CREATE INDEX idx_contact_messages_starred ON contact_messages (profile_id, created_at DESC) WHERE starred;
CREATE INDEX idx_contact_messages_handled_by ON contact_messages (handled_by);
