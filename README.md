# Concept-Wavey-Android

**Wavey — Native Kotlin & Jetpack Compose App (SOLID + PostgreSQL / Supabase-Ready)**

Equivalente nativo en **Kotlin 2 + Jetpack Compose (Material 3)** del proyecto `Concept-Wavey-IOS`, diseñado bajo principios **SOLID**, con arquitectura modular idéntica (`:wavey-core`, `:wavey-ui`, `:app`) y una capa de persistencia sobre **PostgreSQL** lista para conectar con **Supabase** sin cambiar lógica de negocio ni vistas.

## Arquitectura (SOLID)

- **Feature-first**: el código se organiza por funcionalidad, no por tipo (sin carpetas `views/`, `viewmodels/`, `models/`…):
  - `wavey-core/.../core/<feature>/` → `auth`, `discovery`, `map`, `meetings`, `profile`, `search`, `friendwave` (modelos, contratos y servicios de cada feature). Infra compartida: `shared` (stamps), `data` (PostgREST, repositorios en memoria/Postgres, seeds) y `di`.
  - `wavey-ui/.../ui/<feature>/` → `auth`, `home`, `hub`, `navigation`, `discovery`, `map`, `calendar`, `meetings`, `profile`, `assistant` (pantallas + ViewModel de cada feature). Global solo lo reutilizable: `theme` y `designsystem`.
- **Single Responsibility (SRP)**: cada archivo nuevo ≤ 300 líneas; composables grandes se dividen en archivos/privados más pequeños.
- **Open/Closed & Liskov Substitution (OCP / LSP)**: Todos los repositorios implementan interfaces `suspend` (`PersonRepository`, `PlaceRepository`, `EventRepository`, `MeetingRepository`, `ProfileRepository`). Puedes alternar entre `DatabaseBackendMode.InMemory`, `DatabaseBackendMode.LocalPostgres(...)` y `DatabaseBackendMode.Supabase(...)` sin modificar ningún ViewModel ni ninguna vista.
- **Interface Segregation (ISP)**: Contratos granulares por agregado dentro de cada feature (p. ej. `core/discovery/DiscoveryContracts.kt`, `core/map/MapContracts.kt`).
- **Dependency Inversion (DIP)**: `WaveyAppContainer` inyecta las dependencias en `WaveyRootView`.

## Base de datos (PostgreSQL -> Supabase)

1. Esquema SQL: `Database/migrations/001_initial_schema.sql`
2. Datos semilla: `Database/migrations/002_seed_data.sql`
3. Entorno local: `Database/docker-compose.yml` (PostgreSQL 16 + PostgREST en `http://127.0.0.1:3000`, o `http://10.0.2.2:3000` desde emulador Android).

Para conectar a **Postgres local** hoy:
```kotlin
val container = WaveyAppContainer(mode = DatabaseBackendMode.LocalPostgres())
```

Para migrar a **Supabase** después (mismo contrato PostgREST):
```kotlin
val container = WaveyAppContainer(
    mode = DatabaseBackendMode.Supabase(
        projectUrl = "https://<tu-proyecto>.supabase.co",
        anonKey = "<tu-anon-key>"
    )
)
```

## Compilar y ejecutar en el emulador

### Opción 1: Script automático (arranca el emulador si no está abierto, compila, instala y abre la app)
```bash
./scripts/run-emulator.sh
# O especificando un AVD concreto:
./scripts/run-emulator.sh Pixel_10
```

### Opción 2: Gradle (con un emulador/dispositivo ya conectado)
```bash
./gradlew :app:runDebug
```

### Opción 3: VS Code / Antigravity
Ejecuta la tarea **`Android: Run on Emulator`** (`Ctrl+Shift+B` o `Tasks: Run Task`), definida en `.vscode/tasks.json`.

### Opción 4: Android Studio
Abre la carpeta `Concept-Wavey-Android` en **Android Studio** y ejecuta la configuración compartida **`app`** (`.run/app.run.xml`) en un emulador o dispositivo Android (API 26+).

### Tests y build manual
```bash
./gradlew :wavey-core:test
./gradlew :app:assembleDebug
```

### Vista previa del flujo de cuenta (Auth)
```bash
adb shell am start -n com.wavey.app/.MainActivity --es screen auth
```

## Comandos operativos y documentación

- **Guía completa de comandos** (Supabase CLI, migraciones, Edge Functions, Android, iOS, tests, dependencias y monitoreo): ver [`COMMANDS.md`](COMMANDS.md).
- **Documentos de arquitectura**:
  - [`docs/ARCHITECTURE_SOCIAL_GRAPH_AND_SAFETY.md`](docs/ARCHITECTURE_SOCIAL_GRAPH_AND_SAFETY.md) — Grafo social (`friendships`), QR de invitación, `FREUNDE EINLADEN` real, bloquear y reportar.
  - [`docs/ARCHITECTURE_VECTOR_NN_VOICE_PLAN.md`](docs/ARCHITECTURE_VECTOR_NN_VOICE_PLAN.md) — Vectorización, red neuronal y voz.
  - [`docs/GENERAL_ARCHITECTURE_ROADMAP.md`](docs/GENERAL_ARCHITECTURE_ROADMAP.md) — Roadmap general por versiones.
