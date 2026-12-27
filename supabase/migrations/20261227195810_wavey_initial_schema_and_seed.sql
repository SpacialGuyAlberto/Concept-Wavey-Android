-- ============================================================================
-- Wavey Initial Schema, RLS Policies, Grants, and Hamburg Kiez Seed Data
-- Linked Supabase Project: boheeokrscxqkxlppnjn
-- Shared by Concept-Wavey-Android & Concept-Wavey-IOS
-- ============================================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- 1. Wavey Community Profiles
CREATE TABLE IF NOT EXISTS public.wavey_profiles (
    id                   TEXT PRIMARY KEY,
    auth_user_id         UUID UNIQUE,
    name                 TEXT NOT NULL,
    age                  INT NOT NULL CHECK (age >= 18),
    role_title           TEXT,
    member_code          TEXT,
    bio                  TEXT,
    area                 TEXT NOT NULL,
    spot                 TEXT NOT NULL,
    kiez_spot            TEXT NOT NULL,
    tape_no              TEXT,
    sector_code          TEXT,
    tags                 TEXT[] NOT NULL DEFAULT '{}',
    is_live_now          BOOLEAN NOT NULL DEFAULT FALSE,
    base_resonance       INT NOT NULL DEFAULT 89 CHECK (base_resonance BETWEEN 0 AND 100),
    mood_label           TEXT NOT NULL DEFAULT 'Ruhig & gesprächig',
    mood_affinity_note   TEXT NOT NULL DEFAULT '',
    photo_url            TEXT,
    distance_meters      INT NOT NULL DEFAULT 500,
    active_status        TEXT NOT NULL DEFAULT 'Heute im Viertel',
    map_x                DOUBLE PRECISION NOT NULL DEFAULT 50.0,
    map_y                DOUBLE PRECISION NOT NULL DEFAULT 50.0,
    palette_colors       TEXT[] NOT NULL DEFAULT '{}',
    avatar_style         INT NOT NULL DEFAULT 0,
    they_want_meet_again BOOLEAN NOT NULL DEFAULT FALSE,
    created_at           TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_wavey_profiles_area ON public.wavey_profiles(area);
CREATE INDEX IF NOT EXISTS idx_wavey_profiles_tags ON public.wavey_profiles USING GIN(tags);

-- 2. Personality 5-Axis Vectors
CREATE TABLE IF NOT EXISTS public.personality_vectors (
    profile_id      TEXT PRIMARY KEY REFERENCES public.wavey_profiles(id) ON DELETE CASCADE,
    tiefe           DOUBLE PRECISION NOT NULL DEFAULT 0.70 CHECK (tiefe BETWEEN 0.0 AND 1.0),
    energie         DOUBLE PRECISION NOT NULL DEFAULT 0.60 CHECK (energie BETWEEN 0.0 AND 1.0),
    humor           DOUBLE PRECISION NOT NULL DEFAULT 0.65 CHECK (humor BETWEEN 0.0 AND 1.0),
    praesenz        DOUBLE PRECISION NOT NULL DEFAULT 0.80 CHECK (praesenz BETWEEN 0.0 AND 1.0),
    ruhe            DOUBLE PRECISION NOT NULL DEFAULT 0.75 CHECK (ruhe BETWEEN 0.0 AND 1.0),
    custom_portrait TEXT,
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 3. Community Identity Verifications
CREATE TABLE IF NOT EXISTS public.identity_verifications (
    profile_id          TEXT PRIMARY KEY REFERENCES public.wavey_profiles(id) ON DELETE CASCADE,
    total_count         INT NOT NULL DEFAULT 0 CHECK (total_count >= 0),
    in_person_count     INT NOT NULL DEFAULT 0 CHECK (in_person_count >= 0),
    video_count         INT NOT NULL DEFAULT 0 CHECK (video_count >= 0),
    verifier_ids        TEXT[] NOT NULL DEFAULT '{}',
    last_verified_label TEXT NOT NULL DEFAULT 'Im Kiez bestätigt',
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 4. Map Places (Cafés, Bars, Parks, Venues)
CREATE TABLE IF NOT EXISTS public.map_places (
    id                 TEXT PRIMARY KEY,
    name               TEXT NOT NULL,
    area               TEXT NOT NULL,
    type_label         TEXT NOT NULL,
    distance_label     TEXT NOT NULL,
    map_x              DOUBLE PRECISION NOT NULL,
    map_y              DOUBLE PRECISION NOT NULL,
    latitude           DOUBLE PRECISION NOT NULL DEFAULT 53.5558,
    longitude          DOUBLE PRECISION NOT NULL DEFAULT 9.9842,
    stamp_kind         TEXT NOT NULL DEFAULT 'cafe',
    created_by_auth_id UUID DEFAULT auth.uid(),
    created_at         TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_map_places_area ON public.map_places(area);

-- 5. Calendar & Map Events
CREATE TABLE IF NOT EXISTS public.calendar_events (
    id                 TEXT PRIMARY KEY,
    day_offset         INT NOT NULL DEFAULT 0,
    event_time         TEXT NOT NULL,
    title              TEXT NOT NULL,
    place_id           TEXT NOT NULL REFERENCES public.map_places(id) ON DELETE CASCADE,
    category           TEXT NOT NULL DEFAULT 'Coffee',
    layer              TEXT NOT NULL DEFAULT 'events' CHECK (layer IN ('events', 'tische', 'spontan', 'perks')),
    stamp_kind         TEXT NOT NULL DEFAULT 'cafe',
    color_hex          TEXT NOT NULL DEFAULT '#3E92A3',
    seats_label        TEXT NOT NULL DEFAULT '',
    attendee_ids       TEXT[] NOT NULL DEFAULT '{}',
    invited_friend_ids TEXT[] NOT NULL DEFAULT '{}',
    images             TEXT[] NOT NULL DEFAULT '{}',
    description        TEXT NOT NULL DEFAULT '',
    is_public          BOOLEAN NOT NULL DEFAULT TRUE,
    created_by_id      TEXT REFERENCES public.wavey_profiles(id) ON DELETE SET NULL,
    created_by_auth_id UUID DEFAULT auth.uid(),
    created_at         TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_calendar_events_day ON public.calendar_events(day_offset);
CREATE INDEX IF NOT EXISTS idx_calendar_events_layer ON public.calendar_events(layer);
CREATE INDEX IF NOT EXISTS idx_calendar_events_place ON public.calendar_events(place_id);
CREATE INDEX IF NOT EXISTS idx_calendar_events_created_by ON public.calendar_events(created_by_id);

-- 6. Accepted Meetings
CREATE TABLE IF NOT EXISTS public.accepted_meetings (
    id                 TEXT PRIMARY KEY,
    kind               TEXT NOT NULL CHECK (kind IN ('person', 'group')),
    group_title        TEXT,
    member_ids         TEXT[] NOT NULL,
    title              TEXT NOT NULL,
    place_id           TEXT NOT NULL REFERENCES public.map_places(id) ON DELETE CASCADE,
    place_name         TEXT NOT NULL,
    area               TEXT NOT NULL,
    distance_label     TEXT NOT NULL,
    when_label         TEXT NOT NULL,
    accepted_note      TEXT NOT NULL,
    recognition_sign   TEXT NOT NULL DEFAULT '',
    stamp_kind         TEXT NOT NULL DEFAULT 'cafe',
    video_verified     BOOLEAN NOT NULL DEFAULT FALSE,
    agreed_code        TEXT NOT NULL,
    created_by_auth_id UUID DEFAULT auth.uid(),
    created_at         TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_accepted_meetings_place ON public.accepted_meetings(place_id);

-- 7. Flat 2D Stamp Reactions
CREATE TABLE IF NOT EXISTS public.stamp_reactions (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sender_id   TEXT NOT NULL REFERENCES public.wavey_profiles(id) ON DELETE CASCADE,
    target_type TEXT NOT NULL CHECK (target_type IN ('person', 'event')),
    target_id   TEXT NOT NULL,
    emoji_id    TEXT NOT NULL CHECK (emoji_id IN ('klar', 'applaus', 'fuersorge', 'resonanz', 'impuls', 'freude')),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (sender_id, target_type, target_id)
);

CREATE INDEX IF NOT EXISTS idx_stamp_reactions_sender ON public.stamp_reactions(sender_id);

-- 8. Kiez Medals & Kinetic Progress
CREATE TABLE IF NOT EXISTS public.kiez_medals (
    id               TEXT PRIMARY KEY,
    profile_id       TEXT NOT NULL REFERENCES public.wavey_profiles(id) ON DELETE CASCADE,
    place_name       TEXT NOT NULL,
    tier             TEXT NOT NULL CHECK (tier IN ('Bronze', 'Silber', 'Gold')),
    visits           INT NOT NULL DEFAULT 1,
    next_tier_visits INT NOT NULL DEFAULT 3,
    perk_label       TEXT NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_kiez_medals_profile ON public.kiez_medals(profile_id);

-- ============================================================================
-- Explicit Data API Grants
-- ============================================================================
GRANT USAGE ON SCHEMA public TO anon, authenticated;

GRANT SELECT ON public.wavey_profiles,
    public.personality_vectors,
    public.identity_verifications,
    public.map_places,
    public.calendar_events,
    public.accepted_meetings,
    public.stamp_reactions,
    public.kiez_medals
    TO anon, authenticated;

GRANT INSERT, UPDATE ON public.wavey_profiles,
    public.personality_vectors,
    public.map_places,
    public.calendar_events,
    public.accepted_meetings
    TO authenticated;

GRANT INSERT, DELETE ON public.stamp_reactions TO authenticated;

-- ============================================================================
-- Row Level Security (RLS) on every exposed table
-- ============================================================================
ALTER TABLE public.wavey_profiles         ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.personality_vectors    ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.identity_verifications ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.map_places             ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.calendar_events        ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.accepted_meetings      ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.stamp_reactions        ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.kiez_medals            ENABLE ROW LEVEL SECURITY;

-- wavey_profiles policies
DROP POLICY IF EXISTS "Public read wavey_profiles" ON public.wavey_profiles;
CREATE POLICY "Public read wavey_profiles"
    ON public.wavey_profiles FOR SELECT
    TO anon, authenticated
    USING (true);

DROP POLICY IF EXISTS "Own insert wavey_profiles" ON public.wavey_profiles;
CREATE POLICY "Own insert wavey_profiles"
    ON public.wavey_profiles FOR INSERT
    TO authenticated
    WITH CHECK (auth_user_id = (SELECT auth.uid()));

DROP POLICY IF EXISTS "Own update wavey_profiles" ON public.wavey_profiles;
CREATE POLICY "Own update wavey_profiles"
    ON public.wavey_profiles FOR UPDATE
    TO authenticated
    USING (auth_user_id = (SELECT auth.uid()))
    WITH CHECK (auth_user_id = (SELECT auth.uid()));

-- personality_vectors policies
DROP POLICY IF EXISTS "Public read personality_vectors" ON public.personality_vectors;
CREATE POLICY "Public read personality_vectors"
    ON public.personality_vectors FOR SELECT
    TO anon, authenticated
    USING (true);

DROP POLICY IF EXISTS "Own insert personality_vectors" ON public.personality_vectors;
CREATE POLICY "Own insert personality_vectors"
    ON public.personality_vectors FOR INSERT
    TO authenticated
    WITH CHECK (
        EXISTS (
            SELECT 1 FROM public.wavey_profiles wp
            WHERE wp.id = profile_id AND wp.auth_user_id = (SELECT auth.uid())
        )
    );

DROP POLICY IF EXISTS "Own update personality_vectors" ON public.personality_vectors;
CREATE POLICY "Own update personality_vectors"
    ON public.personality_vectors FOR UPDATE
    TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM public.wavey_profiles wp
            WHERE wp.id = profile_id AND wp.auth_user_id = (SELECT auth.uid())
        )
    )
    WITH CHECK (
        EXISTS (
            SELECT 1 FROM public.wavey_profiles wp
            WHERE wp.id = profile_id AND wp.auth_user_id = (SELECT auth.uid())
        )
    );

-- identity_verifications policies
DROP POLICY IF EXISTS "Public read identity_verifications" ON public.identity_verifications;
CREATE POLICY "Public read identity_verifications"
    ON public.identity_verifications FOR SELECT
    TO anon, authenticated
    USING (true);

-- map_places policies
DROP POLICY IF EXISTS "Public read map_places" ON public.map_places;
CREATE POLICY "Public read map_places"
    ON public.map_places FOR SELECT
    TO anon, authenticated
    USING (true);

DROP POLICY IF EXISTS "Own insert map_places" ON public.map_places;
CREATE POLICY "Own insert map_places"
    ON public.map_places FOR INSERT
    TO authenticated
    WITH CHECK (created_by_auth_id = (SELECT auth.uid()));

DROP POLICY IF EXISTS "Own update map_places" ON public.map_places;
CREATE POLICY "Own update map_places"
    ON public.map_places FOR UPDATE
    TO authenticated
    USING (created_by_auth_id = (SELECT auth.uid()))
    WITH CHECK (created_by_auth_id = (SELECT auth.uid()));

-- calendar_events policies
DROP POLICY IF EXISTS "Public read calendar_events" ON public.calendar_events;
CREATE POLICY "Public read calendar_events"
    ON public.calendar_events FOR SELECT
    TO anon, authenticated
    USING (is_public = true OR created_by_auth_id = (SELECT auth.uid()));

DROP POLICY IF EXISTS "Own insert calendar_events" ON public.calendar_events;
CREATE POLICY "Own insert calendar_events"
    ON public.calendar_events FOR INSERT
    TO authenticated
    WITH CHECK (created_by_auth_id = (SELECT auth.uid()));

DROP POLICY IF EXISTS "Own update calendar_events" ON public.calendar_events;
CREATE POLICY "Own update calendar_events"
    ON public.calendar_events FOR UPDATE
    TO authenticated
    USING (created_by_auth_id = (SELECT auth.uid()))
    WITH CHECK (created_by_auth_id = (SELECT auth.uid()));

-- accepted_meetings policies
DROP POLICY IF EXISTS "Public read accepted_meetings" ON public.accepted_meetings;
CREATE POLICY "Public read accepted_meetings"
    ON public.accepted_meetings FOR SELECT
    TO anon, authenticated
    USING (true);

DROP POLICY IF EXISTS "Own insert accepted_meetings" ON public.accepted_meetings;
CREATE POLICY "Own insert accepted_meetings"
    ON public.accepted_meetings FOR INSERT
    TO authenticated
    WITH CHECK (created_by_auth_id = (SELECT auth.uid()));

DROP POLICY IF EXISTS "Own update accepted_meetings" ON public.accepted_meetings;
CREATE POLICY "Own update accepted_meetings"
    ON public.accepted_meetings FOR UPDATE
    TO authenticated
    USING (created_by_auth_id = (SELECT auth.uid()))
    WITH CHECK (created_by_auth_id = (SELECT auth.uid()));

-- stamp_reactions policies
DROP POLICY IF EXISTS "Public read stamp_reactions" ON public.stamp_reactions;
CREATE POLICY "Public read stamp_reactions"
    ON public.stamp_reactions FOR SELECT
    TO anon, authenticated
    USING (true);

DROP POLICY IF EXISTS "Own insert stamp_reactions" ON public.stamp_reactions;
CREATE POLICY "Own insert stamp_reactions"
    ON public.stamp_reactions FOR INSERT
    TO authenticated
    WITH CHECK (
        EXISTS (
            SELECT 1 FROM public.wavey_profiles wp
            WHERE wp.id = sender_id AND wp.auth_user_id = (SELECT auth.uid())
        )
    );

DROP POLICY IF EXISTS "Own delete stamp_reactions" ON public.stamp_reactions;
CREATE POLICY "Own delete stamp_reactions"
    ON public.stamp_reactions FOR DELETE
    TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM public.wavey_profiles wp
            WHERE wp.id = sender_id AND wp.auth_user_id = (SELECT auth.uid())
        )
    );

-- kiez_medals policies
DROP POLICY IF EXISTS "Public read kiez_medals" ON public.kiez_medals;
CREATE POLICY "Public read kiez_medals"
    ON public.kiez_medals FOR SELECT
    TO anon, authenticated
    USING (true);

-- ============================================================================
-- Seed Data (Hamburg-Mitte, Sternschanze, St. Georg)
-- ============================================================================
INSERT INTO public.wavey_profiles (
    id, name, age, role_title, member_code, bio, area, spot, kiez_spot,
    tape_no, sector_code, tags, is_live_now, base_resonance, mood_label,
    mood_affinity_note, photo_url, distance_meters, active_status,
    map_x, map_y, palette_colors, avatar_style, they_want_meet_again
) VALUES
(
    'luis', 'Luis Vega', 27, 'Produktdesigner & Vinyl-Sammler', 'PASS NO. 00 · SEIT OKT 2025',
    'Mag ehrlichen Filterkaffee, analoge 35mm-Fotografie und ruhige Gespräche im Viertel ohne Handy auf dem Tisch.',
    'Hamburg-Mitte', 'Café Neustadt', 'Café Neustadt · Mitte',
    'NO. 00 · HOST', 'PLAN Q-B2', ARRAY['Coffee', 'Talks', 'Design'],
    TRUE, 99, 'Ruhiger Kaffee & offene Gespräche',
    'Ruhiger Kaffee & offene Gespräche',
    'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=300&q=85',
    0, 'Aktiv im Kiez', 50, 55, ARRAY['#c9b29b', '#9c664e', '#261e1c', '#3e6b73'], 1, TRUE
),
(
    'maya', 'Maya Chen', 26, NULL, NULL, NULL,
    'Hamburg-Mitte', 'Café Neustadt', 'Café Neustadt · Mitte',
    'NO. 01 · VINYL & PRINT', 'PLAN Q-B2', ARRAY['Coffee', 'Talks', 'Design'],
    TRUE, 96, 'Ruhig & gesprächig',
    'Gleiche ruhige Stimmung für Filterkaffee und ein ehrliches Gespräch ohne Eile.',
    'https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=760&q=85',
    280, 'Im Café aktiv', 63, 50, ARRAY['#dce8e8', '#d5a083', '#231d1b', '#202c2f'], 0, TRUE
),
(
    'jordan', 'Jordan Ellis', 28, NULL, NULL, NULL,
    'Sternschanze', 'Rösterei Schanze', 'Rösterei · Schanze',
    'NO. 02 · 35MM ANALOG', 'PLAN Q-A4', ARRAY['Coffee', 'Photography', 'Talks'],
    TRUE, 92, 'Entspannt unterwegs',
    'Ähnlich gelassenes Tempo für einen kurzen Espresso und einen Gang durchs Viertel.',
    'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=760&q=85',
    420, 'Vor 4 Min. nah', 31, 41, ARRAY['#d4dce4', '#9c614a', '#2c2428', '#394c56'], 1, FALSE
),
(
    'julia', 'Julia Weber', 27, NULL, NULL, NULL,
    'St. Georg', 'Café Koppel', 'Café Koppel · St. Georg',
    'NO. 04 · ARCHITEKTUR', 'PLAN Q-C3', ARRAY['Design', 'Live music', 'Photography'],
    TRUE, 95, 'Offen & spontan',
    'Eure Stimmung passt gut für eine unkomplizierte Feierabendrunde im Kiez.',
    'https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=760&q=85',
    540, 'Offen für Pläne', 75, 61, ARRAY['#e2d6ca', '#b67f68', '#2d2326', '#3d5854'], 0, TRUE
),
(
    'lukas', 'Lukas Brandt', 30, NULL, NULL, NULL,
    'St. Georg', 'Lange Reihe', 'Lange Reihe · St. Georg',
    'NO. 05 · EDITORIAL', 'PLAN Q-C1', ARRAY['Talks', 'Coffee'],
    FALSE, 91, 'Aufmerksam & ruhig',
    'Sehr nah an deinem Mood: stille Eckcafés und Gespräche ohne Handy auf dem Tisch.',
    'https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?auto=format&fit=crop&w=760&q=85',
    610, 'Heute im Viertel', 71, 43, ARRAY['#d7dfd8', '#c69378', '#2c231e', '#2f4542'], 1, TRUE
),
(
    'leila', 'Leila Moreno', 25, NULL, NULL, NULL,
    'Hamburg-Mitte', 'Binnenalster Ufer', 'Binnenalster Ufer',
    'NO. 03 · AKUSTIK & UFER', 'PLAN Q-B1', ARRAY['Outdoors', 'Live music', 'Coffee'],
    TRUE, 89, 'Gelassen am Wasser',
    'Ruhige Wellenlänge für einen langsamen Spaziergang mit Kaffee am Ufer.',
    'https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=760&q=85',
    740, 'Heute unterwegs', 52, 38, ARRAY['#adb5a0', '#bf805d', '#382a2d', '#5c6b4e'], 2, TRUE
),
(
    'sofia', 'Sofia Lindqvist', 26, NULL, NULL, NULL,
    'Sternschanze', 'Atelier Schanze', 'Atelier Schanze',
    'NO. 06 · SKETCH & PRINT', 'PLAN Q-A2', ARRAY['Design', 'Coffee', 'Talks'],
    FALSE, 94, 'Kreativ & entspannt',
    'Fast identische Stimmung heute: warme Café-Atmosphäre und leiser Ideenaustausch.',
    'https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=760&q=85',
    830, 'Offen am Abend', 37, 49, ARRAY['#e5dcd2', '#d7a892', '#3d2e26', '#35595e'], 0, TRUE
)
ON CONFLICT (id) DO NOTHING;

INSERT INTO public.personality_vectors (profile_id, tiefe, energie, humor, praesenz, ruhe) VALUES
('luis',   0.84, 0.66, 0.76, 0.90, 0.82),
('maya',   0.86, 0.46, 0.58, 0.88, 0.82),
('jordan', 0.68, 0.54, 0.64, 0.78, 0.80),
('leila',  0.74, 0.62, 0.60, 0.70, 0.88),
('julia',  0.72, 0.86, 0.82, 0.80, 0.50)
ON CONFLICT (profile_id) DO NOTHING;

INSERT INTO public.identity_verifications (profile_id, total_count, in_person_count, video_count, verifier_ids, last_verified_label) VALUES
('luis',   22, 17, 5, ARRAY['maya', 'julia', 'lukas'], 'Stammgast · 22× im Kiez bestätigt'),
('maya',   14, 10, 4, ARRAY['julia', 'jordan', 'lukas'], 'Zuletzt gestern im Café Neustadt bestätigt'),
('jordan',  9,  6, 3, ARRAY['maya', 'sofia', 'lukas'], 'Zuletzt vor 2 Tagen in der Schanze bestätigt'),
('julia',  12,  9, 3, ARRAY['maya', 'leila', 'sofia'], 'Zuletzt am Donnerstag im Café Koppel bestätigt'),
('lukas',  16, 13, 3, ARRAY['maya', 'julia', 'jordan'], 'Stammgast · 16× im Kiez verifiziert'),
('leila',   8,  6, 2, ARRAY['julia', 'maya'], 'Zuletzt am Alsterufer bestätigt'),
('sofia',  11,  8, 3, ARRAY['maya', 'julia', 'jordan'], 'Zuletzt im Atelier Schanze bestätigt')
ON CONFLICT (profile_id) DO NOTHING;

INSERT INTO public.map_places (id, name, area, type_label, distance_label, map_x, map_y, latitude, longitude, stamp_kind) VALUES
('cafe-neustadt', 'Café Neustadt', 'Hamburg-Mitte', 'Filterkaffee & Offene Tische', '280 m', 58, 52, 53.5512, 9.9834, 'cafe'),
('fleet-club', 'Fleet Club', 'Hamburg-Mitte', 'Vinyl & Akustik am Wasser', '590 m', 46, 67, 53.5469, 9.9876, 'music'),
('atelier-schanze', 'Atelier Schanze', 'Sternschanze', 'Print, Skizzen & Espresso', '420 m', 33, 46, 53.5621, 9.9658, 'design'),
('roesterei-schanze', 'Rösterei Sternschanze', 'Sternschanze', 'Kaffeerösterei & Terrasse', '480 m', 25, 38, 53.5642, 9.9614, 'cafe'),
('bar-rossi', 'Bar Rossi', 'Sternschanze', '2-für-1 Aperitivo & Bar', '640 m', 21, 56, 53.5608, 9.9598, 'lockruf'),
('schanzenbraeu', 'Schanzenbräu Stube', 'Sternschanze', 'Kneipe & Brettspiele', '710 m', 35, 62, 53.5588, 9.9669, 'bar'),
('cafe-koppel', 'Café Koppel', 'St. Georg', 'Hofcafé & Kultur', '540 m', 76, 58, 53.5592, 10.0118, 'spontan'),
('kiez-bowling', 'Kiez Bowling St. Georg', 'St. Georg', 'Retro Holzbahnen', '800 m', 70, 52, 53.5546, 10.0085, 'bowling'),
('buchhandlung-lange-reihe', 'Buchhandlung Lange Reihe', 'St. Georg', 'Lesekreis & Literatur', '690 m', 73, 41, 53.5576, 10.0092, 'reading'),
('binnenalster-ufer', 'Binnenalster Ufer', 'Hamburg-Mitte', 'Uferweg & 35mm Walk', '500 m', 51, 35, 53.5554, 9.9942, 'photography')
ON CONFLICT (id) DO NOTHING;

INSERT INTO public.calendar_events (
    id, day_offset, event_time, title, place_id, category, layer,
    stamp_kind, color_hex, seats_label, attendee_ids, description
) VALUES
('ev-1', 0, '16:30', '60 Min. Skizzenbuch & Espresso', 'roesterei-schanze', 'Coffee', 'spontan', 'spontan', '#B3644B', 'Spontan · 2/3 Plätze', ARRAY['jordan', 'sofia'], 'Kurze spontane Kaffeepause mit Skizzenbuch auf der Terrasse in der Sternschanze.'),
('ev-2', 0, '18:30', 'Language Café & Filterkaffee', 'cafe-neustadt', 'Coffee', 'tische', 'talks', '#5B8E4E', '4er-Tisch · 3/4 dabei', ARRAY['maya', 'jordan', 'lukas'], 'Offener 4er-Tisch für entspannte Alltagsgespräche bei frischem Filterkaffee.'),
('ev-3', 0, '19:30', '2-für-1 Aperitivo am offenen Tisch', 'bar-rossi', 'Coffee', 'perks', 'lockruf', '#C99853', 'Kiez-Vorteil · Noch 54 Min.', ARRAY['julia', 'sofia'], 'Vor-Ort-Special beim Check-in am gemeinsamen Nachbarschaftstisch.'),
('ev-4', 0, '20:30', 'Live Jazz & Vinyl am Fleet', 'fleet-club', 'Music', 'events', 'music', '#9588A5', 'Kleine Runde · 4/6 dabei', ARRAY['maya', 'leila', 'julia'], 'Intimes Analog-Vinyl-Set direkt am Wasser ohne laute Club-Atmosphäre.'),
('ev-5', 1, '15:00', '35mm Golden Hour Walk', 'binnenalster-ufer', 'Outdoors', 'events', 'photography', '#3B73B5', 'Spaziergang · 3/5 dabei', ARRAY['jordan', 'leila'], 'Analoger Fotospaziergang rund um die Binnenalster mit Kaffee im Anschluss.'),
('ev-6', 1, '20:00', 'Sonntag Retro Kiez Bowling', 'kiez-bowling', 'Outdoors', 'events', 'bowling', '#3B73B5', '2 Bahnen · 4/6 dabei', ARRAY['lukas', 'julia', 'jordan'], 'Entspannter 80s-Bowling-Abend in kleiner Runde in St. Georg.'),
('ev-7', 2, '18:30', 'Stiller Lesekreis & Buchtausch', 'buchhandlung-lange-reihe', 'Creative', 'events', 'reading', '#C99853', 'Leserunde · 3/5 dabei', ARRAY['lukas', 'maya'], '40 Minuten gemeinsam in Ruhe lesen und danach bei Tee ins Gespräch kommen.'),
('ev-8', 3, '18:30', 'Sketchbook & Print Social', 'atelier-schanze', 'Creative', 'events', 'design', '#C99853', 'Atelier-Tisch · 3/4 dabei', ARRAY['maya', 'sofia', 'julia'], 'Ruhige Abendrunde für Illustration, Editorial-Design und Espresso.')
ON CONFLICT (id) DO NOTHING;

INSERT INTO public.accepted_meetings (
    id, kind, group_title, member_ids, title, place_id, place_name,
    area, distance_label, when_label, accepted_note, recognition_sign,
    stamp_kind, video_verified, agreed_code
) VALUES
(
    'zusage-maya-1on1', 'person', NULL, ARRAY['maya'],
    'Filterkaffee & Print-Gespräch', 'cafe-neustadt', 'Café Neustadt',
    'Hamburg-Mitte', '280 m', 'Heute · 18:30 Uhr',
    'Maya hat deine Treff-Anfrage vor 12 Min. angenommen',
    'Holztisch am Fenster · Gelbes Skizzenbuch', 'cafe', FALSE, 'ZUSAGE #204'
),
(
    'zusage-atelier-group', 'group', 'Atelier-Runde Schanze', ARRAY['julia', 'jordan', 'sofia'],
    'Skizzenbuch & Espresso zu viert', 'atelier-schanze', 'Atelier Schanze',
    'Sternschanze', '420 m', 'Heute · 19:30 Uhr',
    'Julia, Jordan & Sofia haben deine Gruppen-Anfrage angenommen',
    'Großer Werkbank-Tisch hinten links', 'tisch', FALSE, 'GRUPPE #209'
),
(
    'zusage-alster-duo', 'group', 'Alster Ufer-Runde', ARRAY['lukas', 'leila'],
    'Abendspaziergang & Filterkaffee', 'binnenalster-ufer', 'Binnenalster Ufer',
    'Hamburg-Mitte', '500 m', 'Morgen · 16:30 Uhr',
    'Lukas & Leila haben deinem Treffpunkt zugestimmt',
    'Holzsteg neben dem Kaffeewagen', 'outdoors', TRUE, 'GRUPPE #212'
)
ON CONFLICT (id) DO NOTHING;

INSERT INTO public.kiez_medals (id, profile_id, place_name, tier, visits, next_tier_visits, perk_label) VALUES
('medal-neustadt', 'luis', 'Café Neustadt', 'Gold', 5, 5, 'Offener Anker · Filterkaffee aufs Haus'),
('medal-koppel', 'luis', 'Café Koppel', 'Silber', 2, 3, 'Noch 1 verifizierter Nachklang bis Gold'),
('medal-schanze', 'luis', 'Sternschanze Kiez', 'Bronze', 1, 3, 'Priorität beim Donnerstags Kiez-Puls')
ON CONFLICT (id) DO NOTHING;
