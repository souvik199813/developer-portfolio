
-- ============================================================
-- Migration : V1
-- Module    : Authentication and Administrator Management
-- Database  : PostgreSQL
-- ============================================================


-- ============================================================
-- 1. ADMIN USERS
-- ============================================================

CREATE TABLE admin_users (

    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    full_name VARCHAR(150) NOT NULL,

    email VARCHAR(254) NOT NULL,

    password_hash VARCHAR(255) NOT NULL,

    role VARCHAR(30) NOT NULL DEFAULT 'ADMIN',

    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',

    failed_login_attempts INTEGER NOT NULL DEFAULT 0,

    locked_until TIMESTAMPTZ,

    last_login_at TIMESTAMPTZ,

    password_changed_at TIMESTAMPTZ
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    created_at TIMESTAMPTZ
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    version BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT uq_admin_users_email
        UNIQUE (email),

    CONSTRAINT chk_admin_users_email
        CHECK (
            email = LOWER(BTRIM(email))
            AND email <> ''
        ),

    CONSTRAINT chk_admin_users_role
        CHECK (role IN ('ADMIN', 'SUPER_ADMIN')),

    CONSTRAINT chk_admin_users_status
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'DISABLED')),

    CONSTRAINT chk_admin_users_failed_attempts
        CHECK (failed_login_attempts >= 0),

    CONSTRAINT chk_admin_users_version
        CHECK (version >= 0),

    CONSTRAINT chk_admin_users_full_name
        CHECK (BTRIM(full_name) <> ''),

    CONSTRAINT chk_admin_users_password_hash
        CHECK (BTRIM(password_hash) <> '')
);


-- ============================================================
-- 2. REFRESH TOKENS
-- ============================================================

CREATE TABLE refresh_tokens (

    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    admin_user_id UUID NOT NULL,

    family_id UUID NOT NULL DEFAULT gen_random_uuid(),

    token_hash VARCHAR(64) NOT NULL,

    expires_at TIMESTAMPTZ NOT NULL,

    revoked_at TIMESTAMPTZ,

    revocation_reason VARCHAR(100),

    created_at TIMESTAMPTZ
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_refresh_tokens_admin_user
        FOREIGN KEY (admin_user_id)
        REFERENCES admin_users(id)
        ON DELETE CASCADE,

    CONSTRAINT uq_refresh_tokens_token_hash
        UNIQUE (token_hash),

    CONSTRAINT chk_refresh_tokens_hash
        CHECK (token_hash ~ '^[0-9a-f]{64}$'),

    CONSTRAINT chk_refresh_tokens_expiration
        CHECK (expires_at > created_at),

    CONSTRAINT chk_refresh_tokens_revoked_at
        CHECK (
            revoked_at IS NULL
            OR revoked_at >= created_at
        )
);


-- ============================================================
-- 3. PASSWORD RESET TOKENS
-- ============================================================

CREATE TABLE password_reset_tokens (

    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    admin_user_id UUID NOT NULL,

    token_hash VARCHAR(64) NOT NULL,

    expires_at TIMESTAMPTZ NOT NULL,

    used_at TIMESTAMPTZ,

    revoked_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_password_reset_tokens_admin_user
        FOREIGN KEY (admin_user_id)
        REFERENCES admin_users(id)
        ON DELETE CASCADE,

    CONSTRAINT uq_password_reset_tokens_hash
        UNIQUE (token_hash),

    CONSTRAINT chk_password_reset_tokens_hash
        CHECK (token_hash ~ '^[0-9a-f]{64}$'),

    CONSTRAINT chk_password_reset_tokens_expiration
        CHECK (expires_at > created_at),

    CONSTRAINT chk_password_reset_tokens_used_at
        CHECK (
            used_at IS NULL
            OR used_at >= created_at
        ),

    CONSTRAINT chk_password_reset_tokens_revoked_at
        CHECK (
            revoked_at IS NULL
            OR revoked_at >= created_at
        )
);


-- ============================================================
-- 4. DATABASE INDEXES
-- ============================================================

CREATE INDEX idx_admin_users_status
    ON admin_users(status);

CREATE INDEX idx_refresh_tokens_admin_user_id
    ON refresh_tokens(admin_user_id);

CREATE INDEX idx_refresh_tokens_family_id
    ON refresh_tokens(family_id);

CREATE INDEX idx_refresh_tokens_expires_at
    ON refresh_tokens(expires_at);

CREATE INDEX idx_password_reset_tokens_admin_user_id
    ON password_reset_tokens(admin_user_id);

CREATE INDEX idx_password_reset_tokens_expires_at
    ON password_reset_tokens(expires_at);


-- ============================================================
-- 5. DATABASE DOCUMENTATION
-- ============================================================

COMMENT ON TABLE admin_users IS
    'Administrator accounts and authentication information';

COMMENT ON TABLE refresh_tokens IS
    'Hashed refresh tokens for session rotation and revocation';

COMMENT ON TABLE password_reset_tokens IS
    'Hashed one-time password recovery tokens';

COMMENT ON COLUMN admin_users.password_hash IS
    'Encoded password hash. Never store plaintext passwords';

COMMENT ON COLUMN admin_users.version IS
    'Optimistic locking version managed by JPA';

COMMENT ON COLUMN refresh_tokens.family_id IS
    'Identifier shared by tokens in a refresh rotation chain';

COMMENT ON COLUMN refresh_tokens.token_hash IS
    'Lowercase hexadecimal SHA-256 hash of refresh token';

COMMENT ON COLUMN password_reset_tokens.token_hash IS
    'Lowercase hexadecimal SHA-256 hash of reset token';


-- ============================================================
-- END OF MIGRATION V1
-- ============================================================
