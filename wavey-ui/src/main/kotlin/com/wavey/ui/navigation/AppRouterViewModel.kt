package com.wavey.ui.navigation

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.wavey.core.data.SeedPeopleData
import com.wavey.core.discovery.Person
import com.wavey.core.search.SearchImpulseAction
import com.wavey.core.search.SearchIntentParsing
import com.wavey.core.shared.AnalogEmojiID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class AppRoute(val rawValue: String, val title: String) {
    HOME("home", "Wavey"),
    HUB("hub", "Dein Wellen-Puls"),
    PROFILE("profile", "Mein Profil"),
    TREFFEN("treffen", "Zugesagte Treffen"),
    MAP("map", "3D-Kiezkarte"),
    CALENDAR("calendar", "Smart Calendar"),
    MATCHES("matches", "Wer passt zu mir?"),
    NEARBY("nearby", "In deiner Nähe");

    companion object {
        fun fromRaw(raw: String?): AppRoute? =
            entries.firstOrNull { it.rawValue.equals(raw, ignoreCase = true) }
    }
}

@Stable
class AppRouterViewModel(
    private val intentParser: SearchIntentParsing,
    private val scope: CoroutineScope,
    initialRoute: AppRoute = AppRoute.HOME,
) {
    var activeRoute by mutableStateOf(initialRoute)
    var isDark by mutableStateOf(true)
    var selectedAreaIndex by mutableIntStateOf(0)
    var activeWaveTags by mutableStateOf(listOf("Coffee", "Talks", "Design"))
    var myDailyEmoji by mutableStateOf(AnalogEmojiID.KLAR)
    var toastMessage by mutableStateOf<String?>(null)

    // Home Orb & Modal States
    var quadMenuOpen by mutableStateOf(false)
    var isTalking by mutableStateOf(false)
    var waveEnergized by mutableStateOf(false)
    var homeInput by mutableStateOf("")
    var hubInput by mutableStateOf("")

    var voiceModalOpen by mutableStateOf(false)
    var locationModalOpen by mutableStateOf(false)
    var waveTuneModalOpen by mutableStateOf(false)
    var topMatchModalOpen by mutableStateOf(false)
    var topMatchIndex by mutableIntStateOf(0)
    var sentTopMatchIds by mutableStateOf<Set<String>>(emptySet())
    var kineticModalOpen by mutableStateOf(false)
    var friendsInboxOpen by mutableStateOf(false)
    var qrInviteOpen by mutableStateOf(false)
    var blockedUsersSheetOpen by mutableStateOf(false)
    var reportTargetPerson by mutableStateOf<Person?>(null)
    var blockTargetPerson by mutableStateOf<Person?>(null)
    var stampBreakdownMemberIds by mutableStateOf<List<String>?>(null)

    private var toastJob: Job? = null

    val currentAreaName: String
        get() = SeedPeopleData.areas[selectedAreaIndex % SeedPeopleData.areas.size]

    fun showToast(text: String) {
        WaveyDebugLog.d("Toast", text)
        toastMessage = text
        toastJob?.cancel()
        toastJob = scope.launch {
            delay(2500)
            toastMessage = null
        }
    }

    fun pulseWave() {
        waveEnergized = true
        scope.launch {
            delay(500)
            waveEnergized = false
        }
    }

    fun toggleWaveTag(tag: String) {
        activeWaveTags = if (tag in activeWaveTags) {
            activeWaveTags - tag
        } else {
            activeWaveTags + tag
        }
    }

    fun toggleSentTopMatch(id: String): Boolean {
        return if (id in sentTopMatchIds) {
            sentTopMatchIds = sentTopMatchIds - id
            false
        } else {
            sentTopMatchIds = sentTopMatchIds + id
            true
        }
    }

    fun parseImpulse(rawText: String): SearchImpulseAction {
        voiceModalOpen = false
        quadMenuOpen = false
        return intentParser.parse(rawText)
    }
}
