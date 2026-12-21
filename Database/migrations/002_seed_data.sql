-- ============================================================================
-- Wavey Seed Data (Hamburg-Mitte, Sternschanze, St. Georg)
-- ============================================================================

INSERT INTO profiles (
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

INSERT INTO personality_vectors (profile_id, tiefe, energie, humor, praesenz, ruhe) VALUES
('luis',   0.84, 0.66, 0.76, 0.90, 0.82),
('maya',   0.86, 0.46, 0.58, 0.88, 0.82),
('jordan', 0.68, 0.54, 0.64, 0.78, 0.80),
('leila',  0.74, 0.62, 0.60, 0.70, 0.88),
('julia',  0.72, 0.86, 0.82, 0.80, 0.50)
ON CONFLICT (profile_id) DO NOTHING;

INSERT INTO identity_verifications (profile_id, total_count, in_person_count, video_count, verifier_ids, last_verified_label) VALUES
('luis',   22, 17, 5, ARRAY['maya', 'julia', 'lukas'], 'Stammgast · 22× im Kiez bestätigt'),
('maya',   14, 10, 4, ARRAY['julia', 'jordan', 'lukas'], 'Zuletzt gestern im Café Neustadt bestätigt'),
('jordan',  9,  6, 3, ARRAY['maya', 'sofia', 'lukas'], 'Zuletzt vor 2 Tagen in der Schanze bestätigt'),
('julia',  12,  9, 3, ARRAY['maya', 'leila', 'sofia'], 'Zuletzt am Donnerstag im Café Koppel bestätigt'),
('lukas',  16, 13, 3, ARRAY['maya', 'julia', 'jordan'], 'Stammgast · 16× im Kiez verifiziert'),
('leila',   8,  6, 2, ARRAY['julia', 'maya'], 'Zuletzt am Alsterufer bestätigt'),
('sofia',  11,  8, 3, ARRAY['maya', 'julia', 'jordan'], 'Zuletzt im Atelier Schanze bestätigt')
ON CONFLICT (profile_id) DO NOTHING;

INSERT INTO map_places (id, name, area, type_label, distance_label, map_x, map_y, latitude, longitude, stamp_kind) VALUES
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

INSERT INTO calendar_events (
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

INSERT INTO accepted_meetings (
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

INSERT INTO kiez_medals (id, profile_id, place_name, tier, visits, next_tier_visits, perk_label) VALUES
('medal-neustadt', 'luis', 'Café Neustadt', 'Gold', 5, 5, 'Offener Anker · Filterkaffee aufs Haus'),
('medal-koppel', 'luis', 'Café Koppel', 'Silber', 2, 3, 'Noch 1 verifizierter Nachklang bis Gold'),
('medal-schanze', 'luis', 'Sternschanze Kiez', 'Bronze', 1, 3, 'Priorität beim Donnerstags Kiez-Puls')
ON CONFLICT (id) DO NOTHING;
