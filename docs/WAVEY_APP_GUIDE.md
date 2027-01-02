---
title: "Wavey — Guía Maestra de Arquitectura, Componentes y Archivos"
subtitle: "Mapa completo del proyecto (Android · iOS · Supabase)"
author: "Documentación técnica del proyecto Concept-Wavey"
date: "2027-01-01"
lang: es
geometry: "margin=1.9cm"
fontsize: 10pt
colorlinks: true
linkcolor: NavyBlue
urlcolor: TealBlue
toc: true
toc-depth: 3
---

# 1. Visión general: ¿Cómo funciona Wavey en 1 minuto?

**Wavey** es una aplicación social hiperlocal para encuentros reales (IRL) construida en **dos repositorios nativos espejo** que comparten exactamente la misma arquitectura, los mismos nombres de dominio y el mismo backend en **Supabase** (`boheeokrscxqkxlppnjn`):

- **Android**: `Concept-Wavey-Android` (Kotlin + Jetpack Compose + Material 3 + Google Maps Compose).
- **iOS**: `Concept-Wavey-IOS` (Swift + SwiftUI + MapKit).
- **Backend compartido**: Supabase (PostgreSQL + Auth + PostgREST + Storage + RLS + RPCs `SECURITY DEFINER` + Edge Functions).

Regla de oro del proyecto: **organización por funcionalidad (*Feature-First*)** y archivos pequeños (máximo ~300 líneas por archivo) para que cada responsabilidad viva en un lugar fácil de encontrar.

## Las 4 capas de la arquitectura

```text
+-------------------------------------------------------------------+
| 1. APP ENTRYPOINT (app/ en Android | WaveyApp/ en iOS)            |
|    Arranque, tema raíz, inyección de dependencias y Deep Links    |
+---------------------------------+---------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
| 2. CAPA UI / PRESENTACIÓN (wavey-ui/ | WaveyUI/)                  |
|    Vistas (Compose / SwiftUI) + ViewModels (estado observable)    |
|    Regla: las vistas NUNCA hacen HTTP ni SQL directamente.        |
+---------------------------------+---------------------------------+
                                  | llama acciones del ViewModel
                                  v
+-------------------------------------------------------------------+
| 3. CAPA CORE / DOMINIO Y DATOS (wavey-core/ | WaveyCore/)         |
|    - Modelos puros (Person, MapEvent, Friendship, UserProfile...) |
|    - Contratos / Interfaces (PersonRepository, SocialGraphRepo..) |
|    - Lógica pura (ResonanceCalculator, AuthFormValidator, Guard)  |
|    - Implementaciones de datos:                                   |
|        * Postgres*Repository  -> habla con Supabase vía REST/RPC  |
|        * InMemory*Store       -> modo offline / pruebas unitarias |
|    - AppContainer (DI): decide qué implementación inyectar        |
+---------------------------------+---------------------------------+
                                  | HTTPS (PostgREST / RPC / Auth / Storage)
                                  v
+-------------------------------------------------------------------+
| 4. BACKEND SUPABASE (supabase/)                                   |
|    - PostgreSQL + Row Level Security (RLS)                        |
|    - Funciones SQL atómicas SECURITY DEFINER (send_wave, etc.)    |
|    - Storage bucket `avatars`                                     |
|    - Edge Function `delete-account` (borrado DSGVO / App Store)   |
+-------------------------------------------------------------------+
```

## Diccionario rápido: Android (Kotlin) vs. iOS (Swift)

Si vienes de un repositorio y saltas al otro, usa esta tabla para orientarte al instante:

| Concepto | Android (Concept-Wavey-Android) | iOS (Concept-Wavey-IOS) |
|---|---|---|
| Punto de entrada | `app/.../MainActivity.kt` | `Sources/WaveyApp/WaveyApp.swift` |
| Contenedor de dependencias | `WaveyAppContainer` (`AppContainer.kt`) | `AppContainer` (`AppContainer.swift`) |
| Contrato / Interfaz | `interface SocialGraphRepository` | `protocol SocialGraphRepository` |
| Estado reactivo en ViewModel | `@Stable class` + `mutableStateOf(...)` | `@Observable @MainActor class` |
| Operaciones asíncronas | `suspend fun` + `CoroutineScope` | `async throws` + `Task { ... }` |
| Concurrencia segura | `Mutex` + `withLock { ... }` | `actor` |
| Motor UI | `@Composable fun ...` (Jetpack Compose) | `struct ...: View` (SwiftUI) |
| Mapa nativo | `GoogleMap` (`RealAndroidMapView.kt`) | `Map` / MapKit (`RealIOSMapView.swift`) |
| Serialización JSON | `@Serializable` (`kotlinx.serialization`) | `Codable` (`JSONEncoder/Decoder`) |

---

# 2. Ciclo de vida, navegación y los 7 ViewModels globales

## Arranque de la app

1. **Entrada** (`MainActivity.kt` / `WaveyApp.swift`):
   - Lee la configuración de Supabase (`FriendWaveSupabaseConfig`).
   - Verifica que nunca se haya incrustado una clave `service_role` (`validateBootSafety`).
   - Instancia `WaveyAppContainer` en modo `DatabaseBackendMode.Supabase` (o `InMemory` en tests).
   - Captura Deep Links entrantes (`wavey://invite/<token>` o `https://wavey.app/invite/<token>`).
2. **Autenticación** (`WaveyAuthView`):
   - Si no hay sesión ni modo invitado, muestra Login / Registro 18+ (con consentimiento AGB/DSGVO) / Recuperación de contraseña o Exploración sin cuenta.
   - Al entrar con éxito, entrega la sesión (`SupabaseSession`) a `WaveyRootView`.
3. **Shell principal** (`WaveyRootView`):
   - Mantiene vivos los **7 ViewModels globales** de la app y sincroniza sus estados.
   - Renderiza la pantalla activa según `router.activeRoute`, más dos capas flotantes globales:
     - `RootOverlays`: detalle de evento, creador de eventos (con píldora de borrador) y toasts.
     - `RootBottomSheets`: todos los modales/sheets de perfil, amistad, QR, reportes, voz e identidad.

## Los 7 ViewModels de la aplicación

| ViewModel | Archivo (Android) | Responsabilidad principal |
|---|---|---|
| `AppRouterViewModel` | `navigation/AppRouterViewModel.kt` | Ruta activa (`AppRoute`), modo claro/oscuro, tags de onda, flags de apertura de todos los modales y mensajes toast. |
| `DiscoveryViewModel` | `discovery/DiscoveryViewModel.kt` | Lista de personas cercanas (`Person`), cálculo de resonancia 5D, filtros de búsqueda, ocultado de usuarios bloqueados y detalle de persona. |
| `MapCalendarViewModel` | `map/MapCalendarViewModel.kt` | Lugares (`MapPlace`), eventos (`MapEvent`), cámara del mapa, filtros de capa, calendario por día, borrador del creador de eventos y trazado de rutas. |
| `MeetingsViewModel` | `meetings/MeetingsViewModel.kt` | Encuentros aceptados (`AcceptedMeeting`), filtros (Hoy / Próximos / Verificados) y flujo de vídeo-verificación. |
| `ProfileHubViewModel` | `profile/ProfileHubViewModel.kt` | Perfil del usuario actual (`UserProfile`), edición pública, subida de foto de avatar a Supabase Storage, idioma y borrado de cuenta. |
| `FriendWaveViewModel` | `assistant/FriendWaveViewModel.kt` | Sesión Supabase, Test Oral de Afinidad (preguntas -> vector 5D), asistente social por voz, TTS/STT nativo, privacidad y Safety Shield. |
| `SocialGraphViewModel` | `social/SocialGraphViewModel.kt` | Grafo social real: amistades (`friendships`), solicitudes entrantes/salientes, envío/respuesta de *Welle*, QR invites, bloqueos y reportes. |

## Rutas principales (`AppRoute`)

- `HOME`: Pantalla inicial con el orbe animado (`WaveOrbCanvasView`), barra de impulsos/búsqueda y accesos rápidos (incluyendo badge de solicitudes de amistad).
- `MAP`: Mapa interactivo real (`Map3DView` + `RealAndroidMapView` / `RealIOSMapView`) con pines, buscador de direcciones, dock de calendario y planificador de rutas.
- `DISCOVERY`: Lista de personas compatibles cercanas (`DiscoveryListView`) y detalle de perfil (`UserProfileDetailView`).
- `MEETINGS`: Encuentros confirmados (`AcceptedMeetingsView`) y verificación por vídeo (`VideoVerificationModalView`).
- `HUB`: Panel de actividad y medallas (`HubView` + `FriendWaveHubCard`).
- `PROFILE`: Pasaporte de perfil (`ProfilePassView`), gráfico de resonancia, ajustes, documentos legales (Impressum/DSGVO), cuentas bloqueadas y borrado de cuenta.
- `CALENDAR`: Vista de calendario inteligente (`SmartCalendarView`).

---

# 3. Flujos de negocio clave (paso a paso)

## A. Login y Registro 18+
1. El usuario escribe sus datos en `LoginComponent` o `RegisterComponent`.
2. `AuthFormValidator` valida email, contraseña (>= 8 caracteres), nombre, edad >= 18 y checkboxes de AGB/DSGVO.
3. `WaveyAuthViewModel` llama a `SupabaseAuthService` (`/auth/v1/token` o `/auth/v1/signup`).
4. Al recibir el `accessToken`, `WaveyRootView` ejecuta `load()` en todos los ViewModels para hidratar datos reales desde Supabase.

## B. Crear un evento o ruta en el mapa
1. Desde `Map3DView` o `SmartCalendarView` se abre `EventComposerModalView` (animado con `EventCreatorMorphContainer`).
2. El usuario elige portada/foto, fecha/hora, tema (estático o deporte con ruta dinámica), lugar o ruta en mapa, horario opcional (`ZEITPLAN`) e invitados reales (`socialGraphVM.acceptedFriends(...)`).
3. Al pulsar cerrar (`X`), el modal se pliega a una píldora flotante de borrador (*Draft Pill*).
4. Al publicar, `MapCalendarSubmitActions` filtra cualquier usuario bloqueado, persiste el evento mediante `EventRepository` (`PostgresWaveyRepository`) y coloca el pin en el mapa.

## C. Grafo social, QR y Trust & Safety (Welle)
1. **Máquina de estados** (`resolveSocialRelation` en `SocialGraphModels`):
   - `None` -> pulsar *Welle senden* -> llama RPC `send_wave` -> `PendingOutgoing` (o directamente `Accepted` si la otra persona ya había enviado una *Welle*).
   - `PendingIncoming` -> pulsar *Annehmen* / *Ablehnen* -> llama RPC `respond_wave`.
   - `Accepted` -> aparece en *Freunde*, habilita *FREUNDE EINLADEN* en eventos y permite *Verbindung lösen* (`DELETE friendships`).
   - `Blocked` -> llama RPC `block_user` (elimina amistad previa + inserta bloqueo). `DiscoveryViewModel.filteredPeople` oculta automáticamente cualquier ID bloqueado.
2. **Invitación por QR**:
   - `QrInviteSheetView` solicita un token a `create_qr_invite_token` y dibuja el código QR con `ZXing`.
   - Otro usuario escanea el QR con Google Play Services Code Scanner (o abre el deep link `wavey://invite/<token>`), `InviteLinkParser` valida el dominio/formato y `redeem_qr_invite` crea la amistad `ACCEPTED` en una transacción atómica.
3. **Reportes**:
   - `ReportTargetSheet` (perfiles) o botón *Event melden* (`EventDetailSheetView`) inserta un registro en `user_reports` y opcionalmente bloquea al usuario.

## D. Edición de perfil, foto y borrado de cuenta
1. `ProfilePassView` activa el modo edición en `ProfileHubViewModel`.
2. Al seleccionar una nueva foto, `AvatarImageCompressor` reduce y comprime la imagen a JPEG y `SupabaseStorageService` la sube al bucket `avatars/<auth_user_id>/avatar.jpg`.
3. `ProfileRepository.updateProfile` guarda los cambios en la tabla `profiles`.
4. En `ProfileSettingsCard`, el botón *Konto löschen* abre `AccountDeletionDialog`, que invoca la Edge Function `delete-account` con el JWT del usuario para eliminar la cuenta de `auth.users` y todos sus datos por cascada.

---

# 4. Backend Supabase (`supabase/`)

Ambos repositorios mantienen una copia sincronizada de la carpeta `supabase/`:

| Archivo | Qué define |
|---|---|
| `supabase/migrations/20261227195810_wavey_initial_schema_and_seed.sql` | Esquema base: `profiles`, `identity_verifications`, `personality_vectors`, `places`, `events`, `meetings`, índices y datos semilla de Hamburgo. |
| `supabase/migrations/20261229163723_profile_storage_18plus_and_account_deletion.sql` | Columnas de consentimiento 18+ y DSGVO en `profiles`, bucket público `avatars` con políticas RLS de escritura por propietario y limpieza de cuenta. |
| `supabase/migrations/20261229182607_social_graph_qr_and_safety.sql` | Tablas `friendships` (con índice único canónico `LEAST/GREATEST`), `invite_tokens`, `user_blocks` y `user_reports`. |
| `supabase/migrations/20261229183504_social_graph_rls_policies.sql` | Políticas Row Level Security (RLS) para que cada usuario solo lea sus relaciones, sus tokens y sus bloqueos, y escriba únicamente mediante RPCs autorizadas. |
| `supabase/migrations/20261229184545_social_graph_security_definer_rpcs.sql` | Funciones atómicas Postgres `SECURITY DEFINER`: `has_block_between`, `send_wave`, `respond_wave`, `create_qr_invite_token`, `redeem_qr_invite` y `block_user`, más sus `GRANT EXECUTE`. |
| `supabase/functions/delete-account/index.ts` | Edge Function en Deno/TypeScript que verifica el JWT del solicitante, elimina archivos del bucket `avatars` y borra al usuario vía Admin API (`auth.admin.deleteUser`). |

---

# 5. Catálogo completo de archivos: `wavey-core` / `WaveyCore`

Esta capa **no depende de Android UI ni de SwiftUI**: es pura lógica de negocio, modelos y acceso a datos.

## 5.1 Inyección de dependencias (`di/`)
- **`AppContainer.kt` / `AppContainer.swift`**: Define `DatabaseBackendMode` (`InMemory`, `LocalPostgres`, `Supabase`) y construye/expone todos los repositorios y servicios de la app (`personRepository`, `placeRepository`, `eventRepository`, `meetingRepository`, `profileRepository`, `socialGraphRepository`, `authService`, `avatarStorageService`, `friendWaveService`, `resonanceCalculator`, `searchIntentParser`).

## 5.2 Autenticación (`auth/`)
- **`AuthFormValidator.kt` / `.swift`**: Reglas puras de validación para `Login`, `Register` (incluye comprobación >= 18 años y consentimientos AGB/DSGVO) y `Reset`.

## 5.3 Capa de datos y red (`data/`)
- **`AuthSessionGuard.kt` / `.swift`**: Helper centralizado que exige sesión autenticada activa (evita duplicar validaciones de sesión en cada método de repositorio).
- **`PostgresPostgRESTClient.kt` / `.swift`**: Cliente HTTP ligero para PostgREST y Supabase RPC (`get`, `post`, `postMinimal`, `patch`, `delete`, `rpc`, `rpcVoid`) con manejo tipado de errores (`DatabaseClientError`).
- **`PostgresRowDtos.kt`** *(en iOS integrado en `PostgresRepositories.swift` y `PostgresRepositories+Profile.swift`)*: DTOs serializables que mapean nombres de columnas SQL (`snake_case`) a modelos de dominio (`camelCase`).
- **`PostgresRepositories.kt` / `.swift`**: Implementación real en Supabase de `PersonRepository`, `PlaceRepository`, `EventRepository`, `MeetingRepository` y `ProfileRepository`.
- **`PostgresSocialGraphRepository.kt` / `.swift`**: Implementación real en Supabase de `SocialGraphRepository` (llamadas a `friendships`, `user_blocks`, `user_reports` y a las 5 RPCs `SECURITY DEFINER`).
- **`InMemoryRepositories.kt` / `.swift`**: Almacén en memoria para modo offline / pruebas de lugares, personas, eventos y perfil.
- **`InMemorySocialGraphStore.kt` / `.swift`**: Implementación thread-safe (`Mutex` en Kotlin / `actor` en Swift) del grafo social para tests unitarios, sin perfiles hardcodeados.
- **`SeedPeopleData.kt` / `.swift`** y **`SeedEventsData.kt` / `.swift`**: Datos iniciales de ejemplo y galerías curadas para entorno local/preview.

## 5.4 Descubrimiento y resonancia (`discovery/`)
- **`Person.kt` / `.swift`**: Modelos `Person`, `PersonalityAxis`, `PersonalityVector` (5 dimensiones) e `IdentityVerification` (sellos comunitarios).
- **`Match.kt` / `.swift`**: Modelos `MatchTag` y `HighPrecisionMatch`.
- **`DiscoveryContracts.kt` / `.swift`**: Interfaces `PersonRepository` y `ResonanceCalculating`.
- **`ResonanceCalculator.kt` / `.swift`**: Algoritmo que calcula el porcentaje de compatibilidad (82%–99%) y sintetiza un retrato breve a partir del vector 5D.

## 5.5 Grafo social, QR y seguridad (`social/`)
- **`SocialGraphModels.kt` / `.swift`**: Modelos `Friendship`, `FriendshipStatus`, `FriendshipOrigin`, `FriendInviteToken`, `ReportTargetType`, `ReportReason`, `SocialRelationState` y la función pura `resolveSocialRelation(...)`.
- **`SocialGraphContracts.kt` / `.swift`**: Interfaces segregadas `FriendshipRepository`, `QrInviteRepository`, `SafetyRepository` y la fachada `SocialGraphRepository`.
- **`InviteLinkParser.kt` / `.swift`**: Parsea y valida enlaces `https://wavey.app/invite/<token>`, `wavey://invite/<token>` o tokens directos, rechazando dominios externos o tokens malformados.

## 5.6 Mapa, encuentros, perfil, búsqueda y compartidos
- **`map/PlaceAndEvent.kt` / `.swift`**: `GeoCoordinate`, `RouteWaypoint`, `EventScheduleItem`, `MapPlace`, `MapEvent`, `KiezNeighborhood` y `MapLayerFilter`.
- **`map/MapContracts.kt` / `.swift`**: Interfaces `PlaceRepository` y `EventRepository`.
- **`meetings/Meeting.kt` & `MeetingContracts.kt`**: `AcceptedMeeting`, `MeetingKind` y `MeetingRepository`.
- **`profile/UserProfile.kt` & `ProfileContracts.kt`**: `UserProfile`, `KiezMedal` y `ProfileRepository`.
- **`search/SearchContracts.kt` & `SearchIntentParser.kt`**: Interpreta texto libre o dictado por voz en acciones (`CreateSpontan`, `OpenMapFilter`, `OpenProfile`, `OpenMeetings`, `OpenMatches`, `ShowHint`).
- **`shared/ReactionStamp.kt` / `.swift`**: Catálogo de emojis analógicos (`AnalogEmojiID`) y sellos planos (`FlatStampKind`).

## 5.7 Inteligencia FriendWave, Auth y Storage (`friendwave/`)
- **`FriendWaveSupabaseConfig.kt` / `.swift`**: URL, publishable key y guardia `validateBootSafety()` que bloquea cualquier JWT con rol `service_role`.
- **`FriendWaveContracts.kt` / `.swift`**: Interfaces `SupabaseAuthProviding` y `FriendWaveIntelligenceProviding`.
- **`FriendWaveModels.kt`** *(en iOS dividido en `FriendWaveModels.swift` + `FriendWaveAssistantModels.swift`)*: `SupabaseSession`, preguntas/respuestas del test oral, resultados del asistente, opciones de voz y configuración de visibilidad.
- **`SupabaseAuthService.kt` / `.swift`**: Login, registro, recuperación de contraseña, cierre de sesión, borrado de cuenta (`delete-account`) y traducción de errores a mensajes amigables en alemán.
- **`SupabaseStorageService.kt` / `.swift`**: Subida de avatares al bucket `avatars` de Supabase Storage y resolución de URL pública.
- **`FriendWaveEdgeTransport.kt` + `FriendWaveSupabaseService.kt`** *(en iOS `+Voice.swift`)*: Llamadas a Edge Functions de afinidad oral, asistente social, TTS y fallback local cuando no hay conexión.
- **`SafetyProtectionVectorGuard.kt` / `.swift`**: Filtro local de seguridad que bloquea contenido dañino/ilegal en prompts e intenciones y permite actividades consensuadas/deportivas.

## 5.8 Tests unitarios (`wavey-core/src/test` | `Tests/WaveyCoreTests`)
- **`WaveyCoreTests`**: Prueba `ResonanceCalculator`, `SearchIntentParser`, `InMemoryDataStore`, `PostgresEndpointConfig`, `FriendWaveSupabaseConfig` y `SafetyProtectionVectorGuard`.
- **`AuthFormValidatorTests`**: Prueba login, registro 18+, consentimientos obligatorios y recuperación.
- **`SocialGraphTests`**: Prueba `InviteLinkParser`, `resolveSocialRelation` y `InMemorySocialGraphStore` (match mutuo, bloqueo y errores sin sesión).

---

# 6. Catálogo completo de archivos: `app` y `wavey-ui` / `WaveyUI`

## 6.1 Punto de entrada (`app/` | `WaveyApp/`)
- **`AndroidManifest.xml`**: Permisos de red/ubicación/audio, API key de Google Maps, `launchMode="singleTop"` y `<intent-filter>` para deep links `wavey://invite/` y `https://wavey.app/invite/`.
- **`MainActivity.kt` / `WaveyApp.swift`**: Inicializa `WaveyAppContainer`, captura deep links (`captureInviteDeepLink` en `onCreate` y `onNewIntent`) y monta la raíz de la app.

## 6.2 Navegación y estructura global (`navigation/`)
- **`AppRouterViewModel.kt` / `.swift`**: Estado central de navegación (`AppRoute`), tema claro/oscuro, apertura de modales y toasts.
- **`RootView.kt` / `.swift`** *(en iOS también `RootView+Routes.swift`)*: Orquestador raíz. Conecta los 7 ViewModels, decide qué pantalla mostrar y consume `pendingInviteToken` para canjear invitaciones QR automáticamente.
- **`RootOverlays.kt`** *(Android)*: Capas flotantes sobre cualquier pantalla: `EventDetailSheetView`, `EventComposerModalView` con píldora de borrador (`hasDraftPill`) y banner de toasts.
- **`RootBottomSheets.kt`** *(Android)*: Todos los diálogos/sheets modales: detalles de usuario, Top Match, desglose de sellos, verificación por vídeo, medallas, test oral, voz, `FriendsInboxView`, `QrInviteSheetView`, `ReportTargetSheet`, `BlockConfirmationDialog` y `BlockedUsersSheet`.
- **`InteriorHeaderView.kt` / `.swift`**: Cabecera estándar en pantallas interiores con botón atrás, título, acceso a `FriendsInboxView` (con badge de solicitudes) y botón de tema/perfil.
- **`WaveyDebugLog.kt`** *(Android)*: Logger estructurado (`WaveyDebugLog.d/i/w/e`) para filtrar eventos en Logcat de Android Studio.

## 6.3 Autenticación y Onboarding (`auth/`)
- **`WaveyAuthViewModel.kt` / `.swift`**: Controla las etapas (`Auth`, `Connecting`, `Discover`) y el formulario reactivo.
- **`WaveyAuthView.kt` / `.swift`**: Pantalla contenedora de autenticación con fondo animado `PulseArt`.
- **`LoginComponent.kt` / `.swift`**: Formulario de inicio de sesión y recuperación de contraseña.
- **`RegisterComponent.kt` / `.swift`**: Formulario de registro con edad (18+) y casillas de consentimiento AGB/DSGVO.
- **`AuthFormFields.kt` & `AuthControls.kt`**: Campos de texto estilizados, selector Login/Registro, botón principal, banners de estado y pie de acciones.
- **`PulseArt.kt` & `ConnectionScreen.kt`**: Fondo orgánico animado y pantalla de transición al conectar.
- **`DiscoverScreen.kt`, `DiscoverActivityCard.kt`, `DiscoverActivities.kt`**: Vista previa de actividades para usuarios que pulsan "Explorar sin cuenta".

## 6.4 Inicio (`home/`)
- **`HomeView.kt` / `.swift`**: Pantalla principal centrada en el orbe interactivo, barra de impulsos y accesos rápidos.
- **`HomeHeaderComponents.kt`** *(en iOS `HomeView+QuickAccessAndInput.swift`)*: Barra superior con selector de ubicación, botón de amigos/solicitudes con badge rojo/dorado, tema y perfil.
- **`HomeBottomInputBar.kt`**: Barra inferior de texto/voz para escribir impulsos (p. ej. "Kaffee heute") y cuadrícula de accesos rápidos.
- **`WaveOrbCanvasView.kt` / `.swift`**: Orbe generativo en Canvas que reacciona al estado de la onda.
- **`PickerModalsView.kt` / `.swift`**: Modales para ajustar los tags de tu onda (*WaveTune*) y cambiar de barrio/ubicación.

## 6.5 Mapa, rutas y creador de eventos (`map/`)
Este es el módulo más rico visualmente. Está dividido en 4 sub-bloques claros:

- **Estado y servicios del mapa**:
  - `MapCalendarViewModel.kt` (+ `MapCalendarComposerActions.kt`, `MapCalendarFocusActions.kt`, `MapCalendarRouteActions.kt`, `MapCalendarScheduleActions.kt`, `MapCalendarSubmitActions.kt`; en iOS `MapCalendarViewModel.swift` + `+Composer.swift` + `+Route.swift`): Todo el estado del mapa, calendario, borrador del evento y planificación de rutas.
  - `GeoLocationSearchService.kt` / `.swift`: Búsqueda y autocompletado de direcciones/lugares reales.
  - `SmartStreetRouteService.kt` / `.swift`: Generación de variaciones de rutas a pie/running/trail siguiendo calles reales.
- **Mapa real y controles**:
  - `Map3DView.kt` / `.swift`: Pantalla completa del mapa combinando el mapa nativo, barra de búsqueda, controles laterales, dock inferior y banner de rutas.
  - `RealAndroidMapView.kt` + `RealAndroidMapHelpers.kt` (en iOS `RealIOSMapView.kt` + `+Pins.swift`): Integración con Google Maps Compose / MapKit, renderizado de polilíneas de ruta y pines interactivos.
  - `MapPinViews.kt`: Pines visuales de personas, eventos activos, waypoints de ruta, borrador y resultados de búsqueda.
  - `Map3DOverlayControls.kt`, `MapSearchDropdownView.kt`, `MapRoutePlannerBannerView.kt`, `MapRouteWaypointCard.kt`: Controles flotantes, desplegable de búsqueda y tarjetas de waypoints.
- **Dock y calendario expandido sobre mapa**:
  - `MapCalendarDockView.kt` + `MapCalendarDockCards.kt`: Carrusel inferior de eventos del día y barra de persona enfocada.
  - `MapExpandedCalendarView.kt` + `MapExpandedCalendarRows.kt`: Agenda expandible por días sobre el mapa.
  - `EventSheetsView.kt` / `.swift`: Hoja de detalle de evento (`EventDetailSheetView`) con reacciones analógicas, guardar, ver en mapa, editar ruta y *Event melden*.
- **Creador de eventos (`EventComposer*`) y micro-animaciones**:
  - `EventComposerModalView.kt` / `.swift`: Contenedor principal del modal creador de eventos.
  - `EventComposerHeroDrawers.kt` + `CuratedPhotoPickerDrawer.kt`: Portada, galería curada y cajón de fecha/hora.
  - `EventComposerSections.kt`: Selector de temas (*Thema wählen*) y descripción.
  - `EventComposerLocationSection.kt`: Selector de ubicación fija o presets de rutas deportivas.
  - `EventComposerScheduleAndSocial.kt`: Horario opcional (`ZEITPLAN`) e invitación a amigos reales (`FREUNDE EINLADEN`) con estado vacío y botón *Per QR einladen*.
  - `EventComposerPickerDialogs.kt`: Sub-modales de lista completa (`...`) para todos los temas y todos los amigos.
  - `EventComposerVisualHelpers.kt` *(en iOS `EventComposerRouteMotionViews.swift`)*: Helpers de presets, switches, mini-mapa animado de ruta y tarjeta de visibilidad.
  - `EventModalAnimations.kt` / `.swift`: Las 4 coreografías a 60/120 fps (`CascadingPlusRail`, `recedeOnSubModal` + `StaggeredDialogRow`, `EventCreatorMorphContainer` y `ComposerSmoothAccordion` / `PublishedPinRadarHalo`).

## 6.6 Calendario inteligente (`calendar/`)
- **`SmartCalendarView.kt` / `.swift`**: Vista mensual/semanal editorial de eventos.
- **`SmartCalendarEventsSection.kt`** *(en iOS `SmartCalendarView+Events.swift`)* y **`SmartCalendarEventCardView.kt` / `.swift`**: Lista de tarjetas de eventos del día seleccionado.

## 6.7 Descubrimiento de personas (`discovery/`)
- **`DiscoveryViewModel.kt` / `.swift`**: Gestión de personas cercanas, resonancia, filtro de usuarios bloqueados y selección de perfil.
- **`DiscoveryListView.kt` + `DiscoveryListComponents.kt`** *(en iOS `DiscoveryListView.swift`)*: Pestañas y tarjetas preliminares de personas cercanas.
- **`UserProfileDetailView.kt` + `UserProfileDetailSections.kt`** *(Android rediseñado en Mineral-Glass)*: Perfil completo de otra persona, intereses compartidos, sello comunitario, botón dinámico según `SocialRelationState` (*Welle senden* / *Zurückziehen* / *Annehmen* / *Auf deiner Welle*) y menú `...` (*Melden* / *Blockieren*).
- **`TopMatchModalView.kt` / `.swift`**: Modal de coincidencia destacada.
- **`IdentityStampBreakdownModalView.kt` / `.swift`**: Desglose de confirmaciones reales de identidad comunitaria.

## 6.8 Grafo social, QR y Trust & Safety (`social/`)
- **`SocialGraphViewModel.kt` / `.swift`**: Estado y acciones optimistas con rollback para amistades, QR, bloqueos y reportes.
- **`FriendsInboxView.kt`, `FriendsInboxCards.kt`, `FriendsInboxComponents.kt`** *(Android; pendiente de espejo UI en iOS)*: Bandeja de amigos (*Freunde*) y solicitudes (*Anfragen* entrantes/salientes), búsqueda, avatar teardrop y acceso directo a QR.
- **`QrInviteSheetView.kt`** *(Android)*: Genera código QR real con `ZXing`, permite copiar/compartir enlace, escanear con Google Play Services Code Scanner o pegar un enlace manual (útil en emulador).
- **`ReportAndBlockSheets.kt` & `BlockedUsersSheet.kt`** *(Android)*: `ReportTargetSheet` (motivos, detalles hasta 1000 caracteres y checkbox de bloqueo simultáneo), `BlockConfirmationDialog` y `BlockedUsersSheet` (*Entblocken*).

## 6.9 Encuentros y Hub (`meetings/` y `hub/`)
- **`MeetingsViewModel.kt` / `.swift`**, **`AcceptedMeetingsView.kt`**, **`AcceptedMeetingCardView.kt`**: Lista filtrable de encuentros aceptados.
- **`VideoVerificationModalView.kt` + `VideoVerificationControls.kt`**: Modal de verificación en vídeo previa al encuentro.
- **`HubView.kt` + `HubSecondaryCards.kt` + `KineticMedalsModalView.kt`**: Centro de progreso, tarjeta de FriendWave y medallas del Kiez.

## 6.10 Perfil, ajustes y legal (`profile/`)
- **`ProfileHubViewModel.kt` / `.swift`**: Estado del perfil propio, modo edición, compresión/subida de foto y borrado de cuenta.
- **`ProfilePassView.kt` / `.swift`**: Pasaporte visual del usuario con tarjeta editable (*Öffentliches Profil*) y acceso al gráfico de personalidad.
- **`AvatarImageCompressor.kt`** *(Android)*: Redimensiona y comprime fotos seleccionadas de la galería antes de subirlas a Supabase Storage.
- **`PersonalityResonanceGraphView.kt` / `.swift`**: Gráfico poligonal/radar de los 5 ejes de personalidad.
- **`ProfileSettingsCard.kt` / `ProfileSettingsCardView.swift`**: Idioma, tema claro/oscuro, acceso a *Freunde & QR*, *Blockierte Konten*, enlaces legales (*Impressum*, *Datenschutz / DSGVO*, *AGB*), cerrar sesión y *Konto löschen*.
- **`WaveyLegalDocuments.kt` + `LegalDocumentSheetView.kt`**: Textos legales y modal de lectura.
- **`AccountDeletionDialog.kt` / `AccountDeletionSheetView.swift`**: Confirmación en dos pasos para borrado definitivo de cuenta.

## 6.11 Asistente de voz y FriendWave (`assistant/`)
- **`FriendWaveViewModel.kt` + `FriendWaveVoiceActions.kt`** *(en iOS `+Voice.swift`)*: Orquesta el test oral, el asistente social, la visibilidad y los controles de voz.
- **`AndroidVoiceEngine.kt` / `IOSVoiceEngine.swift`**: Envoltorio nativo de reconocimiento de voz (STT) y síntesis de voz (TTS) del sistema operativo.
- **`FriendWaveHubCard.kt` & `FriendWaveVisibilityControls.kt`**: Tarjeta de estado en el Hub y controles de visibilidad del perfil.
- **`OralAffinityTestModalView.kt` & `OralAffinityResultSection.kt`**: Cuestionario oral interactivo para generar el vector de afinidad 5D.
- **`VoiceImpulseModalView.kt`, `WaveyVoiceSelectorModalView.kt`, `SafetyShieldAlertModalView.kt`**: Dictado de impulsos por voz, selector de timbre de voz y alerta del escudo de seguridad.

## 6.12 Sistema de diseño y tema (`designsystem/` y `theme/`)
- **`WaveyTheme.kt` / `.swift`**: Paleta oficial (`WaveyPalette`, modo oscuro Petrol y modo claro editorial) y tipografía (`WaveyTypography`).
- **`GlassmorphismModifiers.kt` / `.swift`**: Modificadores reutilizables de tarjetas, cápsulas y botones de cristal esmerilado.
- **`ProfileAvatarView.kt` / `.swift`**: Avatar con carga remota (Coil con `allowHardware(false)` en Android para evitar crashes en marcadores de Google Maps) y fallback de iniciales.
- **`EventCardTopGalleryView.kt` / `.swift`**: Cabecera fotográfica de tarjetas de eventos con fallback elegante.
- **`AnalogEmojiView.kt`, `CommunityIdentityStampView.kt`, `WaveyFlatStampView.kt` + `WaveyFlatStampArtwork*.kt`**: Ilustraciones vectoriales propias en Canvas (reacciones analógicas, sellos comunitarios e iconos planos de Wavey).

---

# 7. Guía rápida: "Si quiero cambiar X, ¿qué archivo abro?"

| Quiero modificar o depurar... | Android (Concept-Wavey-Android) | iOS (Concept-Wavey-IOS) |
|---|---|---|
| Colores o tipografía global | `wavey-ui/.../theme/WaveyTheme.kt` | `Sources/WaveyUI/Theme/WaveyTheme.swift` |
| Qué pantalla abre cada ruta | `wavey-ui/.../navigation/RootView.kt` | `Sources/WaveyUI/Navigation/RootView+Routes.swift` |
| Un modal/sheet global | `RootBottomSheets.kt` o `RootOverlays.kt` | `RootView.swift` |
| Validación de Login / Registro 18+ | `wavey-core/.../auth/AuthFormValidator.kt` | `Sources/WaveyCore/Auth/AuthFormValidator.swift` |
| Peticiones de Auth (login/signup/delete) | `wavey-core/.../friendwave/SupabaseAuthService.kt` | `Sources/WaveyCore/FriendWave/SupabaseAuthService.swift` |
| Peticiones SQL / PostgREST | `PostgresRepositories.kt` / `PostgresSocialGraphRepository.kt` | `PostgresRepositories.swift` / `PostgresSocialGraphRepository.swift` |
| Pines o cámara del mapa real | `RealAndroidMapView.kt` + `MapPinViews.kt` | `RealIOSMapView.swift` + `RealIOSMapView+Pins.swift` |
| Creador de eventos y animaciones | `EventComposerModalView.kt` + `EventModalAnimations.kt` | `EventComposerModalView.swift` + `EventModalAnimations.swift` |
| Botón *Welle* y estados de amistad | `SocialGraphModels.kt` + `SocialGraphViewModel.kt` | `SocialGraphModels.swift` + `SocialGraphViewModel.swift` |
| Bandeja de amigos / QR / Reportes | `wavey-ui/.../social/*.kt` | *(ver roadmap iOS abajo)* |
| Deep links `wavey://invite/` | `AndroidManifest.xml` + `MainActivity.kt` | `WaveyApp.swift` (`onOpenURL`) |
| Edición de perfil, foto y legales | `ProfilePassView.kt` + `ProfileSettingsCard.kt` | `ProfilePassView.swift` + `ProfileSettingsCardView.swift` |
| Tablas, RLS o RPCs de Supabase | `supabase/migrations/*.sql` | `supabase/migrations/*.sql` |

---

# 8. Estado actual de paridad (Android vs. iOS) y otros documentos

## Estado actual en rama `Social-Graph`
- **Supabase (Backend)**: 100% completo y desplegable (esquema inicial, Storage 18+, Edge Function `delete-account`, tablas Social Graph, RLS y 5 RPCs `SECURITY DEFINER`).
- **Android**: 100% completo (Fases 1 a 6 del Social Graph: Core, ViewModel, Friends Inbox, QR con ZXing + Code Scanner, Report & Block, `FREUNDE EINLADEN` real y Deep Links). Todos los archivos <= 300 líneas y tests verdes.
- **iOS**: `WaveyCore` + `SocialGraphViewModel` + `SocialGraphTests` 100% completos; falta únicamente espejar las vistas UI del Social Graph (`FriendsInboxView`, `QrInviteSheetView`, `ReportAndBlockSheets` y cableado en `RootView` / `WaveyApp`) cuando trabajes en Xcode/macOS.

## Otros documentos útiles en el repositorio
- `COMMANDS.md` — Comandos frecuentes de Supabase CLI, Gradle, SwiftPM, Git y depuración.
- `docs/ARCHITECTURE_SOCIAL_GRAPH_AND_SAFETY.md` — Diseño técnico detallado de la máquina de estados *Welle*, QR y Trust & Safety.
- `docs/ANDROID_SOCIAL_GRAPH_IMPLEMENTATION_GUIDE.md` — Guía por fases usada para implementar Android.
- `docs/IOS_SOCIAL_GRAPH_REMAINING_ROADMAP.md` *(en repo iOS)* — Checklist exacto para completar la UI de Social Graph en macOS/Xcode.
- `docs/ARCHITECTURE_VECTOR_NN_VOICE_PLAN.md` y `docs/GENERAL_ARCHITECTURE_ROADMAP.md` — Planificación de vectorización de perfil, red neuronal y voz nativa.
