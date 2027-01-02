# Arquitectura: Grafo Social, Invitaciones QR y Trust & Safety (Wavey)

> **Propósito**: Guía técnica autocontenida para implementar **paso a paso** en **Concept-Wavey-Android (Kotlin / Jetpack Compose)** y **Concept-Wavey-IOS (Swift 6 / SwiftUI)** sobre nuestro proyecto compartido de **Supabase (`boheeokrscxqkxlppnjn`)**:
> 1. **Amistades (`friendships` / `Welle senden`)** con aceptar, rechazar y cancelar.
> 2. **QR de invitación** (generación, escaneo nativo y deep link `wavey://invite/<token>`).
> 3. **Lista real de amigos en `FREUNDE EINLADEN`** dentro del creador de eventos.
> 4. **Bloquear y Reportar** (Trust & Safety obligatorio para App Store Guideline 1.2 y Google Play UGC Policy).

---

## 1. Visión General de la Arquitectura

Seguimos la arquitectura *feature-first* existente en ambos repositorios (`WaveyCore` sin dependencias de UI, `WaveyUI` con ViewModels reactivos, archivos `<= 300` líneas) y delegamos las operaciones críticas con efectos cruzados (match mutuo, canje de QR, bloqueo con limpieza) a **RPCs transaccionales en Postgres**.

```mermaid
flowchart TB
    subgraph UI["1. Capa UI (Jetpack Compose / SwiftUI)"]
        direction LR
        U1["UserProfileDetailView"]
        U2["FriendsInboxView"]
        U3["QrInviteSheetView"]
        U4["EventComposerModalView"]
    end

    subgraph VM["2. Capa Estado (ViewModels)"]
        direction LR
        V1["SocialGraphViewModel"]
        V2["DiscoveryViewModel"]
        V3["MapCalendarViewModel"]
    end

    subgraph CORE["3. WaveyCore (Dominio y Datos)"]
        direction LR
        C1["SocialGraphRepository"]
        C2["PostgresSocialGraphRepository"]
        C3["InMemorySocialGraphStore"]
    end

    subgraph SB["4. Supabase (Postgres + RLS)"]
        direction TB
        subgraph API["Puntos de Entrada"]
            direction LR
            R1["RPCs: send_wave, respond_wave, redeem_qr_invite, block_user"]
            R2["PostgREST + RLS: SELECT, DELETE, INSERT reports"]
        end
        subgraph DB["Tablas"]
            direction LR
            T1["friendships"]
            T2["invite_tokens"]
            T3["user_blocks"]
            T4["user_reports"]
        end
    end

    U1 --> V1
    U2 --> V1
    U3 --> V1
    U4 --> V1

    V1 -- "filtra bloqueados" --> V2
    V1 -- "filtra bloqueados" --> V3
    V1 --> C1

    C1 -. "online" .-> C2
    C1 -. "offline / tests" .-> C3

    C2 --> R1
    C2 --> R2

    R1 --> T1
    R1 --> T2
    R1 --> T3
    R2 --> T1
    R2 --> T3
    R2 --> T4
```

| Capa | Componente | Responsabilidad |
|---|---|---|
| **1. UI** | `UserProfileDetailView` | Botón de estado `Welle` + menú `⋯` (`Melden` / `Blockieren`) |
| **1. UI** | `FriendsInboxView` | Solicitudes entrantes (`Annehmen` / `Ablehnen`) y lista de amigos |
| **1. UI** | `QrInviteSheetView` | Muestra tu QR personal (`Mein QR`) y escanea el de otro usuario |
| **1. UI** | `EventComposerModalView` | Renderiza `FREUNDE EINLADEN` usando solo amigos aceptados |
| **2. Estado** | `SocialGraphViewModel` | Fuente única de verdad: `acceptedFriends`, solicitudes y `blockedProfileIds` |
| **2. Estado** | `DiscoveryViewModel` / `MapCalendarViewModel` | Ocultan perfiles y eventos de `blockedProfileIds` en tiempo real |
| **3. Core** | `SocialGraphRepository` | Contrato compartido (implementado por Postgres online e InMemory offline) |
| **4. Backend** | RPCs + PostgREST + RLS | Reglas de seguridad atómicas en Postgres sobre las 4 tablas |

### Principios clave de diseño
- **Identidad por `auth.uid()` + `profile_id`**: En `public.wavey_profiles` el usuario real tiene `id = 'user_<uuid>'` y `auth_user_id = auth.uid()`. Todas las reglas RLS comparan contra `(SELECT auth.uid())`, nunca contra un `profile_id` enviado por el cliente.
- **Cero duplicados en amistades**: Un índice único sobre el par ordenado `(LEAST(requester_auth_id, addressee_auth_id), GREATEST(requester_auth_id, addressee_auth_id))` garantiza que solo exista **una fila** por par de usuarios, evitando el clásico bug donde A envía solicitud a B y B a A creando dos filas conflictivas.
- **Lógica atómica en Postgres RPC**: `send_wave`, `redeem_qr_invite` y `block_user` viven en Postgres (`SECURITY DEFINER` con `SET search_path = public`) para que validar bloqueos, promover un match mutuo o borrar amistades al bloquear ocurra en una sola transacción imposible de manipular desde el cliente.
- **Optimistic UI + Fallback Offline**: Los ViewModels actualizan el estado en memoria de inmediato (por ejemplo, ocultar al instante a un usuario bloqueado) y sincronizan contra Supabase; en modo invitado/offline caen limpiamente al `InMemorySocialGraphStore`.

---

## 2. Esquema de Base de Datos, RLS y RPCs (Supabase)

Crea una nueva migración con `supabase migration new social_graph_qr_and_safety` (y sincronízala en `supabase/migrations/` de ambos repositorios).

### 2.1 Tablas e Índices

```sql
-- ============================================================================
-- 1. Amistades / "Wellen" (una sola fila por par de usuarios)
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.friendships (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    requester_auth_id    UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    addressee_auth_id    UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    requester_profile_id TEXT NOT NULL REFERENCES public.wavey_profiles(id) ON DELETE CASCADE,
    addressee_profile_id TEXT NOT NULL REFERENCES public.wavey_profiles(id) ON DELETE CASCADE,
    status               TEXT NOT NULL CHECK (status IN ('pending', 'accepted', 'declined', 'cancelled')),
    origin               TEXT NOT NULL DEFAULT 'wave' CHECK (origin IN ('wave', 'qr_invite', 'event')),
    created_at           TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT friendships_no_self CHECK (requester_auth_id <> addressee_auth_id)
);

-- Par canónico único: impide tener (A->B) y (B->A) simultáneamente
CREATE UNIQUE INDEX IF NOT EXISTS uq_friendships_pair
    ON public.friendships (
        LEAST(requester_auth_id, addressee_auth_id),
        GREATEST(requester_auth_id, addressee_auth_id)
    );

CREATE INDEX IF NOT EXISTS idx_friendships_requester_status
    ON public.friendships (requester_auth_id, status);

CREATE INDEX IF NOT EXISTS idx_friendships_addressee_status
    ON public.friendships (addressee_auth_id, status);

-- ============================================================================
-- 2. Tokens de invitación por QR
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.invite_tokens (
    token              TEXT PRIMARY KEY,
    inviter_auth_id    UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    inviter_profile_id TEXT NOT NULL REFERENCES public.wavey_profiles(id) ON DELETE CASCADE,
    max_uses           INT NOT NULL DEFAULT 5 CHECK (max_uses BETWEEN 1 AND 50),
    uses_count         INT NOT NULL DEFAULT 0 CHECK (uses_count >= 0),
    expires_at         TIMESTAMPTZ NOT NULL DEFAULT (NOW() + INTERVAL '72 hours'),
    revoked_at         TIMESTAMPTZ,
    created_at         TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_invite_tokens_inviter
    ON public.invite_tokens (inviter_auth_id, expires_at DESC);

-- ============================================================================
-- 3. Bloqueos entre usuarios (efecto bilateral en visibilidad)
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.user_blocks (
    id                 UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    blocker_auth_id    UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    blocked_auth_id    UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    blocked_profile_id TEXT NOT NULL REFERENCES public.wavey_profiles(id) ON DELETE CASCADE,
    created_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT user_blocks_no_self CHECK (blocker_auth_id <> blocked_auth_id),
    CONSTRAINT uq_user_blocks_pair UNIQUE (blocker_auth_id, blocked_auth_id)
);

CREATE INDEX IF NOT EXISTS idx_user_blocks_blocked
    ON public.user_blocks (blocked_auth_id);

-- ============================================================================
-- 4. Reportes de seguridad / abuso (App Store 1.2 & Play Store UGC)
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.user_reports (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reporter_auth_id    UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    reported_profile_id TEXT REFERENCES public.wavey_profiles(id) ON DELETE SET NULL,
    reported_auth_id    UUID REFERENCES auth.users(id) ON DELETE SET NULL,
    target_type         TEXT NOT NULL CHECK (target_type IN ('profile', 'event', 'meeting')),
    target_id           TEXT NOT NULL,
    reason              TEXT NOT NULL CHECK (
                            reason IN (
                                'harassment',
                                'spam',
                                'fake_profile',
                                'underage',
                                'inappropriate_content',
                                'safety_concern'
                            )
                        ),
    details             TEXT NOT NULL DEFAULT '' CHECK (char_length(details) <= 1000),
    status              TEXT NOT NULL DEFAULT 'open' CHECK (status IN ('open', 'reviewing', 'resolved', 'dismissed')),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_user_reports_reporter
    ON public.user_reports (reporter_auth_id, created_at DESC);
```

### 2.2 Políticas RLS (Row Level Security)

```sql
ALTER TABLE public.friendships   ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.invite_tokens ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.user_blocks   ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.user_reports  ENABLE ROW LEVEL SECURITY;

-- FRIENDSHIPS: solo las dos partes ven sus relaciones
CREATE POLICY "friendships_select_participants"
    ON public.friendships FOR SELECT TO authenticated
    USING (
        requester_auth_id = (SELECT auth.uid())
        OR addressee_auth_id = (SELECT auth.uid())
    );

-- Permitir borrar amistad a cualquiera de las dos partes (eliminar amigo / cancelar)
CREATE POLICY "friendships_delete_participants"
    ON public.friendships FOR DELETE TO authenticated
    USING (
        requester_auth_id = (SELECT auth.uid())
        OR addressee_auth_id = (SELECT auth.uid())
    );
-- Nota: INSERT y UPDATE se realizan exclusivamente vía RPC (send_wave / respond_wave / redeem_qr_invite)

-- INVITE TOKENS: solo el creador ve y revoca sus propios tokens
CREATE POLICY "invite_tokens_owner_all"
    ON public.invite_tokens FOR ALL TO authenticated
    USING (inviter_auth_id = (SELECT auth.uid()))
    WITH CHECK (inviter_auth_id = (SELECT auth.uid()));

-- USER BLOCKS: el usuario ve a quién ha bloqueado y puede desbloquear
-- (quien fue bloqueado NO puede leer la tabla directamente para evitar acoso;
--  el filtrado bilateral se hace en RPC/vistas)
CREATE POLICY "user_blocks_select_own"
    ON public.user_blocks FOR SELECT TO authenticated
    USING (blocker_auth_id = (SELECT auth.uid()));

CREATE POLICY "user_blocks_delete_own"
    ON public.user_blocks FOR DELETE TO authenticated
    USING (blocker_auth_id = (SELECT auth.uid()));

-- USER REPORTS: solo insertar reportes propios y ver los que uno envió
CREATE POLICY "user_reports_insert_own"
    ON public.user_reports FOR INSERT TO authenticated
    WITH CHECK (reporter_auth_id = (SELECT auth.uid()));

CREATE POLICY "user_reports_select_own"
    ON public.user_reports FOR SELECT TO authenticated
    USING (reporter_auth_id = (SELECT auth.uid()));
```

### 2.3 RPCs Atómicas (`SECURITY DEFINER`)

```sql
-- Helper interno: comprueba si existe bloqueo en cualquier dirección
CREATE OR REPLACE FUNCTION public.has_block_between(uid_a UUID, uid_b UUID)
RETURNS BOOLEAN
LANGUAGE sql STABLE SECURITY DEFINER SET search_path = public
AS $$
    SELECT EXISTS (
        SELECT 1 FROM public.user_blocks
        WHERE (blocker_auth_id = uid_a AND blocked_auth_id = uid_b)
           OR (blocker_auth_id = uid_b AND blocked_auth_id = uid_a)
    );
$$;

-- 1. Enviar "Welle" (promueve a 'accepted' si la otra persona ya te envió una)
CREATE OR REPLACE FUNCTION public.send_wave(p_target_profile_id TEXT)
RETURNS public.friendships
LANGUAGE plpgsql SECURITY DEFINER SET search_path = public
AS $$
DECLARE
    v_me_auth        UUID := auth.uid();
    v_me_profile     TEXT;
    v_target_auth    UUID;
    v_existing       public.friendships;
    v_result         public.friendships;
BEGIN
    IF v_me_auth IS NULL THEN
        RAISE EXCEPTION 'Authentifizierung erforderlich';
    END IF;

    SELECT id INTO v_me_profile FROM public.wavey_profiles WHERE auth_user_id = v_me_auth LIMIT 1;
    SELECT auth_user_id INTO v_target_auth FROM public.wavey_profiles WHERE id = p_target_profile_id LIMIT 1;

    IF v_me_profile IS NULL OR v_target_auth IS NULL THEN
        RAISE EXCEPTION 'Profil nicht gefunden';
    END IF;
    IF v_me_auth = v_target_auth THEN
        RAISE EXCEPTION 'Du kannst dir selbst keine Welle senden';
    END IF;
    IF public.has_block_between(v_me_auth, v_target_auth) THEN
        RAISE EXCEPTION 'Aktion nicht möglich';
    END IF;

    SELECT * INTO v_existing
    FROM public.friendships
    WHERE LEAST(requester_auth_id, addressee_auth_id) = LEAST(v_me_auth, v_target_auth)
      AND GREATEST(requester_auth_id, addressee_auth_id) = GREATEST(v_me_auth, v_target_auth)
    FOR UPDATE;

    IF FOUND THEN
        -- Si ya había solicitud entrante del otro usuario -> Match mutuo inmediato!
        IF v_existing.status = 'pending' AND v_existing.addressee_auth_id = v_me_auth THEN
            UPDATE public.friendships
            SET status = 'accepted', updated_at = NOW()
            WHERE id = v_existing.id
            RETURNING * INTO v_result;
            RETURN v_result;
        END IF;

        -- Si estaba declined/cancelled -> reabrir como pending con nuevo solicitante
        IF v_existing.status IN ('declined', 'cancelled') THEN
            UPDATE public.friendships
            SET requester_auth_id = v_me_auth,
                addressee_auth_id = v_target_auth,
                requester_profile_id = v_me_profile,
                addressee_profile_id = p_target_profile_id,
                status = 'pending',
                origin = 'wave',
                updated_at = NOW()
            WHERE id = v_existing.id
            RETURNING * INTO v_result;
            RETURN v_result;
        END IF;

        RETURN v_existing;
    END IF;

    INSERT INTO public.friendships (
        requester_auth_id, addressee_auth_id,
        requester_profile_id, addressee_profile_id,
        status, origin
    ) VALUES (
        v_me_auth, v_target_auth,
        v_me_profile, p_target_profile_id,
        'pending', 'wave'
    )
    RETURNING * INTO v_result;

    RETURN v_result;
END;
$$;

-- 2. Aceptar / Rechazar / Cancelar una "Welle"
CREATE OR REPLACE FUNCTION public.respond_wave(p_friendship_id UUID, p_decision TEXT)
RETURNS public.friendships
LANGUAGE plpgsql SECURITY DEFINER SET search_path = public
AS $$
DECLARE
    v_me     UUID := auth.uid();
    v_row    public.friendships;
    v_result public.friendships;
BEGIN
    IF v_me IS NULL THEN RAISE EXCEPTION 'Authentifizierung erforderlich'; END IF;
    IF p_decision NOT IN ('accepted', 'declined', 'cancelled') THEN
        RAISE EXCEPTION 'Ungültige Entscheidung';
    END IF;

    SELECT * INTO v_row FROM public.friendships WHERE id = p_friendship_id FOR UPDATE;
    IF NOT FOUND THEN RAISE EXCEPTION 'Anfrage nicht gefunden'; END IF;

    IF p_decision IN ('accepted', 'declined') AND v_row.addressee_auth_id <> v_me THEN
        RAISE EXCEPTION 'Nur der Empfänger kann annehmen oder ablehnen';
    END IF;
    IF p_decision = 'cancelled' AND v_row.requester_auth_id <> v_me THEN
        RAISE EXCEPTION 'Nur der Absender kann abbrechen';
    END IF;

    UPDATE public.friendships
    SET status = p_decision, updated_at = NOW()
    WHERE id = p_friendship_id
    RETURNING * INTO v_result;

    RETURN v_result;
END;
$$;

-- 3. Crear token QR de invitación
CREATE OR REPLACE FUNCTION public.create_qr_invite_token(
    p_ttl_hours INT DEFAULT 72,
    p_max_uses  INT DEFAULT 5
)
RETURNS public.invite_tokens
LANGUAGE plpgsql SECURITY DEFINER SET search_path = public
AS $$
DECLARE
    v_me_auth    UUID := auth.uid();
    v_me_profile TEXT;
    v_token      TEXT;
    v_row        public.invite_tokens;
BEGIN
    IF v_me_auth IS NULL THEN RAISE EXCEPTION 'Authentifizierung erforderlich'; END IF;
    SELECT id INTO v_me_profile FROM public.wavey_profiles WHERE auth_user_id = v_me_auth LIMIT 1;
    IF v_me_profile IS NULL THEN RAISE EXCEPTION 'Profil nicht gefunden'; END IF;

    -- Token URL-safe de 16 bytes (22 chars aprox.)
    v_token := replace(replace(encode(gen_random_bytes(16), 'base64'), '+', '-'), '/', '_');
    v_token := rtrim(v_token, '=');

    INSERT INTO public.invite_tokens (
        token, inviter_auth_id, inviter_profile_id, max_uses, expires_at
    ) VALUES (
        v_token, v_me_auth, v_me_profile,
        LEAST(GREATEST(p_max_uses, 1), 50),
        NOW() + make_interval(hours => LEAST(GREATEST(p_ttl_hours, 1), 168))
    )
    RETURNING * INTO v_row;

    RETURN v_row;
END;
$$;

-- 4. Canjear QR -> conecta como amigos directamente (origin = 'qr_invite')
CREATE OR REPLACE FUNCTION public.redeem_qr_invite(p_token TEXT)
RETURNS public.friendships
LANGUAGE plpgsql SECURITY DEFINER SET search_path = public
AS $$
DECLARE
    v_me_auth    UUID := auth.uid();
    v_me_profile TEXT;
    v_inv        public.invite_tokens;
    v_result     public.friendships;
BEGIN
    IF v_me_auth IS NULL THEN RAISE EXCEPTION 'Authentifizierung erforderlich'; END IF;
    SELECT id INTO v_me_profile FROM public.wavey_profiles WHERE auth_user_id = v_me_auth LIMIT 1;
    IF v_me_profile IS NULL THEN RAISE EXCEPTION 'Bitte vervollständige zuerst dein Profil'; END IF;

    SELECT * INTO v_inv FROM public.invite_tokens WHERE token = p_token FOR UPDATE;
    IF NOT FOUND OR v_inv.revoked_at IS NOT NULL OR v_inv.expires_at < NOW() THEN
        RAISE EXCEPTION 'Einladungs-QR ist ungültig oder abgelaufen';
    END IF;
    IF v_inv.uses_count >= v_inv.max_uses THEN
        RAISE EXCEPTION 'Dieser QR-Code wurde bereits maximal genutzt';
    END IF;
    IF v_inv.inviter_auth_id = v_me_auth THEN
        RAISE EXCEPTION 'Du kannst deinen eigenen QR-Code nicht einlösen';
    END IF;
    IF public.has_block_between(v_me_auth, v_inv.inviter_auth_id) THEN
        RAISE EXCEPTION 'Verbindung nicht möglich';
    END IF;

    UPDATE public.invite_tokens SET uses_count = uses_count + 1 WHERE token = p_token;

    INSERT INTO public.friendships (
        requester_auth_id, addressee_auth_id,
        requester_profile_id, addressee_profile_id,
        status, origin
    ) VALUES (
        v_inv.inviter_auth_id, v_me_auth,
        v_inv.inviter_profile_id, v_me_profile,
        'accepted', 'qr_invite'
    )
    ON CONFLICT (LEAST(requester_auth_id, addressee_auth_id), GREATEST(requester_auth_id, addressee_auth_id))
    DO UPDATE SET status = 'accepted', origin = 'qr_invite', updated_at = NOW()
    RETURNING * INTO v_result;

    RETURN v_result;
END;
$$;

-- 5. Bloquear usuario + limpiar amistades/solicitudes atómicamente
CREATE OR REPLACE FUNCTION public.block_user(p_target_profile_id TEXT)
RETURNS VOID
LANGUAGE plpgsql SECURITY DEFINER SET search_path = public
AS $$
DECLARE
    v_me_auth     UUID := auth.uid();
    v_target_auth UUID;
BEGIN
    IF v_me_auth IS NULL THEN RAISE EXCEPTION 'Authentifizierung erforderlich'; END IF;
    SELECT auth_user_id INTO v_target_auth FROM public.wavey_profiles WHERE id = p_target_profile_id LIMIT 1;
    IF v_target_auth IS NULL OR v_target_auth = v_me_auth THEN
        RAISE EXCEPTION 'Ungültiges Profil';
    END IF;

    INSERT INTO public.user_blocks (blocker_auth_id, blocked_auth_id, blocked_profile_id)
    VALUES (v_me_auth, v_target_auth, p_target_profile_id)
    ON CONFLICT (blocker_auth_id, blocked_auth_id) DO NOTHING;

    DELETE FROM public.friendships
    WHERE LEAST(requester_auth_id, addressee_auth_id) = LEAST(v_me_auth, v_target_auth)
      AND GREATEST(requester_auth_id, addressee_auth_id) = GREATEST(v_me_auth, v_target_auth);
END;
$$;

GRANT EXECUTE ON FUNCTION public.send_wave(TEXT) TO authenticated;
GRANT EXECUTE ON FUNCTION public.respond_wave(UUID, TEXT) TO authenticated;
GRANT EXECUTE ON FUNCTION public.create_qr_invite_token(INT, INT) TO authenticated;
GRANT EXECUTE ON FUNCTION public.redeem_qr_invite(TEXT) TO authenticated;
GRANT EXECUTE ON FUNCTION public.block_user(TEXT) TO authenticated;
```

> **Recordatorio DSGVO (`delete-account`)**: Al usar `ON DELETE CASCADE` sobre `auth.users(id)` en `friendships`, `invite_tokens` y `user_blocks`, cuando nuestra Edge Function `supabase/functions/delete-account/index.ts` llame a `auth.admin.deleteUser(userId)`, Postgres purgará automáticamente todas sus amistades, QR tokens y bloqueos sin dejar huérfanos. En `user_reports` el `reported_auth_id` pasa a `NULL` para conservar auditoría legal anónima si hubo incidente grave.

---

## 3. Máquina de Estados de Amistad (`Welle`)

```mermaid
stateDiagram-v2
    [*] --> None
    None --> PendingOutgoing : A pulsa Welle senden (send_wave)
    None --> Accepted : B escanea QR de A (redeem_qr_invite)
    PendingOutgoing --> None : A cancela (cancelled)
    PendingOutgoing --> Accepted : B acepta o envia Welle mutua
    PendingOutgoing --> Declined : B rechaza (declined)
    Declined --> PendingOutgoing : Nuevo intento posterior
    Accepted --> None : Eliminar amistad (DELETE)
    Accepted --> Blocked : Bloqueo (block_user)
    PendingOutgoing --> Blocked : Bloqueo (block_user)
    Blocked --> None : Desbloquear (DELETE user_blocks)
```

### Mapeo de Estado → UI en `UserProfileDetailView` y `DiscoveryListView`

| Estado visto por el usuario actual | Etiqueta en botón principal | Acción al tocar |
|---|---|---|
| `none` / `declined` / `cancelled` | `Welle senden` | Llama `sendWave(person.id)` |
| `pending` (yo soy `requester`) | `Welle gesendet · Zurückziehen` | Llama `respondWave(id, .cancelled)` |
| `pending` (yo soy `addressee`) | `Annehmen` + botón secundario `Ablehnen` | `respondWave(id, .accepted / .declined)` |
| `accepted` | `Auf deiner Welle ✓` | Abre menú: `Treffen vorschlagen` / `Verbindung lösen` |
| `blocked` | *(Perfil oculto en todas las listas)* | Solo visible en `Einstellungen → Blockierte Konten` |

---

## 4. Arquitectura del QR de Invitación

### 4.1 Formato de Payload (URI + Deep Link)
Usa **siempre una URL HTTPS con Universal Link / App Link** y soporta el esquema custom como fallback:

```text
https://wavey.app/invite/<token>
wavey://invite/<token>
```

Parser puro en `WaveyCore` (`InviteLinkParser`):
1. Acepta tanto `https://wavey.app/invite/<token>` como `wavey://invite/<token>` o un token alfanumérico/base64url directo (`^[A-Za-z0-9_-]{12,64}$`).
2. Extrae `<token>` de forma segura y rechaza cualquier otro dominio o texto arbitrario (protección contra phishing / QR malicioso).

### 4.2 Implementación Nativa por Plataforma (Sin Bloat)

| Capacidad | Android (`Concept-Wavey-Android`) | iOS (`Concept-Wavey-IOS`) |
|---|---|---|
| **Generar QR** | `com.google.zxing:core` (solo `QRCodeWriter` → `Bitmap` → `ImageBitmap`, ~500 KB, sin permisos) | Nativo `CoreImage` (`CIFilter.qrCodeGenerator()` + escala `CGAffineTransform` sin blur) — **0 librerías externas** |
| **Escanear QR** | **Google Play Services Code Scanner** (`com.google.android.gms:play-services-code-scanner`) — **no pide permiso `CAMERA`**, usa la UI de escaneo del sistema | Nativo `VisionKit` (`DataScannerViewController`, iOS 16+) con fallback `AVCaptureSession` |
| **Deep Link** | `<intent-filter>` en `AndroidManifest.xml` para `wavey://invite` y `https://wavey.app/invite` → `MainActivity` | `.onOpenURL { url in ... }` en `WaveyApp.swift` + Associated Domains (`applinks:wavey.app`) |
| **Compartir link** | `Intent.ACTION_SEND` (`text/plain`) | `ShareLink(item: inviteURL)` nativo de SwiftUI |

### 4.3 Flujo UX del QR
1. **Mostrar mi QR**: Botón `"Freund per QR einladen"` en `ProfilePassView` (y en el empty state de `FREUNDE EINLADEN`).
   - Al abrir la hoja, llama a `createQrInviteToken()` (o reutiliza el token activo no expirado en caché).
   - Muestra el QR en tarjeta editorial Wavey + texto de caducidad (`Gültig 72 Std. · max. 5 Nutzungen`) + botones `Link teilen` y `Neuen Code erzeugen`.
2. **Escanear QR**: Botón `"QR scannen"` en la misma hoja (pestaña `Mein QR` / `Scannen`) o desde `FriendsInboxView`.
   - Al detectar un código válido, parsea el token con `InviteLinkParser`.
   - Llama a `redeemQrInvite(token)` → muestra toast `"Mit <Name> verbunden!"` y recarga `acceptedFriends`.

---

## 5. Lista Real en `FREUNDE EINLADEN` (Event Composer)

Actualmente `EventComposerModalView` recibe `people: List<Person>` (que contiene todos los perfiles de descubrimiento / seed).

### Cambios exactos a realizar
1. **Fuente de datos**: En `RootView` (Android: `RootView.kt`, iOS: `RootView.swift` / `RootView+EventComposer.swift`), pasar `friends = socialGraphVM.acceptedFriends` en lugar de `discoveryVM.people` al parámetro de amigos de `EventComposerModalView`.
2. **Empty State cuando `friends.isEmpty()`**:
   - Mostrar dentro de la tarjeta `FREUNDE EINLADEN` un mensaje breve: `"Noch keine Freunde auf deiner Welle"` + botón compacto `"Per QR einladen"` que abre `QrInviteSheetView`.
   - En cuanto el usuario escanea o comparte el QR y se acepta la amistad, la fila cascada (`CascadingPlusRail`) se llena automáticamente con sus amigos reales.
3. **Validación al publicar evento**:
   - `calendar_events.invited_friend_ids` guarda los `profile.id` de los amigos seleccionados (ya existe la columna `TEXT[]` en Postgres!).
   - Filtrar automáticamente cualquier ID que pertenezca a `socialGraphVM.blockedProfileIds`.

---

## 6. Bloquear y Reportar (Trust & Safety — App Store & Play Store)

> **Por qué es bloqueante para publicar**: Apple (App Store Review Guideline 1.2 *User Generated Content*) y Google Play exigen 4 mecanismos visibles en toda app social:
> 1. Filtrado/reporte de contenido inapropiado (`Melden`).
> 2. Mecanismo para bloquear usuarios abusivos con efecto **inmediato** (`Blockieren`).
> 3. Términos/edad 18+ y política de privacidad (ya implementados).
> 4. Contacto visible para reportes (ya incluido en `Impressum` / `DSGVO`).

### 6.1 Puntos de entrada en la UI
- **En `UserProfileDetailView`** (esquina superior derecha `⋯`):
  - `Nutzer melden` → abre `ReportUserSheetView` con motivos en alemán:
    - `Belästigung oder unangemessenes Verhalten` (`harassment`)
    - `Spam oder Werbung` (`spam`)
    - `Fake-Profil` (`fake_profile`)
    - `Minderjährig (unter 18)` (`underage`)
    - `Unangemessene Inhalte` (`inappropriate_content`)
    - `Sicherheitsbedenken` (`safety_concern`)
    - Campo opcional de detalles (`max 1000 Zeichen`) + checkbox pre-marcada `"Diesen Nutzer gleichzeitig blockieren"`.
  - `Nutzer blockieren` → diálogo de confirmación breve (`"<Name> wird ausgeblendet und kann dir keine Wellen oder Einladungen mehr senden."`).
- **En `EventDetailSheetView`**:
  - Acción `Event melden` (`target_type = 'event'`, `target_id = event.id`).
- **En `ProfileSettingsCard` / `ProfileSettingsCardView`**:
  - Fila `Blockierte Konten (N)` → abre `BlockedUsersSheetView` para ver la lista y pulsar `Entblocken`.

### 6.2 Filtrado inmediato en cliente (Zero Latency)
Al ejecutar `socialGraphVM.blockUser(profileId)`:
1. Agrega `profileId` a `blockedProfileIds` **antes** de esperar red (optimistic UI).
2. Elimina ese perfil de `acceptedFriends`, `incomingRequests` y `outgoingRequests`.
3. `DiscoveryViewModel.filteredPeople(...)` excluye `person.id in blockedProfileIds` (además de `mutedPersonIds`).
4. `MapCalendarViewModel` excluye eventos creados por usuarios bloqueados.
5. En segundo plano llama a la RPC `block_user(p_target_profile_id)`. Si falla por red, revierte y muestra toast de error.

---

## 7. Contratos en `WaveyCore` (Kotlin & Swift)

### 7.1 Modelos de dominio (espejo 1:1 en ambos lenguajes)

**Kotlin (`wavey-core/src/main/kotlin/com/wavey/core/social/SocialGraphModels.kt`)**:
```kotlin
enum class FriendshipStatus { PENDING, ACCEPTED, DECLINED, CANCELLED }
enum class FriendshipOrigin { WAVE, QR_INVITE, EVENT }

data class Friendship(
    val id: String,
    val requesterAuthId: String,
    val addresseeAuthId: String,
    val requesterProfileId: String,
    val addresseeProfileId: String,
    val status: FriendshipStatus,
    val origin: FriendshipOrigin,
    val createdAtIso: String,
)

data class FriendInviteToken(
    val token: String,
    val inviteUrl: String, // "https://wavey.app/invite/$token"
    val maxUses: Int,
    val usesCount: Int,
    val expiresAtIso: String,
)

enum class ReportTargetType(val wireValue: String) {
    PROFILE("profile"), EVENT("event"), MEETING("meeting")
}

enum class ReportReason(val wireValue: String, val labelDe: String) {
    HARASSMENT("harassment", "Belästigung oder unangemessenes Verhalten"),
    SPAM("spam", "Spam oder Werbung"),
    FAKE_PROFILE("fake_profile", "Fake-Profil"),
    UNDERAGE("underage", "Minderjährig (unter 18)"),
    INAPPROPRIATE_CONTENT("inappropriate_content", "Unangemessene Inhalte"),
    SAFETY_CONCERN("safety_concern", "Sicherheitsbedenken"),
}
```

**Swift (`Sources/WaveyCore/Social/SocialGraphModels.swift`)**:
```swift
public enum FriendshipStatus: String, Codable, Sendable { case pending, accepted, declined, cancelled }
public enum FriendshipOrigin: String, Codable, Sendable { case wave, qrInvite = "qr_invite", event }

public struct Friendship: Identifiable, Codable, Hashable, Sendable {
    public let id: String
    public let requesterAuthId: String
    public let addresseeAuthId: String
    public let requesterProfileId: String
    public let addresseeProfileId: String
    public let status: FriendshipStatus
    public let origin: FriendshipOrigin
    public let createdAt: String
}

public struct FriendInviteToken: Identifiable, Codable, Hashable, Sendable {
    public var id: String { token }
    public let token: String
    public let maxUses: Int
    public let usesCount: Int
    public let expiresAt: String
    public var inviteURL: URL { URL(string: "https://wavey.app/invite/\(token)")! }
}
```

### 7.2 Contrato de Repositorio (`SocialGraphRepository`)

```kotlin
interface SocialGraphRepository {
    suspend fun fetchFriendships(): List<Friendship>
    suspend fun sendWave(targetProfileId: String): Friendship
    suspend fun respondWave(friendshipId: String, decision: FriendshipStatus): Friendship
    suspend fun removeFriendship(friendshipId: String)

    suspend fun createQrInviteToken(ttlHours: Int = 72, maxUses: Int = 5): FriendInviteToken
    suspend fun redeemQrInvite(token: String): Friendship

    suspend fun fetchBlockedProfileIds(): Set<String>
    suspend fun blockUser(targetProfileId: String)
    suspend fun unblockUser(targetProfileId: String)

    suspend fun reportTarget(
        targetType: ReportTargetType,
        targetId: String,
        reportedProfileId: String?,
        reason: ReportReason,
        details: String,
    )
}
```

*(En Swift, idéntico protocolo `public protocol SocialGraphRepository: Sendable` con métodos `async throws`.)*

---

## 8. Mapa Exacto de Archivos a Crear y Modificar (`<= 300` líneas c/u)

### Archivos nuevos (Core + UI)

| Capa | Android (`Concept-Wavey-Android`) | iOS (`Concept-Wavey-IOS`) |
|---|---|---|
| **SQL** | `supabase/migrations/<ts>_social_graph_qr_and_safety.sql` | `supabase/migrations/<ts>_social_graph_qr_and_safety.sql` |
| **Core Models** | `wavey-core/.../social/SocialGraphModels.kt` | `Sources/WaveyCore/Social/SocialGraphModels.swift` |
| **Core Parser** | `wavey-core/.../social/InviteLinkParser.kt` | `Sources/WaveyCore/Social/InviteLinkParser.swift` |
| **Core Contract** | `wavey-core/.../social/SocialGraphRepository.kt` | `Sources/WaveyCore/Social/SocialGraphRepository.swift` |
| **Core Data** | `wavey-core/.../data/PostgresSocialGraphRepository.kt` | `Sources/WaveyCore/Data/PostgresSocialGraphRepository.swift` |
| **Core Offline** | `wavey-core/.../data/InMemorySocialGraphStore.kt` | `Sources/WaveyCore/Data/InMemorySocialGraphStore.swift` |
| **UI ViewModel** | `wavey-ui/.../social/SocialGraphViewModel.kt` | `Sources/WaveyUI/Social/SocialGraphViewModel.swift` |
| **UI Friends** | `wavey-ui/.../social/FriendsInboxView.kt` | `Sources/WaveyUI/Social/FriendsInboxView.swift` |
| **UI QR** | `wavey-ui/.../social/QrInviteSheetView.kt` | `Sources/WaveyUI/Social/QrInviteSheetView.swift` |
| **UI Safety** | `wavey-ui/.../social/ReportAndBlockSheets.kt` | `Sources/WaveyUI/Social/ReportAndBlockSheets.swift` |
| **Tests** | `wavey-core/src/test/.../social/SocialGraphTests.kt` | `Tests/WaveyCoreTests/SocialGraphTests.swift` |

### Archivos existentes a conectar
1. **DI (`AppContainer`)**: Instanciar y exponer `socialGraphRepository` en `WaveyAppContainer` (Android y iOS).
2. **`PostgresPostgRESTClient`**: Añadir método `delete(path, query)` (necesario para `removeFriendship` y `unblockUser`) y verificar que `rpc(...)` envíe el JWT del usuario autenticado.
3. **`DiscoveryViewModel`**: Sustituir `wavedIds` local por lectura/delegación a `SocialGraphViewModel` y filtrar `blockedProfileIds`.
4. **`UserProfileDetailView`**: Botón de estado de `Welle` dinámico + menú `⋯` con `Melden` y `Blockieren`.
5. **`EventComposerModalView`**: Conectar `FREUNDE EINLADEN` a `socialGraphVM.acceptedFriends` + botón `Per QR einladen` cuando la lista esté vacía.
6. **`ProfilePassView` & `ProfileSettingsCard`**: Añadir acceso directo a `Freunde & QR-Einladung` y `Blockierte Konten`.
7. **`RootView` + `MainActivity` / `WaveyApp`**: Conectar `SocialGraphViewModel` en el `.task` / `LaunchedEffect` inicial y manejar el deep link entrante `wavey://invite/<token>`.

---

## 9. Plan de Implementación Paso a Paso (Checklist)

Construye en este orden exacto para poder compilar y probar cada bloque sin bloquearte:

- [ ] **Paso 1 — Migración Supabase**: Aplica el SQL de la sección 2 con `supabase db query --linked -f ...`, comprueba RLS con `supabase db advisors --linked --type security` y prueba las 5 RPCs con 2 cuentas reales de test.
- [ ] **Paso 2 — `WaveyCore` + Tests Unitarios**: Crea `SocialGraphModels`, `InviteLinkParser`, `SocialGraphRepository`, `InMemorySocialGraphStore` y `PostgresSocialGraphRepository` (añadiendo `delete()` a `PostgresPostgRESTClient`). Escribe tests para `InviteLinkParser` y para las transiciones de estado en `InMemorySocialGraphStore`.
- [ ] **Paso 3 — `SocialGraphViewModel`**: Expón propiedades derivadas limpias (`acceptedFriends`, `incomingRequests`, `outgoingRequests`, `blockedProfileIds`, `friendshipStatus(for:)`) y métodos con Optimistic UI (`sendWave`, `acceptWave`, `declineWave`, `cancelWave`, `generateQr`, `redeemQr`, `block`, `unblock`, `report`).
- [ ] **Paso 4 — `Welle senden`, Inbox y `FREUNDE EINLADEN`**: Conecta `UserProfileDetailView` y `DiscoveryListView` al estado real de amistad, crea `FriendsInboxView` (tabs `Freunde` / `Anfragen`) y conecta `EventComposerModalView` a `acceptedFriends`.
- [ ] **Paso 5 — QR de Invitación + Deep Links**: Crea `QrInviteSheetView` (generación nativa `CoreImage` / `zxing:core`, escaneo `VisionKit` / `play-services-code-scanner`) y conecta `onOpenURL` / `Intent.ACTION_VIEW`.
- [ ] **Paso 6 — Bloquear y Reportar**: Crea `ReportAndBlockSheets` + `BlockedUsersSheetView`, añade el menú `⋯` en `UserProfileDetailView` y `EventDetailSheetView`, y valida el filtrado instantáneo en Discovery, Mapa y Eventos.

---

## 10. Matriz de Pruebas Antes de Release

| Escenario | Resultado esperado |
|---|---|
| Usuario A envía `Welle` a B, B también envía `Welle` a A | Sin duplicados en DB; la fila pasa automáticamente a `accepted` |
| B rechaza `Welle` de A | Estado pasa a `declined`; A no puede aceptar su propia solicitud |
| A genera QR, B lo escanea | `uses_count` sube +1, ambos quedan en `accepted` (`origin = 'qr_invite'`) y aparecen en `FREUNDE EINLADEN` |
| A escanea su propio QR o uno caducado | RPC devuelve error legible en alemán, sin modificar DB |
| A bloquea a B | B desaparece al instante del feed/mapa/amigos de A, la amistad se borra y B no puede enviar nuevas `Wellen` ni canjear QRs de A |
| A reporta a B con motivo `harassment` | Fila insertada en `user_reports` con `status = 'open'`; si marcó bloquear, también se ejecuta `block_user` |
| A borra su cuenta (`delete-account`) | Se eliminan en cascada sus filas de `friendships`, `invite_tokens` y `user_blocks` |

---

## 11. Evolución de Producto: Doble Opt-In Silencioso Post-Encuentro *(Fase Posterior)*

### 11.1 Principio de diseño ("Química orgánica IRL, cero flirting en frío")
Cuando personas afines coinciden en micro-grupos reales (*4er-Tisch*, *Social Run*, *Kaffee & Talk*), la química humana (amistad profunda o interés 1-a-1) surge de forma natural. Wavey **prohíbe por diseño la caza en frío** (sin swipes 1-a-1, sin DMs a desconocidos, sin etiquetas de dating), pero ofrece una salida elegante, segura y 100% consentida **solo después de haberse conocido en persona**.

### 11.2 Flujo UX privado post-encuentro
Tras finalizar un encuentro verificado en grupo (3–6 participantes), la app muestra un breve *sheet* privado a cada asistente (*"Mit wem von heute möchtest du gerne wieder etwas unternehmen?"*):

| Señal elegida | Etiqueta UI (DE) | Qué significa | Visibilidad |
|---|---|---|---|
| `wave` | 🌊 **Auf meiner Welle** | Amistad / volver a coincidir en planes y grupos | Si ambos la marcan → amistad `accepted` (`origin = 'meetup_feedback'`). |
| `one_on_one` | ✨ **Gerne mal zu zweit** | Abierto a quedar a solas (ej. un café 1-a-1) | **100% invisible** salvo que **ambas personas** lo marquen. Si solo uno lo marca, la otra persona jamás se entera (cero incomodidad, cero rechazo público). |
| `comfort_flag` *(privado)* | *(Check discreto)* | *"Hast du dich heute mit allen wohlgefühlt?"* | Interno de Trust & Safety: reduce silenciosamente la prioridad en mesas mixtas si se repite con distintos usuarios. |

### 11.3 Arquitectura de datos y privacidad (Zero-Leak RLS)
El requisito técnico crítico es que **el cliente NUNCA pueda consultar señales unilaterales enviadas hacia él** (ni siquiera inspeccionando tráfico PostgREST):

```sql
CREATE TABLE IF NOT EXISTS public.post_meetup_signals (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id          TEXT NOT NULL,
    sender_auth_id    UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    sender_profile_id TEXT NOT NULL REFERENCES public.wavey_profiles(id) ON DELETE CASCADE,
    target_profile_id TEXT NOT NULL REFERENCES public.wavey_profiles(id) ON DELETE CASCADE,
    signal_kind       TEXT NOT NULL CHECK (signal_kind IN ('wave', 'one_on_one')),
    comfort_ok        BOOLEAN NOT NULL DEFAULT TRUE,
    created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (event_id, sender_profile_id, target_profile_id),
    CHECK (sender_profile_id <> target_profile_id)
);

-- RLS estricto: un usuario SOLO puede leer las señales que ÉL envió.
-- Nunca puede hacer SELECT sobre target_profile_id = su propio perfil.
ALTER TABLE public.post_meetup_signals ENABLE ROW LEVEL SECURITY;

CREATE POLICY "post_meetup_signals_sender_only"
    ON public.post_meetup_signals FOR SELECT TO authenticated
    USING (sender_auth_id = (SELECT auth.uid()));
```

- **Escritura y revelación únicamente vía RPC `SECURITY DEFINER`** (`submit_post_meetup_signal(p_event_id, p_target_profile_id, p_signal_kind, p_comfort_ok)`):
  1. Verifica que no exista bloqueo (`has_block_between`) y que ambos asistieron al encuentro.
  2. Inserta/actualiza la señal del emisor.
  3. Comprueba en servidor si existe la señal recíproca del destinatario para ese `event_id`:
     - Si ambos marcaron `one_on_one` → devuelve `mutual_match = 'one_on_one'` y crea/actualiza la conexión en `friendships` habilitando el contacto directo 1-a-1.
     - Si ambos marcaron al menos `wave` (incluyendo un caso `one_on_one` + `wave`) → devuelve únicamente `mutual_match = 'wave'` (manteniendo **en secreto** el `one_on_one` unilateral) y promueve amistad `accepted`.
     - Si aún no hay reciprocidad → devuelve `mutual_match = 'none'`.

### 11.4 Evolución del modelo actual y valor estratégico (Moat)
- **Conexión con el código actual**: El campo `Person.theyWantMeetAgain` (`WaveyCore` / `wavey-core`) solo debe poblarse a partir de coincidencias **mutuas** resueltas en servidor, nunca desde señales unilaterales.
- **Feedback loop de afinidad (5D → 12D)**: Cada coincidencia mutua real post-encuentro alimenta el motor de vectorización/resonancia (ver `docs/ARCHITECTURE_VECTOR_NN_VOICE_PLAN.md`), convirtiendo las señales físicas verificadas en un dataset propietario irreplicable por competidores.
