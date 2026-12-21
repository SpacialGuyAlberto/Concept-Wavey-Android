-- ============================================================================
-- Wavey PostgreSQL Schema (Supabase-ready)
-- Target: PostgreSQL 16+ (local Postgres today, drop-in migration to Supabase)
-- ============================================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- 1. Users / Community Profiles
CREATE TABLE IF NOT EXISTS profiles (
    id              TEXT PRIMARY KEY,
    auth_user_id    UUID UNIQUE, -- Populated when connected to Supabase Auth (auth.users.id)
    name            TEXT NOT NULL,
    age             INT NOT NULL CHECK (age >= 18),
    role_title      TEXT,
    member_code     TEXT,
    bio             TEXT,
    area            TEXT NOT NULL,
    spot            TEXT NOT NULL,
    kiez_spot       TEXT NOT NULL,
    tape_no         TEXT,
    sector_code     TEXT,
    tags            TEXT[] NOT NULL DEFAULT '{}',
    is_live_now     BOOLEAN NOT NULL DEFAULT FALSE,
    base_resonance  INT NOT NULL DEFAULT 89 CHECK (base_resonance BETWEEN 0 AND 100),
    mood_label      TEXT NOT NULL DEFAULT 'Ruhig & gesprächig',
    mood_affinity_note TEXT NOT NULL DEFAULT '',
    photo_url       TEXT,
    distance_meters INT NOT NULL DEFAULT 500,
    active_status   TEXT NOT NULL DEFAULT 'Heute im Viertel',
    map_x           DOUBLE PRECISION NOT NULL DEFAULT 50.0,
    map_y           DOUBLE PRECISION NOT NULL DEFAULT 50.0,
    palette_colors  TEXT[] NOT NULL DEFAULT '{}',
    avatar_style    INT NOT NULL DEFAULT 0,
    they_want_meet_again BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_profiles_area ON profiles(area);
CREATE INDEX IF NOT EXISTS idx_profiles_tags ON profiles USING GIN(tags);

-- 2. Personality 5-Axis Vectors (Tiefe, Energie, Humor, Präsenz, Ruhe)
CREATE TABLE IF NOT EXISTS personality_vectors (
    profile_id      TEXT PRIMARY KEY REFERENCES profiles(id) ON DELETE CASCADE,
    tiefe           DOUBLE PRECISION NOT NULL DEFAULT 0.70 CHECK (tiefe BETWEEN 0.0 AND 1.0),
    energie         DOUBLE PRECISION NOT NULL DEFAULT 0.60 CHECK (energie BETWEEN 0.0 AND 1.0),
    humor           DOUBLE PRECISION NOT NULL DEFAULT 0.65 CHECK (humor BETWEEN 0.0 AND 1.0),
    praesenz        DOUBLE PRECISION NOT NULL DEFAULT 0.80 CHECK (praesenz BETWEEN 0.0 AND 1.0),
    ruhe            DOUBLE PRECISION NOT NULL DEFAULT 0.75 CHECK (ruhe BETWEEN 0.0 AND 1.0),
    custom_portrait TEXT,
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 3. Community Identity Verifications (N real people confirmed identity)
CREATE TABLE IF NOT EXISTS identity_verifications (
    profile_id          TEXT PRIMARY KEY REFERENCES profiles(id) ON DELETE CASCADE,
    total_count         INT NOT NULL DEFAULT 0 CHECK (total_count >= 0),
    in_person_count     INT NOT NULL DEFAULT 0 CHECK (in_person_count >= 0),
    video_count         INT NOT NULL DEFAULT 0 CHECK (video_count >= 0),
    verifier_ids        TEXT[] NOT NULL DEFAULT '{}',
    last_verified_label TEXT NOT NULL DEFAULT 'Im Kiez bestätigt',
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 4. Map Places (Cafés, Bars, Parks, Venues)
CREATE TABLE IF NOT EXISTS map_places (
    id              TEXT PRIMARY KEY,
    name            TEXT NOT NULL,
    area            TEXT NOT NULL,
    type_label      TEXT NOT NULL,
    distance_label  TEXT NOT NULL,
    map_x           DOUBLE PRECISION NOT NULL,
    map_y           DOUBLE PRECISION NOT NULL,
    latitude        DOUBLE PRECISION NOT NULL DEFAULT 53.5558,
    longitude       DOUBLE PRECISION NOT NULL DEFAULT 9.9842,
    stamp_kind      TEXT NOT NULL DEFAULT 'cafe',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_map_places_area ON map_places(area);

-- 5. Calendar & Map Events (28-day horizon, 4er-Tische, Spontan, Perks)
CREATE TABLE IF NOT EXISTS calendar_events (
    id                  TEXT PRIMARY KEY,
    day_offset          INT NOT NULL DEFAULT 0,
    event_time          TEXT NOT NULL,
    title               TEXT NOT NULL,
    place_id            TEXT NOT NULL REFERENCES map_places(id) ON DELETE CASCADE,
    category            TEXT NOT NULL DEFAULT 'Coffee',
    layer               TEXT NOT NULL DEFAULT 'events' CHECK (layer IN ('events', 'tische', 'spontan', 'perks')),
    stamp_kind          TEXT NOT NULL DEFAULT 'cafe',
    color_hex           TEXT NOT NULL DEFAULT '#3E92A3',
    seats_label         TEXT NOT NULL DEFAULT '',
    attendee_ids        TEXT[] NOT NULL DEFAULT '{}',
    invited_friend_ids  TEXT[] NOT NULL DEFAULT '{}',
    images              TEXT[] NOT NULL DEFAULT '{}',
    description         TEXT NOT NULL DEFAULT '',
    is_public           BOOLEAN NOT NULL DEFAULT TRUE,
    created_by_id       TEXT REFERENCES profiles(id) ON DELETE SET NULL,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_calendar_events_day ON calendar_events(day_offset);
CREATE INDEX IF NOT EXISTS idx_calendar_events_layer ON calendar_events(layer);
CREATE INDEX IF NOT EXISTS idx_calendar_events_place ON calendar_events(place_id);

-- 6. Accepted Meetings (Verbindliche Zusagen 1:1 or Group — NOT passive swipe matches)
CREATE TABLE IF NOT EXISTS accepted_meetings (
    id                  TEXT PRIMARY KEY,
    kind                TEXT NOT NULL CHECK (kind IN ('person', 'group')),
    group_title         TEXT,
    member_ids          TEXT[] NOT NULL,
    title               TEXT NOT NULL,
    place_id            TEXT NOT NULL REFERENCES map_places(id) ON DELETE CASCADE,
    place_name          TEXT NOT NULL,
    area                TEXT NOT NULL,
    distance_label      TEXT NOT NULL,
    when_label          TEXT NOT NULL,
    accepted_note       TEXT NOT NULL,
    recognition_sign    TEXT NOT NULL DEFAULT '',
    stamp_kind          TEXT NOT NULL DEFAULT 'cafe',
    video_verified      BOOLEAN NOT NULL DEFAULT FALSE,
    agreed_code         TEXT NOT NULL,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 7. Flat 2D Stamp Reactions (People & Events)
CREATE TABLE IF NOT EXISTS stamp_reactions (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sender_id       TEXT NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    target_type     TEXT NOT NULL CHECK (target_type IN ('person', 'event')),
    target_id       TEXT NOT NULL,
    emoji_id        TEXT NOT NULL CHECK (emoji_id IN ('klar', 'applaus', 'fuersorge', 'resonanz', 'impuls', 'freude')),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (sender_id, target_type, target_id)
);

-- 8. Kiez Medals & Kinetic Progress
CREATE TABLE IF NOT EXISTS kiez_medals (
    id                  TEXT PRIMARY KEY,
    profile_id          TEXT NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    place_name          TEXT NOT NULL,
    tier                TEXT NOT NULL CHECK (tier IN ('Bronze', 'Silber', 'Gold')),
    visits              INT NOT NULL DEFAULT 1,
    next_tier_visits    INT NOT NULL DEFAULT 3,
    perk_label          TEXT NOT NULL
);

-- ============================================================================
-- Supabase Migration Note:
-- When connecting to Supabase, enable Row Level Security on each table:
--   ALTER TABLE profiles ENABLE ROW LEVEL SECURITY;
--   CREATE POLICY "Public read profiles" ON profiles FOR SELECT USING (true);
--   CREATE POLICY "Own profile update" ON profiles FOR UPDATE USING (auth.uid() = auth_user_id);
-- ============================================================================
