# Wavey — Guía de Comandos Operativos y Estratégicos

Referencia práctica de comandos del día a día para **Supabase (`boheeokrscxqkxlppnjn`)**, **Android (Kotlin/Gradle)**, **iOS (SwiftPM/Xcode)**, **tests**, **dependencias**, **monitoreo/logs** y **calidad de código**.

---

## 1. Supabase (Base de datos, Migraciones, Edge Functions y Seguridad)

> Proyecto enlazado: `boheeokrscxqkxlppnjn` (`https://boheeokrscxqkxlppnjn.supabase.co`).
> Si `supabase` no está en tu `PATH` en Linux (Homebrew), añádelo con:
> `export PATH="/home/linuxbrew/.linuxbrew/bin:$PATH"`

### Conexión e inspección
```bash
# Iniciar sesión y listar proyectos
supabase login
supabase projects list

# Enlazar este repositorio con el proyecto Wavey en Supabase
supabase link --project-ref boheeokrscxqkxlppnjn

# Ver estado de migraciones locales vs. remotas
supabase migration list --linked
```

### Migraciones y Scripts SQL
```bash
# 1. Crear un nuevo archivo de migración vacío con timestamp
supabase migration new nombre_descriptivo_de_la_migracion

# 2. Aplicar una migración / script SQL concreto al proyecto remoto
supabase db query --linked -f supabase/migrations/<archivo>.sql

# 3. Empujar todas las migraciones pendientes al proyecto remoto
supabase db push --linked

# 4. Ejecutar una consulta SQL ad-hoc rápida para verificar datos/tablas
supabase db query --linked "SELECT id, name, age, is_adult_verified, photo_url FROM public.wavey_profiles LIMIT 10;"

# 5. Hacer backup (dump) del esquema y datos antes de cambios grandes
supabase db dump --linked --schema public -f backup_schema_$(date +%Y%m%d).sql
supabase db dump --linked --data-only --schema public -f backup_data_$(date +%Y%m%d).sql
```

### Edge Functions y Secretos
```bash
# Listar Edge Functions desplegadas
supabase functions list --project-ref boheeokrscxqkxlppnjn

# Desplegar una Edge Function (ej. delete-account; --no-verify-jwt porque valida JWT manualmente)
supabase functions deploy delete-account --no-verify-jwt --project-ref boheeokrscxqkxlppnjn

# Desplegar una función estándar con verificación JWT automática
supabase functions deploy <nombre-funcion> --project-ref boheeokrscxqkxlppnjn

# Probar una Edge Function localmente (requiere Docker)
supabase functions serve delete-account --env-file .env.local

# Gestionar secretos (API keys de Gemini, OpenAI, etc.)
supabase secrets list --project-ref boheeokrscxqkxlppnjn
supabase secrets set GEMINI_API_KEY="tu_clave" --project-ref boheeokrscxqkxlppnjn
supabase secrets unset NOMBRE_SECRETO --project-ref boheeokrscxqkxlppnjn
```

### Seguridad, Advisors y Smoke Tests
```bash
# Auditoría automática de seguridad (RLS, permisos, search_path, etc.)
supabase db advisors --linked --type security

# Auditoría de rendimiento (índices faltantes, políticas RLS lentas)
supabase db advisors --linked --type performance

# Smoke test rápido: comprobar que delete-account rechaza peticiones sin JWT (debe devolver HTTP 401)
curl -i -X POST "https://boheeokrscxqkxlppnjn.supabase.co/functions/v1/delete-account" \
  -H "Content-Type: application/json" -d '{}'

# Comprobar bucket de Storage `avatars`
supabase db query --linked "SELECT id, public, file_size_limit, allowed_mime_types FROM storage.buckets;"
```

---

## 2. Android (`Concept-Wavey-Android`)

Ejecutar desde `/home/luis/Documents/Projects/Concept-Wavey-Android`.

### Compilar y ejecutar
```bash
# Script todo-en-uno: arranca emulador si está cerrado, compila, instala y abre la app
./scripts/run-emulator.sh
./scripts/run-emulator.sh Pixel_10

# Compilar e instalar en dispositivo/emulador ya conectado
./gradlew :app:runDebug

# Solo compilar APK Debug
./gradlew :app:assembleDebug

# Compilar App Bundle Release (para subir a Google Play Console)
./gradlew :app:bundleRelease

# Limpiar cachés de compilación si algo se corrompe
./gradlew clean :app:assembleDebug
```

### Tests y Análisis Estático
```bash
# Correr todos los tests unitarios de lógica de negocio (:wavey-core)
./gradlew :wavey-core:test

# Correr una clase o test específico (forzando re-ejecución)
./gradlew :wavey-core:test --tests "com.wavey.core.auth.AuthFormValidatorTests" --rerun-tasks

# Verificar compilación de todos los módulos + tests en un solo comando
./gradlew :wavey-core:test :wavey-ui:compileDebugKotlin :app:assembleDebug

# Android Lint (detecta bugs, permisos, accesibilidad y APIs deprecadas)
./gradlew :app:lintDebug :wavey-ui:lintDebug
```

### Dependencias (Gradle / Version Catalog)
Las versiones viven en `gradle/libs.versions.toml`.
```bash
# Refrescar dependencias desde repositorios remotos (Maven/Google)
./gradlew --refresh-dependencies :app:assembleDebug

# Inspeccionar el árbol de dependencias (útil para detectar conflictos o librerías pesadas)
./gradlew :app:dependencies --configuration debugRuntimeClasspath
./gradlew :wavey-core:dependencies --configuration runtimeClasspath
```

### Monitoreo, Logs y Debugging con ADB
```bash
# Ver dispositivos y emuladores conectados
adb devices -l
emulator -list-avds

# Logs filtrados en tiempo real de la app + crashes fatales
adb logcat -c && adb logcat --pid=$(adb shell pidof -s com.wavey.app)
adb logcat -s WaveyAuth WaveyApp WaveySupabase AndroidRuntime:E

# Abrir pantallas/deep links específicos por Intent
adb shell am start -n com.wavey.app/.MainActivity --es screen auth
adb shell am start -a android.intent.action.VIEW -d "wavey://invite/TESTTOKEN123" com.wavey.app

# Resetear datos locales de la app (simula instalación limpia)
adb shell pm clear com.wavey.app

# Monitoreo de consumo de RAM y rendimiento de frames (jank)
adb shell dumpsys meminfo com.wavey.app
adb shell dumpsys gfxinfo com.wavey.app framestats

# Captura de pantalla directa del emulador/teléfono a tu PC
adb exec-out screencap -p > screenshot_android.png
```

---

## 3. iOS (`Concept-Wavey-IOS`)

Ejecutar desde `/home/luis/Documents/Projects/Concept-Wavey-IOS` en **macOS con Xcode 16+ / Swift 6**.

### Compilar y Tests (SwiftPM y Xcode)
```bash
# Compilar librería + ejecutable con Swift Package Manager
swift build

# Correr todos los tests unitarios (Swift Testing / WaveyCoreTests)
swift test

# Correr un test o suite específica
swift test --filter AuthFormValidatorTests

# Compilar app iOS desde CLI para simulador con xcodebuild
xcodebuild -project Wavey.xcodeproj \
  -scheme Wavey \
  -destination 'platform=iOS Simulator,name=iPhone 16 Pro' \
  build

# Correr tests en simulador iOS
xcodebuild -project Wavey.xcodeproj \
  -scheme Wavey \
  -destination 'platform=iOS Simulator,name=iPhone 16 Pro' \
  test

# Limpiar DerivedData si Xcode se queda con caché vieja
rm -rf ~/Library/Developer/Xcode/DerivedData/Wavey-*
```

### Dependencias (Swift Package Manager)
```bash
# Resolver / descargar dependencias definidas en Package.swift
swift package resolve

# Actualizar dependencias a la última versión compatible
swift package update

# Limpiar caché de paquetes y reconstruir
swift package reset && swift build

# Ver árbol de dependencias actual
swift package show-dependencies
```

### Simulador, Deep Links y Monitoreo en vivo (`simctl`)
```bash
# Listar simuladores disponibles y arrancar uno
xcrun simctl list devices available
xcrun simctl boot "iPhone 16 Pro" && open -a Simulator

# Lanzar la app con argumentos de depuración (soportados por WaveyApp / RootView)
xcrun simctl launch booted com.wavey.app --auth
xcrun simctl launch booted com.wavey.app --route map --day 0
xcrun simctl launch booted com.wavey.app --route map --open-composer

# Probar un Deep Link / QR de invitación en el simulador
xcrun simctl openurl booted "wavey://invite/TESTTOKEN123"

# Streaming de logs en tiempo real de la app (OSLog / print)
xcrun simctl spawn booted log stream --level debug --predicate 'process == "Wavey"'

# Captura de pantalla del simulador
xcrun simctl io booted screenshot screenshot_ios.png
```

---

## 4. Calidad de Código, Auditoría y Monitoreo del Repo

### Verificar la regla de `<= 300` líneas por archivo
```bash
# En Android (.kt)
find app wavey-core wavey-ui -name "*.kt" -exec wc -l {} + | awk '$1 > 300 && $2 != "total"' | sort -nr

# En iOS (.swift)
find Sources Tests -name "*.swift" -exec wc -l {} + | awk '$1 > 300 && $2 != "total"' | sort -nr
```

### Auditoría rápida antes de hacer `git push` (secretos, TODOs y peso de APK)
```bash
# Buscar claves privadas / service_role accidentales antes de commitear
git grep -nE "service_role|sk_live|sk_test|AIza[0-9A-Za-z_-]{35}" || echo "OK: sin secretos sensibles"

# Listar todos los TODO / FIXME pendientes en el código
git grep -nE "TODO|FIXME|HACK"

# Ver tamaño del APK Debug generado (Android)
ls -lh app/build/outputs/apk/debug/app-debug.apk
```

---

## 5. Base de Datos Local Offline (Docker Compose)

Si necesitas desarrollar sin conexión a internet contra PostgreSQL + PostgREST locales:
```bash
# Levantar PostgreSQL 16 + PostgREST en http://127.0.0.1:3000
docker compose -f Database/docker-compose.yml up -d

# Ver logs de Postgres / PostgREST
docker compose -f Database/docker-compose.yml logs -f

# Detener y borrar volúmenes (reinicio limpio con datos semilla)
docker compose -f Database/docker-compose.yml down -v
```

---

## 6. Flujo Git Estratégico (Multi-Repo Android + iOS)

```bash
# Revisar estado de ambos repositorios a la vez
git -C ~/Documents/Projects/Concept-Wavey-IOS status -sb
git -C ~/Documents/Projects/Concept-Wavey-Android status -sb

# Crear rama para una nueva feature (ej. social graph)
git checkout -b feat/social-graph-qr

# Ver últimos 10 commits compactos
git log --oneline -n 10

# Etiquetar una versión beta (TestFlight / Play Internal Testing)
git tag -a v0.1.0-beta -m "Beta Nürnberg: Auth 18+, Perfil Storage, DSGVO, Delete Account"
git push origin v0.1.0-beta
```

---

## 7. Checklist Rápido Pre-Deploy (Play Store / TestFlight)

1. `supabase db advisors --linked --type security` → 0 errores críticos de RLS.
2. Android: `./gradlew :wavey-core:test :app:assembleDebug` → `BUILD SUCCESSFUL`.
3. iOS: `swift test` + `xcodebuild ... build` → sin warnings críticos de concurrencia Swift 6.
4. Revisar regla `<= 300` líneas en archivos nuevos/modificados.
5. Verificar que `git grep service_role` no devuelva nada.
6. Confirmar versión (`versionCode`/`versionName` en `app/build.gradle.kts` y `CFBundleShortVersionString` en iOS) antes de generar `bundleRelease` / Archive.
