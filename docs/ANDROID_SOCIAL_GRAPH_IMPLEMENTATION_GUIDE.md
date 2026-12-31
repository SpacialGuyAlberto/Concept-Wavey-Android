# Guía Paso a Paso: Terminar Social Graph, QR y Trust & Safety en Android

> **Estado actual**: `wavey-core` ya tiene casi todo listo (`SocialGraphModels`, `SocialGraphContracts`, `InviteLinkParser`, `AuthSessionGuard`, `PostgresPostgRESTClient` con `delete`/`postMinimal`/`rpcVoid` y `PostgresSocialGraphRepository`).  
> Esta guía cubre **en orden exacto** los 6 bloques que faltan para tenerlo 100% funcionando en Android (y en paralelo con [IOS_SOCIAL_GRAPH_REMAINING_ROADMAP.md](../../Concept-Wavey-IOS/docs/IOS_SOCIAL_GRAPH_REMAINING_ROADMAP.md)).

---

## Fase 1 — Cerrar `wavey-core` (`InMemorySocialGraphStore`, DI y Tests)

### 1.1 Crear `wavey-core/src/main/kotlin/com/wavey/core/data/InMemorySocialGraphStore.kt`
Implementa `SocialGraphRepository` en memoria (mismo comportamiento que nuestras RPCs en Postgres, para modo `InMemory` y tests unitarios):
- Guarda en memoria: `friendships: MutableList<Friendship>`, `blockedProfileIds: MutableSet<String>`, `inviteTokens: MutableMap<String, FriendInviteToken>`.
- En `sendWave(targetProfileId)`:
  - Lanza `DatabaseClientError.HttpError(400, ...)` si `targetProfileId == myProfileId` o `403` si está en `blockedProfileIds`.
  - Si ya existe una solicitud `PENDING` donde `addresseeProfileId == myProfileId`, la promueve a `ACCEPTED` (match mutuo).
  - Si estaba `DECLINED`/`CANCELLED`, la reabre como `PENDING`.
  - Si no existía, crea una nueva con `UUID.randomUUID().toString()`.
- En `blockUser(targetProfileId)`: añade a `blockedProfileIds` **y elimina** cualquier `Friendship` con ese perfil.
- En `redeemQrInvite(token)`: valida que no sea tu propio token ni de un bloqueado y crea/actualiza la amistad como `ACCEPTED` (`origin = FriendshipOrigin.QR_INVITE`).

*(Puedes usar como referencia exacta el ya creado en iOS: `Concept-Wavey-IOS/Sources/WaveyCore/Data/InMemorySocialGraphStore.swift`.)*

### 1.2 Conectar DI en `wavey-core/src/main/kotlin/com/wavey/core/di/AppContainer.kt`
Añade la propiedad en `WaveyAppContainer`:
```kotlin
val socialGraphRepository: SocialGraphRepository
```
Y en el `when (mode)` del bloque `init`:
- `DatabaseBackendMode.InMemory` → `socialGraphRepository = InMemorySocialGraphStore()`
- `is DatabaseBackendMode.LocalPostgres` → `socialGraphRepository = PostgresSocialGraphRepository(client = client, authService = authService)`
- `is DatabaseBackendMode.Supabase` → `socialGraphRepository = PostgresSocialGraphRepository(client = client, authService = authService)`

### 1.3 Crear tests en `wavey-core/src/test/kotlin/com/wavey/core/social/SocialGraphTests.kt`
Cubre estos 4 casos con JUnit4 + `runTest`:
1. `InviteLinkParser.extractToken(...)` acepta `https://wavey.app/invite/<token>`, `https://www.wavey.app/invite/<token>?utm=qr`, `wavey://invite/<token>` y token directo.
2. `InviteLinkParser.extractToken(...)` rechaza dominios externos (`https://evil.com/invite/...`), rutas distintas y tokens `< 12` chars.
3. `resolveSocialRelation(...)` devuelve `PendingOutgoing`, `PendingIncoming`, `Accepted`, `Blocked` y `None`.
4. `InMemorySocialGraphStore` promueve un match mutuo a `ACCEPTED` y elimina la amistad al llamar `blockUser(...)`.

**Verificación Fase 1**:
```bash
./gradlew :wavey-core:test --tests "com.wavey.core.social.SocialGraphTests"
```

---

## Fase 2 — Completar `SocialGraphViewModel.kt`

Actualmente `wavey-ui/src/main/kotlin/com/wavey/ui/social/SocialGraphViewModel.kt` solo tiene los `import`s (23 líneas).

Pega la clase `@Stable class SocialGraphViewModel(private val repository: SocialGraphRepository, ...)`:
- Estado observable con `mutableStateOf`: `myProfileId`, `friendships`, `blockedProfileIds`, `activeInviteToken`, `isLoading`, `isGeneratingQr`, `isRedeemingQr`, `lastError`.
- Selectores derivados:
  - `relationState(targetProfileId: String): SocialRelationState` → llama a `resolveSocialRelation(...)`
  - `acceptedFriendProfileIds: Set<String>`
  - `acceptedFriends(from: List<Person>): List<Person>` *(alimentará `FREUNDE EINLADEN`)*
  - `incomingRequests: List<Friendship>` y `outgoingRequests: List<Friendship>`
- Acciones con **Optimistic UI + rollback**: `load`, `sendWave`, `acceptWave`, `declineWave`, `cancelWave`, `removeFriendship`, `generateQrInvite`, `redeemQrInvite`, `blockUser`, `unblockUser`, `reportTarget`.

**Verificación Fase 2**:
```bash
./gradlew :wavey-ui:compileDebugKotlin
```

---

## Fase 3 — Añadir Dependencias Nativas de QR (Generar + Escanear sin permiso de cámara)

### 3.1 En `gradle/libs.versions.toml`
Añade en `[versions]`:
```toml
zxingCore = "3.5.3"
playServicesCodeScanner = "16.1.0"
```
Y en `[libraries]`:
```toml
zxing-core = { module = "com.google.zxing:core", version.ref = "zxingCore" }
play-services-code-scanner = { module = "com.google.android.gms:play-services-code-scanner", version.ref = "playServicesCodeScanner" }
```

### 3.2 En `wavey-ui/build.gradle.kts`
Añade dentro de `dependencies { ... }`:
```kotlin
implementation(libs.zxing.core)
implementation(libs.play.services.code.scanner)
```

> **Por qué `play-services-code-scanner`**: Usa la cámara delegada de Google Play Services. **No necesitas pedir `CAMERA` permission en el Manifest** ni mantener CameraX/ML Kit; funciona en 10 líneas de código.

---

## Fase 4 — Crear las 3 Pantallas Nuevas en `wavey-ui/src/main/kotlin/com/wavey/ui/social/`

Mantén cada archivo `<= 300` líneas siguiendo la estética editorial de `WaveyPalette` y `WaveyTypography`.

### 4.1 `FriendsInboxView.kt` (Modal / Pantalla de Amigos y Solicitudes)
- Selector segmentado superior: **`Freunde (N)`** y **`Anfragen (M)`**.
- Pestaña **Anfragen**:
  - Lista de `socialGraphVM.incomingRequests` → por cada fila muestra avatar, nombre (buscado en `discoveryVM.personById(req.requesterProfileId)`), y dos botones: `Annehmen` (`acceptWave`) y `Ablehnen` (`declineWave`).
  - Sección inferior opcional para `outgoingRequests` con botón `Zurückziehen` (`cancelWave`).
- Pestaña **Freunde**:
  - Lista de `socialGraphVM.acceptedFriends(discoveryVM.people)` con acción para abrir perfil o `Verbindung lösen` (`removeFriendship`).
- Botón en cabecera: `"QR-Einladung"` → abre `QrInviteSheetView`.

### 4.2 `QrInviteSheetView.kt` (Mi QR + Escanear + Compartir)
- **Generar Bitmap del QR** con `ZXing` (`QRCodeWriter().encode(url, BarcodeFormat.QR_CODE, 512, 512)` → `Bitmap.createBitmap(...)` → `.asImageBitmap()`):
  - Envuélvelo en `remember(token.inviteUrl) { generateQrBitmap(token.inviteUrl) }` dentro de una tarjeta blanca con esquinas `20.dp` (un QR siempre necesita alto contraste negro sobre blanco, incluso en modo oscuro).
  - Muestra vigencia (`Gültig 72 Std. · max. 5 Nutzungen`), botón `Link teilen` (`Intent.ACTION_SEND` con `text/plain`) y botón `Neuen Code erzeugen` (`generateQrInvite(forceNew = true)`).
- **Escanear QR** con Google Code Scanner:
  ```kotlin
  val scanner = GmsBarcodeScanning.getClient(
      context,
      GmsBarcodeScannerOptions.Builder()
          .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
          .enableAutoZoom()
          .build(),
  )
  scanner.startScan()
      .addOnSuccessListener { barcode ->
          barcode.rawValue?.let { raw ->
              socialGraphVM.redeemQrInvite(raw) { msg -> onToast(msg) }
          }
      }
  ```
- **Fallback para Emulador** (donde no hay cámara real): incluye un `OutlinedTextField` colapsable `"Einladungslink einfügen"` + botón `"Einlösen"` para poder probar todo en el emulador pegando `wavey://invite/<token>`.

### 4.3 `ReportAndBlockSheets.kt` (Trust & Safety — App Store / Play Store)
Contiene 3 composables ligeros en un solo archivo (`< 240` líneas):
1. **`ReportTargetSheet`** (`ModalBottomSheet`):
   - Lista de `ReportReason.entries` seleccionables (radio buttons con `reason.labelDe`).
   - `OutlinedTextField` opcional para detalles (`max 1000 Zeichen`).
   - `Checkbox` pre-marcada: `"Diesen Nutzer gleichzeitig blockieren"`.
   - Botón principal: `"Meldung senden"` → `socialGraphVM.reportTarget(...)`.
2. **`BlockConfirmationDialog`** (`AlertDialog`):
   - Confirma el bloqueo y llama a `socialGraphVM.blockUser(person.id)`.
3. **`BlockedUsersSheet`** (`ModalBottomSheet`):
   - Muestra `socialGraphVM.blockedProfileIds` con botón `"Entblocken"` → `socialGraphVM.unblockUser(id)`.

---

## Fase 5 — Cablear las Pantallas Existentes

### 5.1 `DiscoveryViewModel.kt`
Añade el parámetro `blockedProfileIds: Set<String> = emptySet()` a `filteredPeople(...)`:
```kotlin
fun filteredPeople(
    sortByResonance: Boolean,
    activeWaveTags: List<String>,
    blockedProfileIds: Set<String> = emptySet(),
): List<Person>
```
Dentro del `people.filter { person -> ... }`:
```kotlin
if (person.id in mutedPersonIds || person.id in blockedProfileIds) return@filter false
```

### 5.2 `UserProfileDetailView.kt` y `DiscoveryListView.kt`
1. Cambia el parámetro antiguo `isWaved: Boolean` / `onToggleWave: () -> Unit` por:
   - `relationState: SocialRelationState`
   - `onSendWave: () -> Unit`, `onAcceptWave: (String) -> Unit`, `onDeclineWave: (String) -> Unit`, `onCancelWave: (String) -> Unit`, `onRemoveFriend: (String) -> Unit`
   - `onReportPerson: () -> Unit`, `onBlockPerson: () -> Unit`
2. Pinta el botón principal con un `when (relationState)`:
   - `SocialRelationState.None` → `"Welle senden"`
   - `is SocialRelationState.PendingOutgoing` → `"Welle gesendet · Zurückziehen"`
   - `is SocialRelationState.PendingIncoming` → Fila con `"Annehmen"` + `"Ablehnen"`
   - `is SocialRelationState.Accepted` → `"Auf deiner Welle ✓"` (con opción `Verbindung lösen`)
   - `SocialRelationState.Blocked` → no se renderiza
3. En la barra superior de `UserProfileDetailView`, añade un `IconButton(Icons.Default.MoreVert)` con `DropdownMenu` → `"Nutzer melden"` y `"Nutzer blockieren"`.

### 5.3 `EventComposerModalView.kt` (`FREUNDE EINLADEN` real)
- En `RootView.kt`, pasa `people = socialGraphVM.acceptedFriends(discoveryVM.people)` (en vez de `discoveryVM.people`) al `EventComposerModalView`, junto con un callback `onOpenQrInvite: () -> Unit`.
- Dentro de la sección `FREUNDE EINLADEN` de `EventComposerModalView` (o `EventComposerBodySections.kt`):
  - Si `people.isEmpty()`, muestra `"Noch keine Freunde auf deiner Welle"` + botón compacto `"Per QR einladen"` → `onOpenQrInvite()`.
  - Si tiene amigos, el `CascadingPlusRail` existente los muestra automáticamente.

### 5.4 `ProfilePassView.kt` y `ProfileSettingsCard.kt`
- En `ProfilePassView`: añade acceso directo `"Freunde & QR-Einladung"` (abre `FriendsInboxView` / `QrInviteSheetView`).
- En `ProfileSettingsCard`: añade fila `"Blockierte Konten (${blockedCount})"` debajo de `Datenschutzerklärung` → abre `BlockedUsersSheet`.

### 5.5 `RootView.kt`
- Instancia `val socialGraphVM = remember(container) { SocialGraphViewModel(container.socialGraphRepository) }`.
- En el `LaunchedEffect(Unit)` inicial, después de `profileVM.load()`, ejecuta:
  ```kotlin
  socialGraphVM.load(currentProfileId = profileVM.profile.id)
  ```
- Si entra un `pendingInviteToken: String?` por Deep Link (ver Fase 6), ejecuta un `LaunchedEffect(pendingInviteToken)` que llame a `socialGraphVM.redeemQrInvite(token) { router.showToast(it) }`.
- Monta las 3 hojas/modales (`FriendsInboxView`, `QrInviteSheetView`, `ReportTargetSheet` / `BlockedUsersSheet`).

---

## Fase 6 — Deep Links (`wavey://invite/<token>` y `https://wavey.app/invite/<token>`)

### 6.1 `app/src/main/AndroidManifest.xml`
Añade dentro de `<activity android:name=".MainActivity" ...>` (y agrega `android:launchMode="singleTop"` para recibir links cuando la app ya está abierta):
```xml
<intent-filter>
    <action android:name="android.intent.action.VIEW" />
    <category android:name="android.intent.category.DEFAULT" />
    <category android:name="android.intent.category.BROWSABLE" />
    <data android:scheme="wavey" android:host="invite" />
</intent-filter>

<intent-filter android:autoVerify="true">
    <action android:name="android.intent.action.VIEW" />
    <category android:name="android.intent.category.DEFAULT" />
    <category android:name="android.intent.category.BROWSABLE" />
    <data android:scheme="https" android:host="wavey.app" android:pathPrefix="/invite/" />
</intent-filter>
```

### 6.2 `app/src/main/kotlin/com/wavey/app/MainActivity.kt`
- Lee `intent?.dataString` en `onCreate` y sobrescribe `onNewIntent(intent: Intent)` para extraer el enlace con `InviteLinkParser.extractToken(...)` y pasarlo como `pendingInviteToken` a `WaveyRootView`.

---

## Verificación Final (Compilación + Pruebas en Emulador)

```bash
# 1. Tests unitarios y compilación completa
./gradlew :wavey-core:test :app:assembleDebug

# 2. Verificar que ningún archivo .kt pase de 300 líneas
find app wavey-core wavey-ui -name "*.kt" -exec wc -l {} + | awk '$1 > 300 && $2 != "total"'

# 3. Instalar y lanzar en el emulador
./gradlew :app:runDebug

# 4. Probar el Deep Link de invitación QR directo en el emulador
adb shell am start -a android.intent.action.VIEW -d "wavey://invite/TU_TOKEN_AQUI" com.wavey.app
```

### Matriz de prueba rápida (con 2 cuentas reales)
1. **Welle mutua**: A envía `Welle` a B → B acepta (o envía `Welle` a A) → ambos pasan a `Auf deiner Welle ✓` y aparecen en `FREUNDE EINLADEN`.
2. **QR**: A genera QR → B lo escanea o lo abre con `adb shell am start ...` → conexión instantánea (`origin = 'qr_invite'`).
3. **Bloquear y Reportar**: A reporta + bloquea a B → B desaparece al instante de Discovery, Mapa y `FREUNDE EINLADEN` → A desbloquea desde `Einstellungen → Blockierte Konten`.
