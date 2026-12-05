
-- ============================================================
-- Migration : V2
-- Module    : Media Asset Management
-- Database  : PostgreSQL
-- ============================================================


-- ============================================================
-- 1. MEDIA ASSETS
-- ============================================================

CREATE TABLE media_assets (

    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    original_file_name VARCHAR(255) NOT NULL,

    storage_provider VARCHAR(30) NOT NULL,

    storage_namespace VARCHAR(255) NOT NULL,

    storage_key VARCHAR(1024) NOT NULL,

    media_type VARCHAR(30) NOT NULL,

    mime_type VARCHAR(150) NOT NULL,

    file_size_bytes BIGINT NOT NULL,

    checksum_sha256 VARCHAR(64),

    width INTEGER,

    height INTEGER,

    alt_text VARCHAR(500),

    description TEXT,

    visibility VARCHAR(20) NOT NULL DEFAULT 'PRIVATE',

    status VARCHAR(20) NOT NULL DEFAULT 'READY',

    uploaded_by UUID,

    created_at TIMESTAMPTZ
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    version BIGINT NOT NULL DEFAULT 0,


    -- ========================================================
    -- FOREIGN KEY CONSTRAINTS
    -- ========================================================

    CONSTRAINT fk_media_assets_uploaded_by
        FOREIGN KEY (uploaded_by)
        REFERENCES admin_users(id)
        ON DELETE SET NULL,


    -- ========================================================
    -- UNIQUE CONSTRAINTS
    -- ========================================================

    CONSTRAINT uq_media_assets_storage_location
        UNIQUE (
            storage_provider,
            storage_namespace,
            storage_key
        ),


    -- ========================================================
    -- CHECK CONSTRAINTS
    -- ========================================================

    CONSTRAINT chk_media_assets_storage_provider
        CHECK (
            storage_provider IN (
                'LOCAL',
                'OBJECT_STORAGE'
            )
        ),

    CONSTRAINT chk_media_assets_media_type
        CHECK (
            media_type IN (
                'IMAGE',
                'DOCUMENT',
                'VIDEO',
                'AUDIO',
                'OTHER'
            )
        ),

    CONSTRAINT chk_media_assets_visibility
        CHECK (
            visibility IN (
                'PUBLIC',
                'PRIVATE'
            )
        ),

    CONSTRAINT chk_media_assets_status
        CHECK (
            status IN (
                'READY',
                'ARCHIVED'
            )
        ),

    CONSTRAINT chk_media_assets_file_size
        CHECK (file_size_bytes > 0),

    CONSTRAINT chk_media_assets_dimensions
        CHECK (
            (width IS NULL AND height IS NULL)
            OR
            (
                width IS NOT NULL
                AND height IS NOT NULL
                AND width > 0
                AND height > 0
            )
        ),

    CONSTRAINT chk_media_assets_checksum
        CHECK (
            checksum_sha256 IS NULL
            OR checksum_sha256 ~ '^[0-9a-f]{64}$'
        ),

    CONSTRAINT chk_media_assets_original_file_name
        CHECK (BTRIM(original_file_name) <> ''),

    CONSTRAINT chk_media_assets_storage_namespace
        CHECK (BTRIM(storage_namespace) <> ''),

    CONSTRAINT chk_media_assets_storage_key
        CHECK (BTRIM(storage_key) <> ''),

    CONSTRAINT chk_media_assets_mime_type
        CHECK (BTRIM(mime_type) <> ''),

    CONSTRAINT chk_media_assets_version
        CHECK (version >= 0),

    CONSTRAINT chk_media_assets_timestamps
        CHECK (updated_at >= created_at)
);


-- ============================================================
-- 2. DATABASE INDEXES
-- ============================================================

CREATE INDEX idx_media_assets_uploaded_by
    ON media_assets(uploaded_by);

CREATE INDEX idx_media_assets_media_type
    ON media_assets(media_type);

CREATE INDEX idx_media_assets_status_visibility
    ON media_assets(status, visibility);

CREATE INDEX idx_media_assets_created_at
    ON media_assets(created_at DESC);

CREATE INDEX idx_media_assets_checksum
    ON media_assets(checksum_sha256)
    WHERE checksum_sha256 IS NOT NULL;


-- ============================================================
-- 3. DATABASE DOCUMENTATION
-- ============================================================

COMMENT ON TABLE media_assets IS
    'Centralized metadata for uploaded portfolio media files';

COMMENT ON COLUMN media_assets.original_file_name IS
    'Original filename supplied during upload';

COMMENT ON COLUMN media_assets.storage_provider IS
    'Storage implementation: local or object storage';

COMMENT ON COLUMN media_assets.storage_namespace IS
    'Bucket name or logical storage directory';

COMMENT ON COLUMN media_assets.storage_key IS
    'Application-generated relative storage key';

COMMENT ON COLUMN media_assets.file_size_bytes IS
    'Actual file size measured in bytes';

COMMENT ON COLUMN media_assets.checksum_sha256 IS
    'Optional lowercase hexadecimal SHA-256 file checksum';

COMMENT ON COLUMN media_assets.visibility IS
    'Intended access classification enforced by application';

COMMENT ON COLUMN media_assets.uploaded_by IS
    'Administrator responsible for uploading the asset';

COMMENT ON COLUMN media_assets.status IS
    'Media lifecycle state: ready or archived';

COMMENT ON COLUMN media_assets.version IS
    'Optimistic locking version managed by JPA';


-- ============================================================
-- END OF MIGRATION V2
-- ============================================================
