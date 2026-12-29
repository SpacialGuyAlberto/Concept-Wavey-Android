-- ============================================================================
-- Wavey: Persistent Profile Editing, Supabase Storage Avatars Bucket,
--        18+ Onboarding & DSGVO Consent Columns, and Real Account Deletion
-- Linked Supabase Project: boheeokrscxqkxlppnjn
-- ============================================================================

-- 1. Extend public.wavey_profiles with 18+ verification, DSGVO consent & language
ALTER TABLE public.wavey_profiles
    ADD COLUMN IF NOT EXISTS is_adult_verified BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS privacy_accepted_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS preferred_language TEXT NOT NULL DEFAULT 'Deutsch';

-- 2. Allow authenticated users to delete their own owned rows (defense in depth + DSGVO Art. 17)
GRANT DELETE ON public.wavey_profiles,
    public.calendar_events,
    public.accepted_meetings,
    public.map_places
    TO authenticated;

DROP POLICY IF EXISTS "Own delete wavey_profiles" ON public.wavey_profiles;
CREATE POLICY "Own delete wavey_profiles"
    ON public.wavey_profiles FOR DELETE
    TO authenticated
    USING (auth_user_id = (SELECT auth.uid()));

DROP POLICY IF EXISTS "Own delete calendar_events" ON public.calendar_events;
CREATE POLICY "Own delete calendar_events"
    ON public.calendar_events FOR DELETE
    TO authenticated
    USING (created_by_auth_id = (SELECT auth.uid()));

DROP POLICY IF EXISTS "Own delete accepted_meetings" ON public.accepted_meetings;
CREATE POLICY "Own delete accepted_meetings"
    ON public.accepted_meetings FOR DELETE
    TO authenticated
    USING (created_by_auth_id = (SELECT auth.uid()));

DROP POLICY IF EXISTS "Own delete map_places" ON public.map_places;
CREATE POLICY "Own delete map_places"
    ON public.map_places FOR DELETE
    TO authenticated
    USING (created_by_auth_id = (SELECT auth.uid()));

-- 3. Supabase Storage Bucket for Profile Avatars (public read, owner-scoped folder write/upsert/delete)
INSERT INTO storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
VALUES (
    'avatars',
    'avatars',
    TRUE,
    5242880,
    ARRAY['image/jpeg', 'image/png', 'image/webp', 'image/heic']
)
ON CONFLICT (id) DO UPDATE SET
    public = EXCLUDED.public,
    file_size_limit = EXCLUDED.file_size_limit,
    allowed_mime_types = EXCLUDED.allowed_mime_types;

-- Storage RLS policies (SELECT + INSERT + UPDATE required for upsert, plus DELETE for cleanup)
DROP POLICY IF EXISTS "Public read avatars" ON storage.objects;
CREATE POLICY "Public read avatars"
    ON storage.objects FOR SELECT
    TO anon, authenticated
    USING (bucket_id = 'avatars');

DROP POLICY IF EXISTS "Own insert avatars" ON storage.objects;
CREATE POLICY "Own insert avatars"
    ON storage.objects FOR INSERT
    TO authenticated
    WITH CHECK (
        bucket_id = 'avatars'
        AND (storage.foldername(name))[1] = (SELECT auth.uid())::text
    );

DROP POLICY IF EXISTS "Own update avatars" ON storage.objects;
CREATE POLICY "Own update avatars"
    ON storage.objects FOR UPDATE
    TO authenticated
    USING (
        bucket_id = 'avatars'
        AND (storage.foldername(name))[1] = (SELECT auth.uid())::text
    )
    WITH CHECK (
        bucket_id = 'avatars'
        AND (storage.foldername(name))[1] = (SELECT auth.uid())::text
    );

DROP POLICY IF EXISTS "Own delete avatars" ON storage.objects;
CREATE POLICY "Own delete avatars"
    ON storage.objects FOR DELETE
    TO authenticated
    USING (
        bucket_id = 'avatars'
        AND (storage.foldername(name))[1] = (SELECT auth.uid())::text
    );
