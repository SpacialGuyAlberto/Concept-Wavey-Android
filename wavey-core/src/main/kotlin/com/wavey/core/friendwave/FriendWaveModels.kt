package com.wavey.core.friendwave

import com.wavey.core.discovery.PersonalityVector
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SupabaseSession(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String = "",
    @SerialName("user_id") val userId: String = "",
    val email: String = "",
    @SerialName("is_anonymous") val isAnonymous: Boolean = false,
)

@Serializable
data class OralAffinityQuestion(
    val id: String,
    val title: String,
    val prompt: String,
    val placeholder: String,
) {
    companion object {
        val defaultFiveQuestions: List<OralAffinityQuestion> = listOf(
            OralAffinityQuestion(
                id = "q1_vibe",
                title = "1 · Energía social",
                prompt = "¿Cómo es un plan ideal para conocer a alguien nuevo sin sentir presión?",
                placeholder = "Ej. Un café tranquilo o caminar por el parque hablando de proyectos...",
            ),
            OralAffinityQuestion(
                id = "q2_topics",
                title = "2 · Conversaciones & Humor",
                prompt = "¿Qué temas te encienden la conversación y qué tipo de humor conectan contigo?",
                placeholder = "Ej. Humor irónico ligero, música indie, cine, tecnología o filosofía...",
            ),
            OralAffinityQuestion(
                id = "q3_activity",
                title = "3 · Aventura & Cultura",
                prompt = "¿Prefieres planes al aire libre y deporte, o música en vivo, arte y gastronomía?",
                placeholder = "Ej. Bouldering los sábados y conciertos acústicos o tapas por la noche...",
            ),
            OralAffinityQuestion(
                id = "q4_rhythm",
                title = "4 · Ritmo & Espontaneidad",
                prompt = "¿Eres más de improvisar hoy mismo o de organizar planes en grupo pequeño con tiempo?",
                placeholder = "Ej. Me encanta improvisar un café hoy o armar mesas de 3–4 personas...",
            ),
            OralAffinityQuestion(
                id = "q5_values",
                title = "5 · Amistad auténtica",
                prompt = "¿Qué valoras más en una amistad real que dure más allá de un primer encuentro?",
                placeholder = "Ej. Empatía, curiosidad, honestidad y ganas de compartir planes reales...",
            ),
        )
    }
}

@Serializable
data class OralAffinityTurn(
    @SerialName("question_id") val questionId: String,
    val question: String,
    val transcript: String,
)

@Serializable
data class OralAffinityResult(
    val ok: Boolean = true,
    val provider: String = "gemini-4-hydrogen",
    val archetype: String = "Conector Auténtico",
    val summary: String = "",
    val traits: List<String> = emptyList(),
    @SerialName("suggested_interests") val suggestedInterests: List<String> = emptyList(),
    @SerialName("vector_12d") val vector12d: List<Double> = List(12) { 0.28 },
) {
    fun toPersonalityVector5D(): PersonalityVector {
        fun dim(index: Int): Double = vector12d.getOrElse(index) { 0.5 }.coerceIn(0.0, 1.0)
        // Map Friend-Wave 12D normalized dimensions onto Wavey's 5D Resonance Graph:
        // [0:social, 1:humor, 2:outdoor, 3:creative, 4:intellectual, 5:nocturnal,
        //  6:wellness, 7:spontaneity, 8:empathy, 9:group, 10:tech, 11:foodie]
        fun boost(v: Double): Double = (0.35 + v * 1.45).coerceIn(0.15, 0.98)
        return PersonalityVector(
            tiefe = boost((dim(4) + dim(8) + dim(3)) / 3.0),
            energie = boost((dim(0) + dim(2) + dim(5) + dim(7)) / 4.0),
            humor = boost((dim(1) + dim(11)) / 2.0),
            praesenz = boost((dim(8) + dim(9) + dim(0)) / 3.0),
            ruhe = boost((dim(6) + dim(3) + (1.0 - dim(5))) / 3.0),
        )
    }

    companion object {
        val dimensionLabels: List<String> = listOf(
            "Energía social",
            "Humor y ligereza",
            "Aventura y aire libre",
            "Arte y creatividad",
            "Curiosidad intelectual",
            "Vida nocturna",
            "Bienestar y deporte",
            "Espontaneidad",
            "Empatía y apoyo",
            "Grupo vs. 1 a 1",
            "Cultura tech / geek",
            "Gastronomía y viajes",
        )
    }
}

@Serializable
data class SocialAssistantMatchedPerson(
    val id: String = "",
    @SerialName("full_name") val fullName: String = "",
    @SerialName("match_pct") val matchPct: Int = 90,
    @SerialName("distance_meters") val distanceMeters: Double = 450.0,
)

@Serializable
data class SocialAssistantResult(
    val ok: Boolean = true,
    @SerialName("safety_blocked") val safetyBlocked: Boolean = false,
    @SerialName("safety_category") val safetyCategory: String = "none",
    @SerialName("is_self_harm") val isSelfHarm: Boolean = false,
    val tool: String = "find_people_for_activity",
    @SerialName("spoken_reply") val spokenReply: String = "",
    @SerialName("intent_badge") val intentBadge: String = "",
    @SerialName("group_cohesion_pct") val groupCohesionPct: Int = 92,
    @SerialName("matched_people") val matchedPeople: List<SocialAssistantMatchedPerson> = emptyList(),
)

@Serializable
data class MapConciergeResult(
    val ok: Boolean = true,
    val provider: String = "gemini-4-hydrogen",
    @SerialName("spoken_reply") val spokenReply: String = "",
    @SerialName("highlighted_spot_ids") val highlightedSpotIds: List<String> = emptyList(),
    @SerialName("highlighted_friend_ids") val highlightedFriendIds: List<String> = emptyList(),
    @SerialName("wave_mood") val waveMood: String = "deep_harmony",
)

data class SafetyShieldVerdict(
    val isBlocked: Boolean,
    val category: String = "none",
    val riskScore: Double = 0.03,
    val isSelfHarm: Boolean = false,
    val title: String = "",
    val message: String = "",
    val helplineBadge: String? = null,
) {
    companion object {
        val safe = SafetyShieldVerdict(isBlocked = false)
    }
}

data class VisibilitySettings(
    val radiusKm: Double = 5.0,
    val isInvisible: Boolean = false,
    val isLiveNow: Boolean = true,
)

enum class WaveyVoiceOption(
    val apiName: String,
    val displayName: String,
    val subtitle: String,
) {
    AOEDE("Aoede", "Aoede", "Cálida, natural y cercana"),
    PUCK("Puck", "Puck", "Dinámica, espontánea y alegre"),
    LEDA("Leda", "Leda", "Serena, empática y pausada"),
    KORE("Kore", "Kore", "Clara, editorial y expresiva");

    companion object {
        fun fromApiName(raw: String?): WaveyVoiceOption =
            entries.firstOrNull { it.apiName.equals(raw, ignoreCase = true) } ?: AOEDE
    }
}

@Serializable
data class TtsAudioResult(
    val ok: Boolean = false,
    val provider: String = "",
    val voice: String = "Aoede",
    @SerialName("audio_base64") val audioBase64: String? = null,
    @SerialName("mime_type") val mimeType: String = "audio/wav",
    @SerialName("fallback_local_tts") val fallbackLocalTts: Boolean = false,
)

@Serializable
data class TranscribeTurnResult(
    val ok: Boolean = true,
    val provider: String = "local_speech",
    val transcript: String = "",
    @SerialName("host_reaction") val hostReaction: String = "",
)

@Serializable
data class SyncIntentWaveResult(
    val ok: Boolean = true,
    @SerialName("safety_blocked") val safetyBlocked: Boolean = false,
    @SerialName("safety_category") val safetyCategory: String = "none",
    @SerialName("is_self_harm") val isSelfHarm: Boolean = false,
    val summary: String = "",
    @SerialName("group_cohesion_pct") val groupCohesionPct: Int = 91,
    @SerialName("embedded_256d") val embedded256d: Boolean = false,
)

@Serializable
data class ImageModerationResult(
    val allowed: Boolean = true,
    val flag: String = "safe",
    val reason: String = "",
    @SerialName("photo_vector") val photoVector: List<Double> = emptyList(),
)
