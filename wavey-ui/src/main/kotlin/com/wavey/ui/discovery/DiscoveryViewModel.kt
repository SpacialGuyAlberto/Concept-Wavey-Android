package com.wavey.ui.discovery

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.wavey.core.data.SeedPeopleData
import com.wavey.core.discovery.Person
import com.wavey.core.discovery.PersonRepository
import com.wavey.core.discovery.PersonalityVector
import com.wavey.core.discovery.ResonanceCalculating
import com.wavey.core.shared.AnalogEmojiID
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

@Stable
class DiscoveryViewModel(
    private val personRepository: PersonRepository,
    private val resonanceCalculator: ResonanceCalculating,
) {
    var people by mutableStateOf(SeedPeopleData.people)
    var verifications by mutableStateOf(SeedPeopleData.identityVerifications)
    var personalityVectors by mutableStateOf(SeedPeopleData.personalityVectors)
    var wavedIds by mutableStateOf(setOf("maya"))
    var mutedPersonIds by mutableStateOf<Set<String>>(emptySet())
    var personReactions by mutableStateOf(
        mapOf(
            "maya" to AnalogEmojiID.RESONANZ,
            "julia" to AnalogEmojiID.IMPULS,
        ),
    )
    var selectedChannel by mutableStateOf("Alle")
    var searchQuery by mutableStateOf("")
    var selectedPersonId by mutableStateOf<String?>(null)

    suspend fun load() {
        runCatching {
            coroutineScope {
                val p = async { personRepository.fetchPeople() }
                val v = async { personRepository.fetchIdentityVerifications() }
                val vec = async { personRepository.fetchPersonalityVectors() }
                people = p.await()
                verifications = v.await()
                personalityVectors = vec.await()
            }
        }.onFailure {
            people = SeedPeopleData.people
            verifications = SeedPeopleData.identityVerifications
            personalityVectors = SeedPeopleData.personalityVectors
        }
    }

    fun resonance(person: Person, activeWaveTags: List<String>): Int =
        resonanceCalculator.resonancePercentage(person, activeWaveTags)

    fun portrait(vector: PersonalityVector, note: String = ""): String =
        resonanceCalculator.synthesizePortrait(vector, note)

    fun filteredPeople(
        sortByResonance: Boolean,
        activeWaveTags: List<String>,
        blockedProfileIds: Set<String> = emptySet(),
    ): List<Person> {
        val q = searchQuery.trim().lowercase()
        val base = people.filter { person ->
            if (person.id in mutedPersonIds || person.id in blockedProfileIds) return@filter false
            val channelOk = selectedChannel == "Alle" || selectedChannel in person.tags
            val queryOk = q.isEmpty() ||
                person.name.lowercase().contains(q) ||
                person.spot.lowercase().contains(q) ||
                person.area.lowercase().contains(q) ||
                person.moodLabel.lowercase().contains(q) ||
                person.tags.any { it.lowercase().contains(q) }
            channelOk && queryOk
        }
        return if (sortByResonance) {
            base.sortedByDescending { resonance(it, activeWaveTags) }
        } else {
            base.sortedBy { it.distanceMeters }
        }
    }

    val selectedPerson: Person?
        get() = people.firstOrNull { it.id == selectedPersonId }

    fun personById(id: String): Person? = people.firstOrNull { it.id == id }

    fun toggleWave(person: Person): Boolean {
        return if (person.id in wavedIds) {
            wavedIds = wavedIds - person.id
            false
        } else {
            wavedIds = wavedIds + person.id
            true
        }
    }

    fun navigateNeighbor(direction: Int, list: List<Person>) {
        val currentId = selectedPersonId ?: return
        if (list.isEmpty()) return
        val idx = list.indexOfFirst { it.id == currentId }.takeIf { it >= 0 } ?: 0
        val next = (idx + direction + list.size) % list.size
        selectedPersonId = list[next].id
    }

    suspend fun incrementVideoVerification(memberIds: List<String>) {
        runCatching {
            verifications = personRepository.incrementVideoVerification(memberIds)
        }
    }
}
