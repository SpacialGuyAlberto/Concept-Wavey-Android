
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


