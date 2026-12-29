# Plan de Arquitectura: Vectorización de Perfil, Red Neuronal Híbrida y Control de Interfaz por Voz

> **Alcance**: Sincronización 1:1 entre **Concept-Wavey-Android** (Jetpack Compose + `wavey-core`) y **Concept-Wavey-IOS** (SwiftUI + `WaveyCore`), portando y evolucionando la arquitectura probada en **Friend-Wave** y **Friend-Wave-Neural-Engine** hacia el proyecto Supabase compartido (`boheeokrscxqkxlppnjn`).
> **Reglas de ingeniería del proyecto**: Organización *feature-first*, límite estricto de `<= 300` líneas por archivo `.kt` / `.swift`, coste operativo `€0` en ruta caliente y funcionamiento *offline-first* con degradación elegante.

---

## 1. Visión General y Flujo Extremo a Extremo

```mermaid
flowchart TD
    A["🎙️ Micrófono / Escucha Ambiental<br/>(Android SpeechRecognizer / AVAudioEngine + SFSpeechRecognizer)"] --> B["Detector de Idioma (ES/DE/EN)<br/>+ Filtro Utterance Significativa"]
    B --> C["🛡️ SafetyProtectionVectorGuard (0 ms)<br/>Cortafuegos local + reporte RPC"]
    C -->|Bloqueado| S["🚨 SafetyShieldAlertModal + Respuesta hablada"]
    C -->|Seguro| D["🧭 WaveUiIntentRouter (Determinista, < 1 ms)"]
    D -->|Comando UI| E["⚡ pendingUiCommand + uiCommandRevision<br/>Lanza Mapa / Calendario / Perfil / Compositor / Mood"]
    D -->|Intención social abierta| F{"Motor Neuronal Híbrido<br/>(LAN/Cloud :8090 o On-Device)"}
    F -->|Online| G["Layer 1: E5-small (384D)<br/>Layer 2: WaveConvNetV2 (z_self & z_seek 256D)<br/>Layer 3: LightGCN-Lite + CrossWave Reranker"]
    F -->|Offline / Timeout| H["WaveIntentTokenizer<br/>Proyección FNV-1a 256D (< 1 ms)"]
    G --> I["Supabase pgvector(256) HNSW + PostGIS<br/>match_complementary_social_intents<br/>search_wave_events_and_places"]
    H --> I
    I -->|Fallback sin sesión/red| J["WaveLocalAffinityScorer<br/>Coseno 256D + Conceptos + Entidades locales"]
    I --> K["✨ UI Resultados + Resaltado en Mapa"]
    J --> K
    K --> L["🔊 Gemini TTS (Aoede/Puck/Leda/Kore)<br/>Caché RAM + Envolvente RMS 60 FPS → Orbe<br/>Fallback: Voz Neural Nativa (Android TTS / AVSpeech)"]
```

---

## 2. Sistema de Vectorización de Perfil (4 Espacios Complementarios)

En **Friend-Wave**, un perfil no se representa con un único vector plano, sino con **4 representaciones coordinadas** que capturan identidad estable, estado social del día, ritmo semanal y semántica abierta:

| Espacio | Dimensión | Tipo en Supabase | Origen | Propósito |
| :--- | :---: | :--- | :--- | :--- |
| **Vector Psicográfico (`oral_affinity_vector` / `mood_12d`)** | `12D` | `vector(12)` / `INT[12]` | Entrevista oral de 5 turnos (`oral-affinity-test`) + ajuste manual | Rasgos profundos de afinidad amistosa (`[0.05..1.0]` o `[18..100]`) |
| **Onda Contextual (`wave_6d`)** | `6D` | `DOUBLE PRECISION[6]` | Selector de onda / inferencia de intención actual | Intención rápida de hoy en 6 polos sociales |
| **Matriz de Hábitos (`habit_grid`)** | `6×7×4` | Tensor cliente / perfil | Historial de eventos, franjas y actividad semanal | Ritmo temporal circular (6 categorías × 7 días × 4 bloques del día) |
| **Embeddings Asimétricos (`z_self`, `z_seek`, `event_seek_vec`)** | `256D` | `extensions.vector(256)` + índice **HNSW** (`vector_cosine_ops`) | `WaveConvNetV2` (ONNX), `gemini-embedding-001` o `FNV-1a` determinista | Emparejamiento **asimétrico** (*quién soy / qué ofrezco* ↔ *qué busco hoy*) |

### 2.1 Los 12 Ejes Psicográficos (`vector_12d` / `mood_12d`)
Orden canónico (inmutable entre DB, Edge, Android, iOS y Red Neuronal):
1. `social_energy` (energía social)
2. `humor_playfulness` (humor / espontaneidad lúdica)
3. `outdoor_adventure` (aire libre / aventura)
4. `creative_culture` (cultura / música / arte)
5. `intellectual_curiosity` (charla profunda / curiosidad intelectual)
6. `nocturnal_festive` (vida nocturna / fiesta)
7. `wellness_sport` (bienestar / deporte)
8. `spontaneity` (espontaneidad)
9. `empathy_support` (empatía / apoyo mutuo)
10. `group_vs_duo` (preferencia grupal vs. 1-a-1)
11. `tech_gaming` (tecnología / juegos)
12. `foodie_travel` (gastronomía / viajes)

> **Puente con Concept-Wavey**: `OralAffinityResult.toPersonalityVector5D()` ya proyecta el `12D` al grafo radar 5D del perfil (`PersonalityResonanceGraphView`). Debe conservarse el `12D` completo en memoria/DB para alimentar la red neuronal y el `256D`.

### 2.2 Los 6 Polos de la Onda Contextual (`wave_6d`)
`[1: juegos_bowling, 2: comer_cafe, 3: aire_libre_deporte, 4: cultura_musica, 5: idiomas_ayuda_proyectos, 6: grupo_noche]` (valores en `[0.15..1.0]`).

### 2.3 Por qué los Vectores 256D son Asimétricos (`z_self` vs. `z_seek`)
Un matching simétrico clásico falla en escenarios complementarios:
- Usuario A: *«Hablo español nativo y quiero aprender alemán hoy»* (`z_self_A` = español, `z_seek_A` = alemán).
- Usuario B: *«Hablo alemán nativo y busco tándem de español»* (`z_self_B` = alemán, `z_seek_B` = español).

Por eso la función RPC `match_complementary_social_intents` calcula similitud **cruzada**:
```text
score_cruzado = 0.45 * (1 - (z_seek_A <=> z_self_B))
              + 0.45 * (1 - (z_seek_B <=> z_self_A))
              + 0.10 * cosine(wave_6d_A, wave_6d_B)
```

### 2.4 Alineación Determinista FNV-1a 256D (`< 1 ms`, `$0`, Offline-First)
Cuando el servidor neuronal no está disponible o el usuario está sin conexión, **cliente y PostgreSQL comparten exactamente la misma proyección `FNV-1a` 256D** (`WaveIntentTokenizer` ↔ `public.compute_wave_fnv256_vec`):
1. **Léxico canónico multilingüe (`ES / DE / EN`)**: mapea sinónimos (*cerveza / birra / cañas / Bier / craft beer* → `cervezas`; 13 categorías canónicas).
2. **Feature Hashing FNV-1a** (`offset = 2166136261`, `prime = 16777619`, máscara `0x7FFFFFFF`, `k = 0..5`, índice `(h + k*41) % 256`, signo por bit `k`):
   - Conceptos canónicos: peso **`3.6`**.
   - Tokens crudos (`len >= 3` sin stopwords): peso **`0.9`**.
3. **Portadora armónica 12D**: `vec[i] += 0.14 * sin((i + 1) * 0.27 + mood_12d[i % 12] * π)`.
4. **Normalización L2** a norma unitaria para operar directamente con `<=>` (distancia coseno de `pgvector`).

---

## 3. Arquitectura de la Red Neuronal Híbrida (`Friend-Wave-Neural-Engine`)

La red neuronal no es un monolito pesado; es un **pipeline híbrido de 3 capas** exportado a **ONNX Runtime C++** (`~1.3–2.5 ms` en GPU CUDA FP16 / `~12–20 ms` en CPU):

### Capa 1 — Backbone Semántico Multilingüe (`onnx_backbone/e5_onnx_runner.py`)
- **Modelo**: `intfloat/multilingual-e5-small` (licencia MIT, 100 idiomas, entiende jerga coloquial bávara/española/inglesa).
- **Entrada**: Secuencia con longitud fija `L = 48` tokens, prefijada asimétricamente:
  - `passage: <texto>` para codificar identidad (`z_self`).
  - `query: <texto>` para codificar búsqueda/deseo actual (`z_seek`).
- **Salida**: Secuencia contextual enmascarada `e5_seq [B, 48, 384]` + vector promedio L2 `e5_pooled [B, 384]`.
- **Optimización**: Caché LRU thread-safe en RAM (`4096` entradas) que evita recalcular embeddings repetidos.

### Capa 2 — Red Convolucional de Química Humana (`WaveConvNetV2`, `wave_chemistry_v2.onnx`)
Fusiona **5 ramas multimodales** en un tensor de **`704D`**:
1. **Semántica global E5 (`384D`)**: `e5_pooled`.
2. **Conv1d Direccional (`192D`)**: `Conv1d(384→96, k=2)` + `Conv1d(384→96, k=3)` con max-pooling sobre `e5_seq` + `LayerNorm(192)`. Captura direccionalidad sintáctica (*«enseñar X»* vs *«aprender X»*).
3. **Character N-Gram Conv1d (`64D`)**: `Embedding(4096, 32)` sobre hasta `96` 3-grams y 5-grams hasheados con BLAKE2b + `Conv1d(32→64, k=3)` + max-pool. Garantiza precisión exacta en nombres propios, bandas y locales (*Faun*, *Löwensaal*, *Z-Bau*) sin problemas de vocabulario cerrado.
4. **Conv2d Circular de Hábitos (`32D`)**: 2 capas `Conv2d` (`6→16→32`, `k=3`) con **padding circular 2D** explícito (compatible con ONNX) sobre `habit_grid [B, 6, 7, 4]` para preservar continuidad Domingo↔Lunes y noche↔madrugada.
5. **Conv1d Armónica Circular (`32D`)**: 2 capas `Conv1d` (`1→16→32`, `k=3`) con padding circular 1D sobre `[mood_12d || wave_6d]` (`18D`).

**Proyección Asimétrica Residual (`2×256D`)**:
- `base_256 = L2Norm(e5_anchor(e5_pooled))` (proyección lineal **ortogonal** congelada/suave que preserva la geometría zero-shot de 100 idiomas).
- Dos cabezas MLP independientes (`self_head`, `seek_head`: `704 → 384 → GELU → LayerNorm → 256`).
- Mezcla residual estable:
  ```text
  z_self = L2Norm(0.64 * base_256 + 0.36 * L2Norm(self_head(fused_704)))
  z_seek = L2Norm(0.64 * base_256 + 0.36 * L2Norm(seek_head(fused_704)))
  ```

### Capa 3 — Grafo de Encuentros (`LightGCN-Lite`) + Reranker 1D-CNN (`wave_reranker_v2.onnx`)
1. **LightGCN-Lite (1-hop en tiempo real)**:
   - Consulta `wave_encounter_ratings` (`resonance_score >= 4`, caché TTL `90 s`) y refina el vector del usuario hacia los vecinos con encuentros reales exitosos:
     `z_refined = L2Norm((1 - 0.20) * z_base + 0.20 * L2Norm(Σ softmax(w_j) * z_neighbor_j))`.
2. **CrossWaveConv1DReranker**:
   - Apila 4 canales de interacción `[z_seek_A, z_self_B, z_seek_A ⊙ z_self_B, |z_seek_A - z_self_B|]` (`[B, 4, 256]`) → `Conv1d(4→24, k=5, s=2) → GELU → Conv1d(24→48, k=5, s=2) → AdaptiveAvgPool1d(4)` (`192D`).
   - Concatena `cos_sim (1)` + `|mood_A - mood_B| (12)` + `entity_hit (1)` + `exp(-dist_km / 14.0) (1)` → **`207D`** → `MLP(207→96→1) → Sigmoid`.
   - **Score final combinado**:
     `blended = clamp(0.54 * rerank_p + 0.30 * cos_p + 0.16 * ent_hit + exact_entity_bonus(0.08), 0.51, 0.99)`.
3. **Aprendizaje Continuo (`/v1/feedback`)**:
   - Recibe valoraciones reales de encuentros (`1..5 ★`) y re-entrena/exporta los `.onnx` incrementales con muestras de feedback (`ChemistryPairSample`).

---

## 4. Sistema de Reconocimiento de Voz y Lanzamiento de Interfaz

### 4.1 Doble Modo de Escucha y Protección contra Cortes
Friend-Wave logra una experiencia fluida de voz mediante dos modos gestionados por estado reactivo:
1. **Escucha Ambiental Hands-Free (`isAmbientListening`)**:
   - Solo se arma si el permiso de micrófono **ya fue concedido**, la vista principal está activa y **no hay modales/overlays abiertos** (`ambientBlockedByOverlay == false`).
   - En reposo el orbe late suave en turquesa; al detectar energía vocal (`micLevel >= 0.36`) o transcripción parcial, cambia a naranja (`isVoiceDetected = true`, `waveExcitation = 0.94`).
   - Auto-rearmado resiliente (`1.1–1.4 s` tras silencio; `2.4 s` tras error, con corta-circuito tras `4` errores consecutivos).
2. **Push-to-Talk Activo (`toggleVoiceInput`)**:
   - Ventana de dictado amplia (`pauseFor = 4.2 s`, `listenFor = 60 s`, `partialResults = true`) para no truncar pausas naturales.
   - **Protección anti-corte prematuro**: si el motor nativo corta en `< 2.4 s` sin una frase significativa (`!hasMeaningfulUtterance`), acumula `committedPrefix` y re-arma la sesión automáticamente hasta 1 vez.
   - **Barge-in limpio**: al iniciar captura detiene inmediatamente cualquier TTS activo; al hablar detiene primero STT y espera `~120 ms` en Android para liberar el `AudioFocus`.

### 4.2 Enrutamiento Determinista para Lanzar la Interfaz (`WaveUiIntentRouter`)
Antes de invocar búsqueda vectorial o LLM, cada transcripción final pasa por un **pipeline de 4 etapas**:
1. **Filtro de calidad + idioma (`ES / DE / EN`)**: descarta ruido/monosílabos no accionables y sincroniza el idioma activo.
2. **Cortafuegos `SafetyProtectionVectorGuard` (`0 ms`)**: bloquea amenazas/acoso/autolesión antes de tocar red o UI.
3. **`WaveUiIntentRouter.resolve(prompt, availableFriends)` (`< 1 ms`, tolerante a typos)**:
   - Orden de precedencia estricto:
     1. `closeOverlay` (*«cierra / zurück / close»*)
     2. `createEvent` (detectado por `WaveEventDraftParser` → lanza `EventComposerModalView` con fecha, tema y ubicación pre-cargados)
     3. `openCalendar` (*«calendario / Kalendar / Kalender / agenda / meine Pläne»*)
     4. `openPersonProfile` (por nombre exacto de amigo conocido o *«persona más cercana a mi mood»*, evaluado **antes** de `openMoodVector`)
     5. `openMoodVector` (*«mi onda / mood / Vektor / Tageswelle»*)
     6. `openProfile` (*«mi perfil / Einstellungen / cambiar voz»*)
     7. `openMap` (*«mapa / Karte / eventos cerca / was läuft heute»*)
     8. `openNearby` (*«quién está cerca / wer ist in der Nähe»*)
     9. `openMatches` (*«mis matches / wer passt zu mir»*)
   - **Despacho seguro en UI**: emite `(pendingUiCommand, uiCommandRevision++)` para que la vista raíz (`RootView` / `WaveyRootView`) consuma el comando exactamente una vez por revisión, limpie overlays previos y bloquee la escucha ambiental mientras el panel está abierto.
4. **Intención Social Abierta (`command == none`)**:
   - Cascada de 4 niveles de resiliencia:
     1. **Motor Neuronal Híbrido** (`/v1/discover` en LAN/Cloud)
     2. **RPC directa Supabase `pgvector(256)`** (`match_complementary_social_intents` + `search_wave_events_and_places`, `~45 ms`, `$0`)
     3. **Edge Function `oral-affinity-test`** (`action: social_assistant`)
     4. **Scorer Local Offline (`WaveLocalAffinityScorer`)** sobre los perfiles cargados en memoria.

### 4.3 Síntesis de Voz y Sincronización Visual del Orbe (60 FPS)
- **Prioridad 1**: **Gemini TTS (`Aoede`, `Puck`, `Leda`, `Kore`)** vía Edge Function (`tts_question`) con caché en RAM *zero-retention* (máx. 20 clips), purga inmediata del archivo temporal y extracción de envolvente RMS cada `50 ms` sobre PCM 24 kHz 16-bit para animar `aiVoiceEnergy (0..1)` en el Orbe.
- **Cortocircuito de cuota (`429`)**: entra en cooldown de `4 min` únicamente ante rechazo explícito de cuota (`quota_exhausted: true`), nunca por timeout puntual.
- **Prioridad 2 (Fallback)**: mejor voz neural/network del SO (voces `network/neural/wavenet` en Android `TextToSpeech`; `AVSpeechSynthesisVoice` Enhanced/Premium en iOS).

### 4.4 Equivalencia 1:1 de APIs Nativas de Voz (Android Kotlin vs. iOS Swift)

Ambos sistemas operativos ofrecen frameworks **100% nativos, gratuitos y *on-device*** que eliminan dependencias pesadas de terceros y habilitan control total de voz:

| Capacidad | Android Nativo (Kotlin) | iOS Nativo (Swift) | Uso en Concept-Wavey |
| :--- | :--- | :--- | :--- |
| **STT *On-Device* Continuo (sin corte de 1 min)** | **API 33+**: `SpeechRecognizer.createOnDeviceSpeechRecognizer(ctx)` + `EXTRA_SEGMENTED_SESSION` (`onSegmentResults()`).<br/>**API 31+**: `isOnDeviceRecognitionAvailable(ctx)`. | **iOS 26+**: `SpeechAnalyzer` + `SpeechTranscriber` + `SpeechDetector` (VAD nativo, `AsyncSequence`, `AssetInventory`).<br/>**iOS 17–18**: `SFSpeechRecognizer` + `requiresOnDeviceRecognition = true`. | Escucha ambiental hands-free y dictado largo sin cortes abruptos ni coste de API. |
| **Vocabulario / Sesgo Contextual** | `RecognizerIntent.EXTRA_BIASING_STRINGS` + `EXTRA_ENABLE_FORMATTING` (API 33+). | `SFSpeechAudioBufferRecognitionRequest.contextualStrings` + `addsPunctuation = true`. | Mejorar precisión en *«Wavey»*, *«Kiez»*, *«Alster»*, *«Kalender»* y nombres de amigos. |
| **Lanzar App / Pantallas desde fuera por Voz** | **App Actions** (`shortcuts.xml`) + **Jetpack `AppFunctions`** (`androidx.appfunctions`) vía Gemini / Google Assistant. | **`AppIntents`** (`AppShortcutsProvider` + `openAppWhenRun = true`) vía Siri, Spotlight y Action Button. | *"Hey Google / Oye Siri, abre el mapa o crea un evento en Wavey"* incluso con la app cerrada. |
| **Cancelación de Eco (*Barge-in*) y RMS 60 FPS** | `AudioRecord` (`VOICE_COMMUNICATION`) + `AcousticEchoCanceler` + `NoiseSuppressor` + `AudioFocusRequest` + `onRmsChanged(rmsdB)`. | `AVAudioEngine` + `inputNode.setVoiceProcessingEnabled(true)` + `AVAudioSession(.voiceChat)` + `AVAudioPlayer.isMeteringEnabled`. | Interrumpir a Wavey hablando sin eco y animar el Orbe en vivo con energía vocal real. |
| **TTS Neural Nativo (Fallback de Gemini TTS)** | `android.speech.tts.TextToSpeech` priorizando voces `network` / `neural` / `wavenet` en `tts.voices`. | `AVSpeechSynthesizer` seleccionando `AVSpeechSynthesisVoice.speechVoices()` con `.quality == .premium` / `.enhanced`. | Voz natural instantánea (`0 ms` red) cuando Gemini TTS está offline o en cooldown `429`. |
| ***Wake-Word* Local en Primer Plano (opcional)** | **MediaPipe Audio Classifier / LiteRT (TFLite)** sobre `AudioRecord` (+ `ForegroundService` de micrófono si es sesión activa). | `SoundAnalysis` (`SNAudioStreamAnalyzer`) + clasificador ligero de **Create ML**. | Detectar *"Hey Wavey"* con mínimo consumo antes de activar el transcriptor completo. |

---

## 5. Diagnóstico de Brechas Actuales en Concept-Wavey (Android & iOS)

| Capacidad | Estado actual en Concept-Wavey (Android & iOS) | Brecha a cerrar |
| :--- | :--- | :--- |
| **Escudo de Seguridad (`0 ms`)** | ✅ Implementado (`SafetyProtectionVectorGuard.kt/.swift`) | Añadir reporte asíncrono opcional a RPC `check_safety_protection_vector`. |
| **STT / TTS básico** | ✅ Implementado (`AndroidVoiceEngine.kt`, `IOSVoiceEngine.swift`) | Falta **escucha ambiental hands-free**, **RMS/micLevel en vivo** para el Orbe, **pausa de dictado 4.2 s**, **anti-corte prematuro**, **caché WAV + cooldown 429** y selección de **voz neural nativa**. |
| **Lanzamiento de UI por Voz** | ❌ No existe `WaveUiIntentRouter` ni `pendingUiCommand` | Implementar `WaveUiIntentRouter` + `WaveEventDraftParser` y conectarlo a `AppRouterViewModel` / `MapCalendarViewModel`. |
| **Vectorización 256D FNV-1a + 12D/6D** | ⚠️ Solo existe `ResonanceCalculator` por tags + `OralAffinityResult` 12D→5D | Implementar `WaveIntentTokenizer` (256D FNV-1a alineado con SQL), `WaveLocalAffinityScorer` y persistencia de `mood_12d` + `wave_6d` + `habit_grid`. |
| **Cliente Red Neuronal Híbrida** | ❌ No existe cliente para `:8090` / Cloud Neural API | Crear `WaveNeuralEngineClient` (`/v1/discover`, `/v1/encode`, `/v1/feedback`) + auto-descubrimiento LAN / endpoint productivo. |
| **Esquema `pgvector(256)` en Supabase `boheeokrscxqkxlppnjn`** | ❌ Solo existen las 8 tablas base de Wavey (sin `social_intents`, `pgvector`, ni RPCs vectoriales) | Crear migración SQL `wavey_vector_affinity_and_neural_rpc.sql` habilitando `pgvector`, `postgis`, tablas vectoriales, índices HNSW y RPCs. |

---

## 6. Guía de Implementación Paso a Paso (Android & iOS)

### Fase 1 — Migración Supabase (`boheeokrscxqkxlppnjn`) + Edge Functions
Crear una migración compartida en ambos repos (`supabase/migrations/<timestamp>_wavey_vector_affinity.sql`):
1. Habilitar extensiones `vector` y `postgis` en esquema `extensions`.
2. Añadir columnas a `public.wavey_profiles`:
   - `oral_affinity_vector extensions.vector(12)`
   - `wave_6d DOUBLE PRECISION[6]`
   - `habit_grid JSONB` (`6×7×4`)
   - `profile_semantic_vec extensions.vector(256)`
3. Crear tablas con RLS estricta (`auth.uid() = user_id`):
   - `public.wavey_social_intents` (`self_vec vector(256)`, `seek_vec vector(256)`, `event_seek_vec vector(256)`, `wave_6d`, `mood_12d`, `location geography(Point, 4326)`, `expires_at`, índices **HNSW** `vector_cosine_ops` y **GIST**).
   - `public.wavey_encounter_ratings` (`rater_id`, `rated_user_id`, `resonance_score 1..5`) para alimentar `LightGCN-Lite`.
   - `public.wavey_oral_sessions` (historial de entrevistas 5 turnos).
4. Crear funciones SQL:
   - `public.compute_wave_fnv256_vec(p_concepts, p_tokens, p_mood_12d)` (paridad bit-a-bit con Kotlin y Swift).
   - `public.match_complementary_social_intents(...)` (scoring cruzado `z_seek_A <=> z_self_B` + `z_seek_B <=> z_self_A` + `wave_6d` + PostGIS).
   - `public.search_wave_events_and_places(...)`.
5. Desplegar Edge Function `oral-affinity-test` en `boheeokrscxqkxlppnjn` con secretos `GEMINI_API_KEY`.

### Fase 2 — Capa Core Pura (`wavey-core` / `WaveyCore`, `<= 300` líneas por archivo)
Crear los siguientes módulos puros (testeables con `./gradlew :wavey-core:test` y `swift test`):

| Módulo | Ruta Android (`wavey-core/.../core/friendwave/`) | Ruta iOS (`Sources/WaveyCore/FriendWave/`) | Responsabilidad |
| :--- | :--- | :--- | :--- |
| **Tokenizador 256D** | `WaveIntentTokenizer.kt` | `WaveIntentTokenizer.swift` | Léxico canónico `ES/DE/EN`, entidades distintivas y proyección FNV-1a `256D` + `6D` + `12D` (`< 1 ms`). |
| **Enrutador UI Voz** | `WaveUiIntentRouter.kt` | `WaveUiIntentRouter.swift` | Clasificador determinista de comandos (`openMap`, `openCalendar`, `openPersonProfile`, `openMoodVector`, `openProfile`, `openNearby`, `openMatches`, `createEvent`, `closeOverlay`) + `WaveEventDraftParser`. |
| **Scorer Local** | `WaveLocalAffinityScorer.kt` | `WaveLocalAffinityScorer.swift` | Ranking offline por similitud coseno `256D` + conceptos + entidades + distancia + modo grupo/solo. |
| **Cliente Neuronal** | `WaveNeuralEngineClient.kt` | `WaveNeuralEngineClient.swift` | Cliente HTTP hacia `Friend-Wave-Neural-Engine` (`/health`, `/v1/discover`, `/v1/encode`, `/v1/feedback`) con timeout corto (`3.5–5.5 s`) y respaldo automático a Supabase RPC. |
| **Resonancia Unificada** | Actualizar `ResonanceCalculator.kt` | Actualizar `ResonanceCalculator.swift` | Sustituir cálculo solo por tags por combinación de `vector_12d` + `self_vec`/`seek_vec` 256D + `wave_6d`. |

### Fase 3 — Motor de Voz Avanzado y Lanzamiento de UI (Android & iOS)

#### En Concept-Wavey-Android (`wavey-ui/.../ui/assistant/` y `navigation/`)
1. **Mejorar `AndroidVoiceEngine.kt`** (extraer helpers de caché/RMS a `AndroidVoiceAudioMetrics.kt` para mantener `<= 300` líneas):
   - Conectar `onRmsChanged(rmsdB)` a `onSoundLevel: (Float) -> Unit` normalizando `((rmsdB + 2f) / 12f).coerceIn(0.05f, 1f)`.
   - Configurar `EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS = 4200L` y `EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS = 3200L` en `RecognizerIntent`.
   - Gestionar `AudioManager` / `AudioFocusRequest` con pausa de `120 ms` al pasar de micrófono a reproducción de voz.
   - Seleccionar automáticamente voces `network` / `neural` / `wavenet` en `TextToSpeech.voices` como fallback de Gemini TTS.
   - Implementar caché LRU en RAM (`LruCache<String, ByteArray>(20)`) + envolvente RMS de `50 ms` sobre PCM WAV para `aiVoiceEnergy`.
   - Verificar permisos en `AndroidManifest.xml`: `RECORD_AUDIO`, `INTERNET`, `ACCESS_NETWORK_STATE` y `<queries>` para `android.speech.RecognitionService`.
2. **Escucha Ambiental y Comandos UI (`FriendWaveVoiceActions.kt` + `RootView.kt` / `RootOverlays.kt`)**:
   - Añadir `pendingUiCommand`, `uiCommandRevision`, `isAmbientListening`, `isVoiceDetected`, `micLevel`, `aiVoiceEnergy`, `ambientBlockedByOverlay`.
   - Usar `LaunchedEffect(friendWaveVM.uiCommandRevision)` en `RootView.kt` para disparar las rutas de `AppRouterViewModel` (`AppRoute.MAP`, `AppRoute.PROFILE`, `AppRoute.DISCOVERY`, `mapVM.composerOpen = true`, `mapVM.calendarExpandedTop = true`) y suspender escucha ambiental cuando cualquier modal/compositor esté abierto.

#### En Concept-Wavey-IOS (`Sources/WaveyUI/Assistant/` y `Navigation/`)
1. **Mejorar `IOSVoiceEngine.swift`** (mantener `<= 300` líneas; extraer cálculo RMS/caché a `IOSVoiceAudioMetrics.swift` si supera 260 líneas):
   - En el `installTap` de `AVAudioEngine`, calcular RMS en dB normalizado (`0.0..1.0`) y emitir `onSoundLevel(Float)` para animar el Orbe.
   - Añadir temporizador de silencio configurable (`4.2 s`) en modo dictado (`SFSpeechAudioBufferRecognitionRequest.taskHint = .dictation`) y soporte de `requiresOnDeviceRecognition` cuando esté disponible.
   - Implementar caché RAM WAV (`NSCache` / diccionario LRU de 20 clips) + envolvente RMS cada `50 ms` sobre PCM 24 kHz para `aiVoiceEnergy`.
   - En `speakNative`, priorizar `AVSpeechSynthesisVoice.speechVoices()` con `.quality == .premium` o `.enhanced`.
   - Verificar permisos en `Info.plist`: `NSMicrophoneUsageDescription` y `NSSpeechRecognitionUsageDescription`.
2. **Escucha Ambiental y Comandos UI (`FriendWaveVoiceOrchestrator.swift`)**:
   - Añadir `isAmbientListening`, `isVoiceDetected`, `micLevel`, `aiVoiceEnergy`, `pendingUiCommand`, `uiCommandRevision`.
   - En `WaveyRootView` (`RootView.swift` / `EventComposerRouteMotionViews.swift`), observar `uiCommandRevision` y ejecutar la navegación nativa (`openMap`, `openCalendar`, `createEvent`, `openPersonProfile`, `openProfile`, `openMoodVector`, `closeOverlay`).

### Fase 4 — Despliegue Productivo e Inferencia On-Device (Roadmap)
1. **Corto plazo (Desarrollo y Beta)**:
   - Ejecutar `Friend-Wave-Neural-Engine` en contenedor Docker/Cloud (GPU o CPU ONNX) detrás de HTTPS + JWT de Supabase, manteniendo auto-descubrimiento LAN `:8090` solo en builds `DEBUG`.
   - Conectar el cierre de encuentros en Concept-Wavey (`MeetingsView`) con `POST /v1/feedback` + `wavey_encounter_ratings` para activar el refinamiento **LightGCN-Lite** real.
2. **Mediano plazo (On-Device Nativo en Móvil)**:
   - Ejecutar `wave_chemistry_v2.onnx` (`~2.4 MB`) y `wave_reranker_v2.onnx` (`~0.6 MB`) con `onnxruntime-android` (**NNAPI / XNNPACK**) en Android y convertirlos con `coremltools` a `.mlpackage` (**Core ML / Apple Neural Engine**) en iOS.
   - Para Capa 1 (`multilingual-e5-small`), mantener ejecución en servidor/edge por tamaño (`~118 MB` INT8) o descargar bajo demanda (*Play Feature Delivery* en Android / *On-Demand Resources* en iOS) para modo 100% offline.

---

## 7. Checklist de Validación y Pruebas

- [ ] **Paridad Vectorial 256D**: Test unitario en Kotlin (`wavey-core:test`) y Swift (`WaveyCoreTests`) verificando que `"quiero tomar unas cañas hoy"`, `"Feierabendbier im Biergarten"` y `"craft beer after work"` producen coseno `> 0.85` y coinciden con `compute_wave_fnv256_vec` en PostgreSQL (tolerancia `< 1e-5`).
- [ ] **Paridad de Enrutamiento UI por Voz**: Pruebas unitarias multilingües (`ES / DE / EN`, incluyendo typos como *«Kalendar»*) para los 9 comandos de `WaveUiIntentRouter`, asegurando que *«persona más cercana a mi mood»* resuelva `openPersonProfile` y no `openMoodVector`, y que *«creemos un evento de café»* delegue al compositor.
- [ ] **Seguridad 0 ms**: Verificar que prompts bloqueados por `SafetyProtectionVectorGuard` nunca llamen al motor neuronal ni lancen navegación.
- [ ] **Ciclo de Audio y Latencia**: Probar transición `escucha ambiental → comando UI → bloqueo de micrófono en overlay → cierre → re-armado automático`, además de cooldown `429` de Gemini TTS con fallback instantáneo a voz neural nativa.
- [ ] **Calidad de Código**: Confirmar que todos los archivos nuevos `.kt` y `.swift` respeten `<= 300` líneas y la organización *feature-first*.
