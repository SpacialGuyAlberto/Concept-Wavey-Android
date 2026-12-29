ALTER TABLE public.friendships   ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.invite_tokens ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.user_blocks   ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.user_reports  ENABLE ROW LEVEL SECURITY;

-- FRIENDSHIPS: solo las dos partes ven sus relaciones
DROP POLICY IF EXISTS "friendships_select_participants" ON public.friendships;
CREATE POLICY "friendships_select_participants"
    ON public.friendships FOR SELECT TO authenticated
    USING (
        requester_auth_id = (SELECT auth.uid())
        OR addressee_auth_id = (SELECT auth.uid())
    );

-- Permitir borrar amistad a cualquiera de las dos partes (eliminar amigo / cancelar)
DROP POLICY IF EXISTS "friendships_delete_participants" ON public.friendships;
CREATE POLICY "friendships_delete_participants"
    ON public.friendships FOR DELETE TO authenticated
    USING (
        requester_auth_id = (SELECT auth.uid())
        OR addressee_auth_id = (SELECT auth.uid())
    );
-- Nota: INSERT y UPDATE se realizan exclusivamente vía RPC (send_wave / respond_wave / redeem_qr_invite)

-- INVITE TOKENS: solo el creador ve y revoca sus propios tokens
DROP POLICY IF EXISTS "invite_tokens_owner_all" ON public.invite_tokens;
CREATE POLICY "invite_tokens_owner_all"
    ON public.invite_tokens FOR ALL TO authenticated
    USING (inviter_auth_id = (SELECT auth.uid()))
    WITH CHECK (inviter_auth_id = (SELECT auth.uid()));

-- USER BLOCKS: el usuario ve a quién ha bloqueado y puede desbloquear
-- (quien fue bloqueado NO puede leer la tabla directamente para evitar acoso;
--  el filtrado bilateral se hace en RPC/vistas)
DROP POLICY IF EXISTS "user_blocks_select_own" ON public.user_blocks;
CREATE POLICY "user_blocks_select_own"
    ON public.user_blocks FOR SELECT TO authenticated
    USING (blocker_auth_id = (SELECT auth.uid()));

DROP POLICY IF EXISTS "user_blocks_delete_own" ON public.user_blocks;
CREATE POLICY "user_blocks_delete_own"
    ON public.user_blocks FOR DELETE TO authenticated
    USING (blocker_auth_id = (SELECT auth.uid()));

-- USER REPORTS: solo insertar reportes propios y ver los que uno envió
DROP POLICY IF EXISTS "user_reports_insert_own" ON public.user_reports;
CREATE POLICY "user_reports_insert_own"
    ON public.user_reports FOR INSERT TO authenticated
    WITH CHECK (reporter_auth_id = (SELECT auth.uid()));

DROP POLICY IF EXISTS "user_reports_select_own" ON public.user_reports;
CREATE POLICY "user_reports_select_own"
    ON public.user_reports FOR SELECT TO authenticated
    USING (reporter_auth_id = (SELECT auth.uid()));
