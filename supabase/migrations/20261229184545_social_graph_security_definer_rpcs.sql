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