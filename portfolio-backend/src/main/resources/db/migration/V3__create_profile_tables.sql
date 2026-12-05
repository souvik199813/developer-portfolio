
-- ============================================================
-- Migration : V3
-- Module    : Portfolio Profile Management
-- Database  : PostgreSQL
-- ============================================================


-- ============================================================
-- 1. PROFILES
-- ============================================================

CREATE TABLE profiles (

    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    slug VARCHAR(150) NOT NULL,

    full_name VARCHAR(150) NOT NULL,

    professional_title VARCHAR(200) NOT NULL,

    headline VARCHAR(300) NOT NULL,

    short_bio VARCHAR(1000),

    about_me TEXT,

    current_company VARCHAR(200),

    location VARCHAR(200),

    email VARCHAR(254),

    phone VARCHAR(30),

    email_visible BOOLEAN NOT NULL DEFAULT FALSE,

    phone_visible BOOLEAN NOT NULL DEFAULT FALSE,

    experience_start_date DATE,

    availability_status VARCHAR(30)
        NOT NULL DEFAULT 'NOT_SPECIFIED',

    profile_image_id UUID,

    cover_image_id UUID,

    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',

    published_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    version BIGINT NOT NULL DEFAULT 0,


    -- Foreign key constraints

    CONSTRAINT fk_profiles_profile_image
        FOREIGN KEY (profile_image_id)
        REFERENCES media_assets(id)
        ON DELETE SET NULL,

    CONSTRAINT fk_profiles_cover_image
        FOREIGN KEY (cover_image_id)
        REFERENCES media_assets(id)
        ON DELETE SET NULL,


    -- Unique constraints

    CONSTRAINT uq_profiles_slug
        UNIQUE (slug),


    -- Check constraints

    CONSTRAINT chk_profiles_slug
        CHECK (
            slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'
        ),

    CONSTRAINT chk_profiles_full_name
        CHECK (BTRIM(full_name) <> ''),

    CONSTRAINT chk_profiles_professional_title
        CHECK (BTRIM(professional_title) <> ''),

    CONSTRAINT chk_profiles_headline
        CHECK (BTRIM(headline) <> ''),

    CONSTRAINT chk_profiles_email
        CHECK (
            email IS NULL
            OR (
                email = LOWER(BTRIM(email))
                AND email <> ''
            )
        ),

    CONSTRAINT chk_profiles_email_visibility
        CHECK (
            email_visible = FALSE
            OR email IS NOT NULL
        ),

    CONSTRAINT chk_profiles_phone_visibility
        CHECK (
            phone_visible = FALSE
            OR (
                phone IS NOT NULL
                AND BTRIM(phone) <> ''
            )
        ),

    CONSTRAINT chk_profiles_availability
        CHECK (
            availability_status IN (
                'OPEN_TO_WORK',
                'EMPLOYED',
                'AVAILABLE_FOR_FREELANCE',
                'NOT_AVAILABLE',
                'NOT_SPECIFIED'
            )
        ),

    CONSTRAINT chk_profiles_status
        CHECK (
            status IN (
                'DRAFT',
                'PUBLISHED',
                'ARCHIVED'
            )
        ),

    CONSTRAINT chk_profiles_published_at
        CHECK (
            status <> 'PUBLISHED'
            OR published_at IS NOT NULL
        ),

    CONSTRAINT chk_profiles_publication_timestamp
        CHECK (
            published_at IS NULL
            OR published_at >= created_at
        ),

    CONSTRAINT chk_profiles_version
        CHECK (version >= 0),

    CONSTRAINT chk_profiles_timestamps
        CHECK (updated_at >= created_at)
);


-- ============================================================
-- 2. PROFILE LANGUAGES
-- ============================================================

CREATE TABLE profile_languages (

    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    profile_id UUID NOT NULL,

    language_code VARCHAR(35) NOT NULL,

    language_name VARCHAR(100) NOT NULL,

    proficiency VARCHAR(30) NOT NULL,

    display_order INTEGER NOT NULL DEFAULT 0,

    is_visible BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMPTZ
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    version BIGINT NOT NULL DEFAULT 0,


    -- Foreign key constraints

    CONSTRAINT fk_profile_languages_profile
        FOREIGN KEY (profile_id)
        REFERENCES profiles(id)
        ON DELETE CASCADE,


    -- Unique constraints

    CONSTRAINT uq_profile_languages_code
        UNIQUE (profile_id, language_code),


    -- Check constraints

    CONSTRAINT chk_profile_languages_code
        CHECK (
            language_code ~
            '^[a-z]{2,8}(-[a-z0-9]{1,8})*$'
        ),

    CONSTRAINT chk_profile_languages_name
        CHECK (BTRIM(language_name) <> ''),

    CONSTRAINT chk_profile_languages_proficiency
        CHECK (
            proficiency IN (
                'NATIVE',
                'FLUENT',
                'PROFESSIONAL',
                'INTERMEDIATE',
                'BASIC'
            )
        ),

    CONSTRAINT chk_profile_languages_display_order
        CHECK (display_order >= 0),

    CONSTRAINT chk_profile_languages_version
        CHECK (version >= 0),

    CONSTRAINT chk_profile_languages_timestamps
        CHECK (updated_at >= created_at)
);


-- ============================================================
-- 3. SOCIAL LINKS
-- ============================================================

CREATE TABLE social_links (

    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    profile_id UUID NOT NULL,

    platform VARCHAR(50) NOT NULL,

    label VARCHAR(100) NOT NULL,

    url VARCHAR(2048) NOT NULL,

    icon_name VARCHAR(100),

    display_order INTEGER NOT NULL DEFAULT 0,

    is_visible BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMPTZ
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    version BIGINT NOT NULL DEFAULT 0,


    -- Foreign key constraints

    CONSTRAINT fk_social_links_profile
        FOREIGN KEY (profile_id)
        REFERENCES profiles(id)
        ON DELETE CASCADE,


    -- Unique constraints

    CONSTRAINT uq_social_links_platform
        UNIQUE (profile_id, platform),


    -- Check constraints

    CONSTRAINT chk_social_links_platform
        CHECK (
            platform ~ '^[a-z0-9]+(-[a-z0-9]+)*$'
        ),

    CONSTRAINT chk_social_links_label
        CHECK (BTRIM(label) <> ''),

    CONSTRAINT chk_social_links_url
        CHECK (
            url ~ '^https://[^[:space:]]+$'
        ),

    CONSTRAINT chk_social_links_display_order
        CHECK (display_order >= 0),

    CONSTRAINT chk_social_links_version
        CHECK (version >= 0),

    CONSTRAINT chk_social_links_timestamps
        CHECK (updated_at >= created_at)
);


-- ============================================================
-- 4. DATABASE INDEXES
-- ============================================================

CREATE INDEX idx_profiles_status
    ON profiles(status);

CREATE INDEX idx_profiles_profile_image
    ON profiles(profile_image_id);

CREATE INDEX idx_profiles_cover_image
    ON profiles(cover_image_id);

CREATE INDEX idx_profile_languages_display_order
    ON profile_languages(profile_id, display_order);

CREATE INDEX idx_social_links_display_order
    ON social_links(profile_id, display_order);


-- ============================================================
-- 5. DATABASE DOCUMENTATION
-- ============================================================

COMMENT ON TABLE profiles IS
    'Personal and professional portfolio profile information';

COMMENT ON TABLE profile_languages IS
    'Languages and proficiency levels associated with a profile';

COMMENT ON TABLE social_links IS
    'Professional and social media links associated with a profile';

COMMENT ON COLUMN profiles.slug IS
    'Unique URL-friendly profile identifier';

COMMENT ON COLUMN profiles.experience_start_date IS
    'Professional experience start date for dynamic duration calculation';

COMMENT ON COLUMN profiles.email_visible IS
    'Controls whether the email may appear in public API responses';

COMMENT ON COLUMN profiles.phone_visible IS
    'Controls whether the phone may appear in public API responses';

COMMENT ON COLUMN profiles.profile_image_id IS
    'Reference to the profile image in media_assets';

COMMENT ON COLUMN profiles.cover_image_id IS
    'Reference to the cover image in media_assets';

COMMENT ON COLUMN profiles.published_at IS
    'Timestamp associated with publication of the profile';

COMMENT ON COLUMN profile_languages.language_code IS
    'Normalized lowercase language identifier';

COMMENT ON COLUMN profile_languages.display_order IS
    'Display position of the language in the portfolio';

COMMENT ON COLUMN social_links.platform IS
    'Normalized platform identifier such as github or linkedin';

COMMENT ON COLUMN social_links.icon_name IS
    'Optional frontend icon identifier';

COMMENT ON COLUMN social_links.display_order IS
    'Display position of the social media link';


-- ============================================================
-- END OF MIGRATION V3
-- ============================================================
