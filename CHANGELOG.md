# Changelog — Concept-Wavey

All notable product, UX, visual, and data-model changes are documented here so features remain synchronized 1:1 between **Concept-Wavey-IOS** (SwiftUI + MapKit) and **Concept-Wavey-Android** (Jetpack Compose + Google Maps / Mapbox).

---

## [2026-12-28] — Event Creator Micro-Animations System (Jetpack Compose & SwiftUI Parity)

### 1. Cascading `+` Rail with Halo Pulse & Deferred Unmount (`CascadingPlusRail` + `StaggeredCascadeSlot`)
- Applied to inline progressive selectors (**`THEMA WÄHLEN`** and **`FREUNDE EINLADEN`**) in `EventModalAnimations.swift` (iOS) and `EventModalAnimations.kt` (Android):
  - **Halo wave pulse**: every tap on `+` fires a `420ms` circular wave scaling `0.85 → 1.80` while fading opacity to `0`.
  - **Elastic `+` rotation**: `0° → 135°` bouncy spring rotation.
  - **Bidirectional stagger with deferred unmount**: items fan out forward (`index * 36ms`, spring from `x: -52`, `scale: 0.38`, `rotation: -14°`, `alpha: 0`) and retract in reverse (`(totalSlots - 1 - index) * 24ms`, `175ms`) while staying mounted until `(itemCount * 24ms) + 190ms`.

### 2. 3D Depth Recede on Sub-Modals & Staggered Picker Rows (`recedeOnSubModal` + `StaggeredDialogRow`)
- Opening either centered `⋯` picker modal (full themes or searchable friends) recedes the rear Event Composer modal smoothly to `scale: 0.962`, `opacity: 0.78`.
- Picker rows animate in vertically staggered (`index * 22ms`, `translationY: 18 → 0`, `alpha: 0 → 1`).

### 3. Morphological Modal Lifecycle (`EventModalMotionState` + `EventCreatorMorphContainer`)
- Distinguishes three motion states with zero ViewModel/domain changes:
  - **`OPEN`**: enters from bottom anchor `(0.5, 0.95)` scaling `0.86 → 1.0` with spring vertical lift.
  - **`DRAFT_PILL` (✕ / backdrop tap)**: morphs downward toward `(0.5, 0.96)` (`scale: 0.32`, `offsetY: +42%`) into a floating reopenable Draft Pill (`Entwurf · …`).
  - **`PUBLISHED_PIN` (Publish CTA)**: contracts toward the map center `(0.5, 0.44)` (`scale: 0.22`, `offsetY: -10%`) where the published map pin emits continuous radar waves.

### 4. Continuous & Tactile Micro-Animations
- **Smooth accordions**: spring vertical expand/collapse for the time drawer, photo actions bar, description editor, and optional schedule editor.
- **Elastic selection scale**: `1.0 ↔ 1.06` spring bounce on selectable theme stamps and friend avatars (`elasticSelectionScale`).
- **Animated route direction flow**: continuous `1200ms` linear dash flow (`36 → 0`, dash `[10, 22]`) over dynamic outdoor route mini-strips (`MiniRouteStripCanvas` / `AnimatedMiniRouteFlowStrip`).
- **Published Pin Radar Halo (`PublishedPinRadarHalo`)**: `1650ms` linear repeating circular wave (`0.8 → 2.35`, `opacity: 0.85 → 0`) behind selected/published event pins on the map.

---

## [2026-12-28] — Smart Map Routing, Geographical Search, Progressive Event Composer & Architecture Cleanup

### 1. Progressive-Disclosure Event Composer (Redesigned Modal)
- **Clean Photo Hero (3 controls instead of 8)**:
  - Swipeable horizontal pager (`height: 196pt/dp`) supporting both remote URLs and locally picked gallery/camera images.
  - Top-left interactive **Date + Time pill** (`So., 27. Dez. · 19:00 ⌄`) that toggles an inline **Time & Day Drawer** (`Heute` / `Morgen` + `17:30`, `18:30`, `19:00`, `19:30`, `20:30`).
  - Top-right circular `✕` close button.
  - Bottom centered page indicator dots + bottom-right **`Fotos · N`** pill toggling a unified 3-action bar (`Auswahl` curated library, `Mediathek` native picker, `Löschen`).
- **Multi-Theme Progressive Disclosure (`THEMA WÄHLEN`)**:
  - Starts collapsed with a circular `+` button (rotates `45°` when open).
  - Expands an inline horizontal rail of 5 multi-selectable 2D flat theme stamps + `⋯` button that opens a centered full multi-theme modal.
- **Box-Free Progressive Description (`BESCHREIBUNG`)**:
  - Starts collapsed as `+`; expands a 160-character multiline input with quick one-tap prompt chips (`Offene Runde am Fenster`, `Kommt gern spontan dazu`, `Filterkaffee & gute Gespräche`).
  - Collapses into a clean 2-line editorial quote with a vertical accent bar (no permanent box).
- **Optional Map-Free Sub-Scheduling for Normal Events (`ZEITPLAN · OPTIONAL`)**:
  - Placed right below `BESCHREIBUNG` for non-route events, starting collapsed as `+`.
  - Allows adding chronological sub-events/pauses (`HH:mm` with `±5 min` steppers, custom title or quick chips, and `★ Sub-Event` highlight toggle) rendered as a compact vertical timeline.
- **Deduplicated Location (`STANDORT`) + Direct Map-Tap Pinning**:
  - Displays a single active location card with a **`Karte`** button and a horizontal chip row of **alternative venues only** (never repeating the active venue).
  - Tapping anywhere on the 3D map in location-picking mode captures the exact coordinate (`GeoCoordinate`), places a live draft pin, computes nearest neighborhood + distance, and flags `Pin angepasst`.
- **Progressive Friend Invites (`FREUNDE EINLADEN`)**:
  - Same `+` → 5 inline multi-select avatars + `⋯` centered searchable friends modal.

### 2. Outdoor / Wandern Smart Street-Following Route Planner & Editable Pause Nodes
- **Smart Street Routing (`SmartStreetRouteService`)**:
  - Tapping points on the map no longer draws straight lines across buildings/water: each leg queries pedestrian street routing (`MKDirections` `.walking` on iOS; Directions/Walking API or OSRM/Valhalla on Android) with `requestsAlternateRoutes = true` and per-leg caching.
  - Strictly sorts candidates by real walking distance so **`✦ Kürzester Weg`** (shortest street path) is always primary, alongside selectable street variations (**`Variante B`**, **`Variante C`**).
  - Switching variations updates the route geometry, total distance (`m` / `km`), and automatic waypoint arrival timestamps (`HH:mm`, rounded to 5-minute steps).
- **Single Continuous Solid Route Line**:
  - Replaced dashed multi-segment polylines with **one single unified continuous solid polyline** (`lineWidth: 5`, rounded caps/joins, `#58D5BE` in Dark / `#5B8E4E` Sage in Light).
- **Editable Node Pause Points & `★ Sub-Event` Highlights**:
  - Each route waypoint (`START`, `#2`, `#3`, `ZIEL`) in the bottom glassmorphic route dock (`MapRoutePlannerBannerView`) supports `±5 min` time adjustments and tapping `+ Pause / Aktivität` to open an inline node editor.
  - Users can write a custom pause/activity note (or pick `Kaffeepause`, `Aussichtspunkt`, `Picknick`, `Gruppenfoto`) and toggle **`★ Sub-Event`**, which highlights the map pin in Ochre (`#C99853`) and displays the activity subtitle directly on the map pin and event detail sheet.

### 3. Geographical Location Search & Similarity Suggestions in Map Browser
- **Live Geographical Autocomplete (`GeoLocationSearchService`)**:
  - Typing in the map search bar (`Ort, Café, Adresse oder Kiez...`) now queries real geographical locations, streets, addresses, parks, and landmarks (via `MKLocalSearchCompleter` + `MKLocalSearch` on iOS; Places Autocomplete / Geocoder on Android) in addition to Wavey Kiez venues.
  - **Text Similarity Ranking**: Ranks both geographical suggestions and Kiez venues using diacritic-insensitive prefix, word-boundary, substring, and character-bigram (Dice) similarity so partial inputs and minor typos surface the closest matches first.
  - Context-aware selection:
    - **Browsing Map**: Flies the 3D camera to the resolved coordinate, drops a glassmorphic searched-location pin, and offers a quick `+ Plan hier` action.
    - **Picking Event Location**: Assigns the searched geographical name, address/area, and exact `GeoCoordinate` to the event draft.
    - **Planning Outdoor Route**: Appends the searched geographical location as the next scheduled `RouteWaypoint` on the street-following route.

### 4. Data Model Additions (Android / Supabase Parity)
- `CalendarEvent`:
  - `routeWaypoints: [RouteWaypoint]` (default `[]`)
  - `routeGeometry: [GeoCoordinate]` (default `[]`, single continuous street-snapped polyline)
  - `routeDistanceMeters: Double?` (default `nil`)
  - `scheduleItems: [EventScheduleItem]` (default `[]`, optional timed sub-events for normal events)
- `RouteWaypoint`:
  - `id: String`, `label: String`, `timeLabel: String`, `coordinate: GeoCoordinate`, `activityNote: String` (default `""`), `isSpecialSubEvent: Bool` (default `false`)
- `EventScheduleItem`:
  - `id: String`, `timeLabel: String`, `title: String`, `isSpecialSubEvent: Bool`
- Removed legacy `MapPoint` (`0..100` 2D grid percentages) and `cameraFocus` across domain models (`MapPlace`, `KiezNeighborhood`, `Person`) in favor of native `GeoCoordinate(latitude, longitude)`.

### 5. Visual & Architectural Redundancy Cleanup
- **Unified Auth**: Removed duplicate `SupabaseAuthModalView` and consolidated all authentication flows through `WaveyAuthView` / `WaveyAuthViewModel`, syncing sessions via `FriendWaveViewModel.applySession(_:)`.
- **Unified Event Card Gallery**: Removed dead `editable` controls from `EventCardTopGalleryView` (`EventCardTopGalleryView+Controls.swift` deleted) and aligned event cards with clean native swipe + centered capsule dots + shared `WaveyPhotoCoverView`.
- **Single Color Token Source (`WaveyPalette`)**: Consolidated Editorial Petrol (`#F9F7F2` / `#101718`, `#096B61` / `#58D5BE`) and 80s Matte Mineral tokens into `WaveyTheme.swift`.
- **Simplified `InteriorHeaderView`**: Removed the redundant `Welle` home pill so the left `‹` chevron is the single clean back/home control.
