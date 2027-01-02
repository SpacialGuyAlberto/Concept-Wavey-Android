# Arquitectura General y Roadmap por Versiones — Concept-Wavey (Android & iOS)

> **Propósito**: Plano maestro de arquitectura para evolucionar **Concept-Wavey-Android** (Kotlin / Jetpack Compose / `wavey-core`) y **Concept-Wavey-IOS** (Swift / SwiftUI / `WaveyCore`) con el sistema completo de **Vectorización de Perfil**, **Red Neuronal Híbrida de 3 Capas** y **Control Nativo de Interfaz por Voz**, estructurado en **versiones incrementales y desplegables (`v1.0` → `v3.0`)**.
>
> **Documento técnico de referencia complementario**: [ARCHITECTURE_VECTOR_NN_VOICE_PLAN.md](./ARCHITECTURE_VECTOR_NN_VOICE_PLAN.md)
> **Backend compartido**: Supabase (`boheeokrscxqkxlppnjn`) + `Friend-Wave-Neural-Engine` (ONNX Runtime C++).

---

## 1. Principios Arquitectónicos Obligatorios

1. **Paridad Funcional 1:1 (Android ↔ iOS)**: Todo contrato de dominio, vector (`12D`, `6D`, `6×7×4`, `256D`), comando de voz y migración SQL se mantiene sincronizado entre Kotlin y Swift.
2. **Modularidad *Feature-First* y Límite de Tamaño**: Cada archivo `.kt` y `.swift` debe permanecer **`<= 300` líneas**, aislando lógica pura en `wavey-core` / `WaveyCore` y UI/hardware en `wavey-ui` / `WaveyUI`.
3. **Ruta Caliente a Coste `€0` y *Offline-First***: La app nunca depende de un único servicio externo; usa una cascada determinista de 4 niveles de resiliencia.
4. **Privacidad y *Zero-Retention* de Audio**: El audio TTS/STT temporal se purga inmediatamente de memoria/caché; el procesamiento *on-device* es siempre la primera opción.
5. **Seguridad a `0 ms`**: `SafetyProtectionVectorGuard` intercepta cualquier entrada de texto o voz antes de ejecutar navegación, búsqueda vectorial o llamadas de red.

---

## 2. Arquitectura General de Capas

```mermaid
flowchart TB
    subgraph UI["Capa de Presentación (Jetpack Compose / SwiftUI)"]
        ORB["Wavey Orb 60 FPS (RMS mic + voz)"]
        ROOT["RootView / WaveyRootView<br/>(Consumidor pendingUiCommand + uiCommandRevision)"]
        MODALS["Mapa 3D · Calendario · EventComposer (Morph) · Perfil"]
    end

    subgraph VOICE["Capa de Voz Nativa (Android / iOS)"]
        SYS["Activación Externa:<br/>Android App Actions + AppFunctions (Gemini)<br/>iOS AppIntents (Siri/Spotlight)"]
        STT["STT On-Device + VAD:<br/>Android createOnDeviceSpeechRecognizer + Segmented<br/>iOS SpeechAnalyzer / SFSpeechRecognizer"]
        AUDIO["Audio AEC + Barge-in:<br/>Android AudioRecord + AcousticEchoCanceler<br/>iOS AVAudioEngine (VoiceProcessing)"]
        TTS["TTS Híbrido:<br/>Gemini TTS (Caché RAM + Cooldown 429)<br/>Fallback: Android Neural TTS / AVSpeech Premium"]
    end

    subgraph CORE["Capa de Dominio Pura (wavey-core / WaveyCore)"]
        GUARD["🛡️ SafetyProtectionVectorGuard (0 ms)"]
        ROUTER["🧭 WaveUiIntentRouter + WaveEventDraftParser (< 1 ms)"]
        TOK["📐 WaveIntentTokenizer (FNV-1a 256D + 12D + 6D)"]
        LOCAL["⚡ WaveLocalAffinityScorer + ResonanceCalculator"]
        CLIENT["🌐 WaveNeuralEngineClient (/v1/discover, /encode, /feedback)"]
    end

    subgraph DATA["Capa de Inteligencia y Datos"]
        NN["🧠 Friend-Wave-Neural-Engine (ONNX C++)<br/>L1: multilingual-e5-small (384D)<br/>L2: WaveConvNetV2 (704D → z_self/z_seek 256D)<br/>L3: LightGCN-Lite + CrossWaveConv1DReranker"]
        SB["🗄️ Supabase (boheeokrscxqkxlppnjn)<br/>pgvector(256) HNSW + PostGIS GIST<br/>Edge: oral-affinity-test · RLS estricta"]
    end

    SYS --> ROOT
    STT --> GUARD
    AUDIO --> ORB
    GUARD --> ROUTER
    ROUTER -->|Comando UI| ROOT
    ROOT --> MODALS
    ROUTER -->|Intención abierta| CLIENT
    CLIENT -->|Online| NN
    NN --> SB
    CLIENT -->|Fallback RPC| TOK
    TOK --> SB
    TOK -->|Offline| LOCAL
    SB --> MODALS
    LOCAL --> MODALS
    MODALS --> TTS
    TTS --> ORB
```

---

## 3. Mapa de Versiones (Visión Rápida)

```mermaid
flowchart LR
    V10["v1.0<br/>Core Vectorial FNV-1a<br/>+ Voz → UI Router<br/>+ STT/TTS Nativo Base"] -->
    V15["v1.5<br/>Supabase pgvector(256)<br/>+ Escucha Ambiental AEC<br/>+ AppFunctions / Siri"] -->
    V20["v2.0<br/>Red Neuronal Híbrida<br/>3 Capas ONNX (LAN/Cloud)<br/>+ Reranker 1D-CNN"] -->
    V25["v2.5<br/>LightGCN-Lite Feedback<br/>+ Habit Grid 6×7×4<br/>+ STT Continuo (API33/iOS26)"] -->
    V30["v3.0<br/>Inferencia On-Device<br/>ORT Mobile / Core ML<br/>+ Wake-Word Local"]
```

---

## 4. Plan Detallado por Versiones

### Versión `v1.0` — Fundación Vectorial Determinista & Lanzamiento de UI por Voz (*Offline-First*, `€0`)

**Objetivo**: Lograr que la voz lance pantallas/modales de forma instantánea (`< 1 ms`), mejorar drásticamente la calidad del STT/TTS nativo y activar la vectorización `256D` determinista en ambos dispositivos sin requerir servidor neuronal todavía.

#### Entregables en Core (`wavey-core` / `WaveyCore`)
- `WaveIntentTokenizer.kt` / `WaveIntentTokenizer.swift`:
  - Léxico canónico multilingüe (`ES / DE / EN`, 13 categorías sociales) + extractor de entidades distintivas.
  - Proyección **FNV-1a `256D`** L2-normalizada (conceptos `3.6`, tokens `0.9`, portadora armónica `12D` `0.14`) + `wave_6d` + `mood_12d`.
- `WaveUiIntentRouter.kt` / `WaveUiIntentRouter.swift` + `WaveEventDraftParser`:
  - 9 comandos deterministas (`closeOverlay`, `createEvent`, `openCalendar`, `openPersonProfile`, `openMoodVector`, `openProfile`, `openMap`, `openNearby`, `openMatches`) tolerantes a typos (`Kalendar`, `muestrame`, etc.).
- `WaveLocalAffinityScorer.kt` / `WaveLocalAffinityScorer.swift`:
  - Ranking local por coseno `256D` + solapamiento de conceptos + coincidencia exacta de entidades + proximidad.
- Actualización de `ResonanceCalculator.kt` / `ResonanceCalculator.swift` para incorporar `vector_12d` y `256D`.

#### Entregables en Voz Nativa & UI (`wavey-ui` / `WaveyUI`)
- **Android (`AndroidVoiceEngine.kt` + `AndroidVoiceAudioMetrics.kt`)**:
  - Preferir `SpeechRecognizer.createOnDeviceSpeechRecognizer(ctx)` cuando `isOnDeviceRecognitionAvailable(ctx)` sea `true`.
  - Añadir `EXTRA_BIASING_STRINGS`, `EXTRA_ENABLE_FORMATTING` y silencio extendido (`4200 ms`).
  - Conectar `onRmsChanged` → `micLevel` y filtrar voces `network`/`neural`/`wavenet` en `TextToSpeech`.
- **iOS (`IOSVoiceEngine.swift` + `IOSVoiceAudioMetrics.swift`)**:
  - Activar `requiresOnDeviceRecognition = true`, `taskHint = .dictation`, `addsPunctuation = true` y `contextualStrings` con vocabulario de Wavey.
  - Medición RMS en tiempo real desde el `installTap` de `AVAudioEngine` y `AVAudioPlayer.isMeteringEnabled` → `micLevel` / `aiVoiceEnergy` (`0..1`).
  - Seleccionar voces `.premium` / `.enhanced` en `AVSpeechSynthesizer` como fallback neural.
- **Despacho de UI por Voz (`RootView.kt` / `RootView.swift`)**:
  - Estado reactivo `(pendingUiCommand, uiCommandRevision)` que navega a Mapa, Calendario expandido, Perfil, Personas o abre `EventComposerModalView` con borrador prellenado (disparando `EventCreatorMorphContainer`).

#### Criterios de Aceptación (`v1.0`)
- Tests unitarios en `:wavey-core:test` y `WaveyCoreTests` validando coseno `> 0.85` entre sinónimos ES/DE/EN y 100% de los 9 comandos UI (incluyendo *«persona más cercana a mi mood»* → `openPersonProfile`, nunca `openMoodVector`).
- `SafetyProtectionVectorGuard` bloquea prompts inseguros en `0 ms` antes de tocar el router.
- Todos los archivos nuevos `<= 300` líneas.

---

### Versión `v1.5` — Supabase `pgvector(256)` Asimétrico, Escucha Ambiental AEC & Lanzamiento desde el SO (Gemini / Siri)

**Objetivo**: Persistencia y búsqueda vectorial real en Supabase (`boheeokrscxqkxlppnjn`), experiencia manos libres fluida dentro de la app (con *barge-in* sin eco) y capacidad de abrir la app por voz desde la pantalla bloqueada.

#### Entregables en Backend / Supabase (`boheeokrscxqkxlppnjn`)
- Nueva migración SQL compartida (`supabase/migrations/<ts>_wavey_vector_affinity_v15.sql`):
  - Extensiones `extensions.vector` y `extensions.postgis`.
  - Columnas en `public.wavey_profiles`: `oral_affinity_vector vector(12)`, `wave_6d DOUBLE PRECISION[6]`, `habit_grid JSONB`, `profile_semantic_vec vector(256)`.
  - Tablas con RLS estricta (`auth.uid() = user_id`):
    - `public.wavey_social_intents` (`self_vec`, `seek_vec`, `event_seek_vec` `vector(256)` con índices **HNSW** `vector_cosine_ops` + `location geography(Point, 4326)` **GIST**).
    - `public.wavey_oral_sessions` (historial de entrevistas 5 turnos).
    - `public.wavey_encounter_ratings` (`resonance_score 1..5`).
  - Funciones SQL: `compute_wave_fnv256_vec(...)`, `match_complementary_social_intents(...)` (scoring cruzado asimétrico), `search_wave_events_and_places(...)` y `check_safety_protection_vector(...)`.
- Despliegue de Edge Function `oral-affinity-test` en `boheeokrscxqkxlppnjn` con `GEMINI_API_KEY`.

#### Entregables en Android & iOS
- **Escucha Ambiental Hands-Free & Protección Anti-Corte**:
  - `isAmbientListening`, `isVoiceDetected`, `ambientBlockedByOverlay` (se pausa automáticamente al abrir cualquier modal/compositor y se re-arma tras `1.1–1.4 s` al cerrarlo; corta-circuito tras 4 errores).
  - Protección anti-corte prematuro `< 2.4 s` con `committedPrefix`.
  - **Cancelación de eco por hardware (AEC)** para *barge-in*:
    - Android: `AudioRecord` (`VOICE_COMMUNICATION`) + `AcousticEchoCanceler` + `NoiseSuppressor` + `AudioFocusRequest` con pausa `120 ms` STT→TTS.
    - iOS: `audioEngine.inputNode.setVoiceProcessingEnabled(true)` + `AVAudioSession(.playAndRecord, mode: .voiceChat)`.
  - **Caché RAM Zero-Retention (20 clips WAV)** para Gemini TTS + cooldown de `4 min` solo ante `quota_exhausted: true` (`429`).
- **Lanzamiento Externo desde el Sistema Operativo**:
  - **Android (`res/xml/shortcuts.xml` + `WaveyAppFunctions.kt`)**: App Actions (`OPEN_APP_FEATURE`, `CREATE_THING`) + **Jetpack `AppFunctions`** (`androidx.appfunctions`) para Google Assistant / Gemini.
  - **iOS (`Sources/WaveyUI/Assistant/WaveyAppIntents.swift`)**: `AppIntents` (`OpenWaveyMapIntent`, `CreateWaveyEventIntent`, `FindNearbyWaveyIntent`) + `AppShortcutsProvider` con `openAppWhenRun = true` (Siri, Spotlight, Action Button).

#### Criterios de Aceptación (`v1.5`)
- Paridad numérica `< 1e-5` entre `WaveIntentTokenizer` (Kotlin/Swift) y `public.compute_wave_fnv256_vec` en PostgreSQL.
- Búsqueda `match_complementary_social_intents` retorna en `< 60 ms` con aislamiento RLS verificado.
- Comando *"Hey Google / Oye Siri, abre el mapa en Wavey"* abre directamente `AppRoute.MAP`.

---

### Versión `v2.0` — Red Neuronal Híbrida de 3 Capas (`Friend-Wave-Neural-Engine`)

**Objetivo**: Conectar Concept-Wavey al motor neuronal híbrido (`E5-small` + `WaveConvNetV2` + `CrossWaveConv1DReranker`) manteniendo degradación automática transparente.

#### Entregables en Backend / Infraestructura
- Contenerización y despliegue HTTPS de `Friend-Wave-Neural-Engine` (ONNX Runtime C++ GPU/CPU) validando JWT de Supabase (`boheeokrscxqkxlppnjn`) en `Authorization: Bearer <token>`.
- Re-indexación inicial de perfiles/eventos en `boheeokrscxqkxlppnjn` mediante `scripts/reindex_supabase_hybrid.py` usando `/v1/encode_batch`.

#### Entregables en Core & UI (`wavey-core` / `WaveyCore`)
- `WaveNeuralEngineClient.kt` / `WaveNeuralEngineClient.swift`:
  - Endpoints `/health`, `/v1/encode`, `/v1/discover`, `/v1/feedback`.
  - Timeout estricto (`3.5–5.5 s`) y caché de estado de salud.
  - En builds `DEBUG`: soporte opcional de autodescubrimiento Wi-Fi LAN (`:8090`, `10.0.2.2:8090` en emulador Android). En `RELEASE`: endpoint HTTPS productivo.
- **Cascada completa de 4 niveles en `FriendWaveViewModel`**:
  1. `WaveNeuralEngineClient.discover` (E5 + `WaveConvNetV2` + `CrossWaveConv1DReranker`).
  2. Supabase RPC directo `match_complementary_social_intents` con FNV-1a `256D`.
  3. Edge Function `oral-affinity-test` (`social_assistant`).
  4. `WaveLocalAffinityScorer` offline en memoria.

#### Criterios de Aceptación (`v2.0`)
- Prompts asimétricos (*«hablo español y quiero aprender alemán»* ↔ *«enseño alemán y practico español»*) y entidades raras (*«concierto de Faun en Löwensaal»*) alcanzan Top-1 con latencia total `< 250 ms`.
- Al apagar el servidor neuronal, la app degrada silenciosamente al nivel 2 (Supabase RPC) sin errores visibles.

---

### Versión `v2.5` — Aprendizaje Continuo (`LightGCN-Lite`), Hábitos `6×7×4` & STT Streaming Continuo

**Objetivo**: Personalización evolutiva basada en encuentros reales del usuario y dictado/escucha sin límite temporal de 60 s en dispositivos modernos.

#### Entregables
- **Constructor de `habit_grid [6, 7, 4]` (`WaveHabitGridBuilder.kt/.swift`)**:
  - Calcula y actualiza automáticamente la matriz semanal circular a partir de eventos creados, guardados y asistidos (6 categorías × 7 días × 4 franjas horarias), sincronizándola en `wavey_profiles.habit_grid`.
- **Ciclo Cerrado `LightGCN-Lite` en `MeetingsView`**:
  - Tras un encuentro real, el usuario puntúa la resonancia (`1..5 ★`) → guarda en `wavey_encounter_ratings` y notifica `POST /v1/feedback`.
  - El servidor refina en 1-hop (`alpha = 0.20`) los vectores `z_self`/`z_seek` del usuario y acumula muestras para re-entrenamiento incremental de `wave_chemistry_v2.onnx` y `wave_reranker_v2.onnx`.
- **STT Continuo de Nueva Generación**:
  - **Android (API 33+)**: habilitar **`RecognizerIntent.EXTRA_SEGMENTED_SESSION`** manejando `onSegmentResults(Bundle)` en `AndroidVoiceEngine.kt` para sesiones largas sin reinicios.
  - **iOS (`#available(iOS 26, *)`)**: `IOSModernSpeechEngine.swift` usando **`SpeechAnalyzer` + `SpeechTranscriber` + `SpeechDetector`** (VAD nativo, `AsyncSequence`, sin corte de 1 min, `AssetInventory`), manteniendo `SFSpeechRecognizer` como fallback iOS 17–18.

#### Criterios de Aceptación (`v2.5`)
- Sesión de dictado/conversación continua `> 2 min` sin cortes ni pérdida de texto en Android 13+ e iOS 26+.
- Valoraciones `4–5 ★` reflejan `graph_edges_used > 0` en el siguiente `/v1/discover`.

---

### Versión `v3.0` — Inferencia Neuronal *On-Device* (ONNX Runtime Mobile / Core ML) & *Wake-Word* Local

**Objetivo**: Independencia casi total del servidor neuronal moviendo Capa 2 y Capa 3 al NPU / Neural Engine del teléfono, y activación local *"Hey Wavey"* en primer plano.

#### Entregables
- **Modelos ligeros embebidos (`~3 MB` totales)**:
  - **Android**: ejecución directa de `wave_chemistry_v2.onnx` (`~2.4 MB`) y `wave_reranker_v2.onnx` (`~0.6 MB`) vía **`onnxruntime-android` (NNAPI / XNNPACK)** desde `OnnxMobileChemistryRunner.kt`.
  - **iOS**: conversión vía `coremltools` de ambos `.onnx` a `.mlpackage` corriendo en **Core ML (Apple Neural Engine)** desde `CoreMLChemistryRunner.swift`.
- **Backbone E5 Opcional Bajo Demanda (`~118 MB` INT8)**:
  - Descargable opcionalmente para modo 100% offline mediante **Play Feature Delivery** (Android) y **On-Demand Resources** (iOS).
- ***Wake-Word* Local en Primer Plano (opcional)**:
  - **Android**: **MediaPipe Audio Classifier / LiteRT** sobre `AudioRecord` (con soporte opcional de `ForegroundService` tipo `microphone` cuando el usuario activa explícitamente una sesión manos libres).
  - **iOS**: `SoundAnalysis` (`SNAudioStreamAnalyzer`) + clasificador entrenado en **Create ML** conectado al tap de `AVAudioEngine`.

#### Criterios de Aceptación (`v3.0`)
- Inferencia local de `WaveConvNetV2` + `CrossWaveConv1DReranker` en `< 15 ms` en dispositivos gama media sin conexión a internet.
- Consumo de batería en modo escucha con *wake-word* `< 4%/hora`.

---

## 5. Matriz de Presupuestos de Latencia, Seguridad y Privacidad

| Componente | Objetivo de Latencia | Coste por Petición | Privacidad / Seguridad |
| :--- | :---: | :---: | :--- |
| `SafetyProtectionVectorGuard` | `< 1 ms` | `€0` | Local antes de red + log anónimo en BD |
| `WaveUiIntentRouter` (Voz → UI) | `< 1 ms` | `€0` | 100% on-device |
| `WaveIntentTokenizer` (FNV-1a 256D) | `< 1 ms` | `€0` | 100% on-device |
| `Supabase pgvector(256)` HNSW RPC | `35–60 ms` | `€0` (plan Supabase) | RLS + `SECURITY DEFINER` + filtro `blocks` |
| `Friend-Wave-Neural-Engine` (ONNX) | `2–25 ms` (inferencia) | Infraestructura fija | JWT Supabase requerido, sin guardar audio |
| STT *On-Device* (Android / iOS) | Streaming `< 150 ms` | `€0` | Audio nunca sale del teléfono |
| Gemini TTS + Fallback Neural Nativo | `< 400 ms` (0 ms caché/fallback) | Cuota Gemini / `€0` fallback | Caché RAM máx. 20 clips, borrado inmediato de WAV temporal |

---

## 6. Gobernanza y Estrategia de Pruebas por Versión

1. **Verificación Estática en Cada PR**:
   - Script de conteo de líneas: **0 archivos `.kt` / `.swift` > 300 líneas**.
   - Android: `./gradlew :wavey-core:test :app:assembleDebug` verde.
   - iOS: `swift test` / compilación Xcode sin warnings de concurrencia estricta (`@MainActor` / `Sendable`).
2. **Suite de Pruebas de Regresión Obligatoria**:
   - `v1.0`: Tests deterministas de `WaveIntentTokenizer` (similitud multilingüe), `WaveUiIntentRouter` (9 comandos + casos borde) y `WaveLocalAffinityScorer`.
   - `v1.5`: Tests SQL de migración (`pgvector` distancia coseno + RLS) y tests de ciclo de vida de audio/permisos.
   - `v2.0`: Tests de contrato JSON con `/v1/discover` y fallback automático ante HTTP 500/timeout.
   - `v2.5`: Tests de circularidad de `habit_grid` y persistencia de `wavey_encounter_ratings`.
   - `v3.0`: Benchmark de latencia y paridad numérica (`< 1e-3`) entre servidor ONNX y ONNX Runtime Mobile / Core ML.

---

## 7. Fase de Monetización: *Wavey Workshops & Stripe Connect*

**Objetivo**: Monetizar el ecosistema hiperlocal sin degradar la estética editorial ni la vibra comunitaria, aprovechando la exención de comisiones de Apple/Google para experiencias físicas presenciales y combinándola con una capa digital limpia.

### 7.1 Regla de Cumplimiento App Store / Google Play (Separación Físico vs. Digital)

| Línea de ingreso | Naturaleza | Pasarela obligatoria | Comisión de tienda |
| :--- | :--- | :--- | :---: |
| **Wavey Workshops & Erlebnisse** (cerámica, *coffee cupping*, *boulder*, *run* con coach, talleres presenciales) | **Servicio físico presencial** (App Store Guideline `3.1.3(e)` & Google Play Payments Policy) | **Stripe Connect** (Apple Pay / Google Pay / SEPA) | **0%** *(solo ~1,5%–2% Stripe)* |
| **Mesas Curadas presenciales** (*Curated 4er-Tisch* con reserva física en local) | **Servicio físico presencial** (`3.1.3(e)`) | **Stripe Connect** | **0%** |
| **Wavey+** (quitar banners suaves, filtros avanzados, *Resonanz-Spiegel* extendido, modo viaje) | **Servicio digital en app** | **StoreKit 2 (iOS)** / **Google Play Billing (Android)** | **15%** *(Small Business Program < \$1M/año)* |
| **Pines / Banners Nativos Hiperlocales** (*Kiez-Empfehlung* de cafés y locales del barrio) | **B2B (negocios)** | **Portal Web B2B con Stripe** | **0%** |

> **Regla crítica de App Review:** Nunca mezclar beneficios digitales (p. ej. "1 mes de Wavey+ gratis") dentro de un pago procesado con Stripe por un taller presencial.

### 7.2 Principios de Producto y Economía (Sin perder el alma comunitaria)
- **Proporción saludable del mapa (~75% comunidad gratis / ~25% experiencias de pago):** Los encuentros creados por usuarios (*4er-Tisch*, *Social Run*, *Kaffee & Talk*) son **siempre 100% gratis**. Los talleres de pago muestran una insignia transparente (`Workshop · 29 € · 3 Plätze frei`) y tienen su propio filtro/capa (`ERLEBNISSE`).
- **Organizadores verificados (*Gastgeber-Check*):** Solo negocios o anfitriones con verificación KYC completada en **Stripe Connect Express** y política clara de cancelación pueden cobrar entradas.
- **Split automático y fiscalidad limpia en Alemania:** Al cobrar un ticket de €30 con comisión del **12%**, Stripe transfiere automáticamente €26,40 al organizador y €3,60 a Wavey (`application_fee_amount`). Wavey solo factura y declara IVA alemán (*USt*) sobre su comisión, no sobre el ticket íntegro.

### 7.3 Arquitectura Técnica (Supabase + Stripe Connect + Apps)

1. **Nueva migración SQL (`wavey_workshops_and_bookings.sql`)**:
   - `public.verified_hosts`: `profile_id`, `auth_user_id`, `business_name`, `stripe_account_id`, `onboarding_complete`, `payouts_enabled`, `verified_at`.
   - Columnas opcionales en `calendar_events`: `is_paid_workshop BOOLEAN DEFAULT FALSE`, `price_cents INT`, `currency TEXT DEFAULT 'eur'`, `max_capacity INT`, `host_profile_id TEXT`, `refund_cutoff_hours INT DEFAULT 24`.
   - `public.event_bookings`: `id`, `event_id`, `attendee_auth_id`, `attendee_profile_id`, `stripe_payment_intent_id`, `amount_cents`, `platform_fee_cents`, `status ('pending' | 'confirmed' | 'refunded' | 'cancelled')`, `checked_in_at`, `created_at` + **RLS** (el asistente lee sus reservas; el anfitrión lee asistentes confirmados de sus propios eventos).
2. **Edge Functions en Supabase (`supabase/functions/`)**:
   - `stripe-connect-onboard`: genera cuenta Stripe Connect Express y devuelve URL de onboarding KYC al negocio/anfitrión.
   - `create-workshop-checkout`: valida aforo disponible y ausencia de bloqueos (`has_block_between`), crea el `PaymentIntent` con `application_fee_amount` + `transfer_data[destination]` y devuelve `client_secret` + `ephemeralKey`.
   - `stripe-webhook`: valida `Stripe-Signature`, marca `event_bookings.status = 'confirmed'` en `payment_intent.succeeded`, añade al usuario a `attendee_ids` y gestiona reembolsos automáticos dentro de la ventana permitida.
3. **Integración Móvil (Android & iOS)**:
   - SDK oficial **Stripe PaymentSheet** (`com.stripe:stripe-android` en Android / `StripePaymentSheet` SPM en iOS) para checkout nativo en 2 toques con Google Pay / Apple Pay / SEPA.
   - Ticket QR integrado en `AcceptedMeetingsView` para check-in en el local (que además suma sello verificado en comunidad).

### 7.4 Criterios de Aceptación (Monetización)
- Reserva y pago end-to-end en modo Test de Stripe con split automático (`application_fee_amount`) y actualización vía webhook en `< 3 s`.
- Reembolso automático verificado si el usuario cancela antes de `refund_cutoff_hours` o si el anfitrión cancela el taller.
- Aprobación en App Store Review y Play Console sin objeciones bajo `3.1.3(e)`.
