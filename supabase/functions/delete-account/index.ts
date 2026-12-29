import "jsr:@supabase/functions-js/edge-runtime.d.ts";
import { createClient } from "jsr:@supabase/supabase-js@2";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
};

function jsonResponse(body: Record<string, unknown>, status = 200): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: { ...corsHeaders, "Content-Type": "application/json" },
  });
}

Deno.serve(async (req: Request) => {
  if (req.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }
  if (req.method !== "POST") {
    return jsonResponse({ ok: false, error: "Method not allowed" }, 405);
  }

  const supabaseUrl = Deno.env.get("SUPABASE_URL") ?? "";
  const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY") ?? "";
  const anonKey = Deno.env.get("SUPABASE_ANON_KEY") ?? "";

  if (!supabaseUrl || !serviceRoleKey) {
    return jsonResponse({ ok: false, error: "Server configuration incomplete" }, 500);
  }

  const authHeader = req.headers.get("Authorization") ?? "";
  const token = authHeader.startsWith("Bearer ") ? authHeader.slice(7).trim() : "";
  if (!token) {
    return jsonResponse({ ok: false, error: "Authentifizierung erforderlich." }, 401);
  }

  // Verify the caller's session directly against Supabase Auth (never trust unverified JWT claims)
  const userClient = createClient(supabaseUrl, anonKey || serviceRoleKey, {
    auth: { persistSession: false, autoRefreshToken: false },
  });
  const { data: userData, error: userError } = await userClient.auth.getUser(token);
  if (userError || !userData?.user?.id) {
    return jsonResponse({ ok: false, error: "Ungültige oder abgelaufene Sitzung." }, 401);
  }

  const userId = userData.user.id;
  const adminClient = createClient(supabaseUrl, serviceRoleKey, {
    auth: { persistSession: false, autoRefreshToken: false },
  });

  try {
    // 1. Purge all uploaded avatar files inside avatars/{userId}/ (DSGVO Art. 17)
    const { data: files } = await adminClient.storage.from("avatars").list(userId, { limit: 100 });
    if (files && files.length > 0) {
      const paths = files.map((f) => `${userId}/${f.name}`);
      await adminClient.storage.from("avatars").remove(paths);
    }

    // 2. Delete user-owned database rows (wavey_profiles cascades to vectors, verifications, reactions, medals)
    await adminClient.from("accepted_meetings").delete().eq("created_by_auth_id", userId);
    await adminClient.from("calendar_events").delete().eq("created_by_auth_id", userId);
    await adminClient.from("map_places").delete().eq("created_by_auth_id", userId);
    await adminClient.from("wavey_profiles").delete().eq("auth_user_id", userId);

    // 3. Permanently delete auth user (App Store & Google Play mandatory requirement)
    const { error: deleteErr } = await adminClient.auth.admin.deleteUser(userId);
    if (deleteErr) {
      console.error("[delete-account] auth.admin.deleteUser error:", deleteErr.message);
      return jsonResponse({ ok: false, error: "Konto konnte nicht gelöscht werden." }, 500);
    }

    return jsonResponse({ ok: true, deleted_user_id: userId }, 200);
  } catch (err) {
    console.error("[delete-account] unexpected error:", err);
    return jsonResponse({ ok: false, error: "Interner Fehler beim Löschen des Kontos." }, 500);
  }
});
