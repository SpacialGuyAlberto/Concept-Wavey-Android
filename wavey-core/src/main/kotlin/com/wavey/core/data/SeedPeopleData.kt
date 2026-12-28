package com.wavey.core.data

import com.wavey.core.discovery.HighPrecisionMatch
import com.wavey.core.discovery.IdentityVerification
import com.wavey.core.discovery.MatchTag
import com.wavey.core.discovery.Person
import com.wavey.core.discovery.PersonalityVector
import com.wavey.core.map.GeoCoordinate
import com.wavey.core.meetings.MeetingKind
import com.wavey.core.profile.KiezMedal
import com.wavey.core.profile.UserProfile
import com.wavey.core.shared.FlatStampKind

object SeedPeopleData {
    val areas: List<String> = listOf("Hamburg-Mitte", "Sternschanze", "St. Georg")
    val waveTags: List<String> = listOf("Coffee", "Talks", "Design", "Live music", "Outdoors", "Photography")
    val userListChannels: List<String> = listOf("Alle", "Coffee", "Talks", "Design", "Photography", "Live music", "Outdoors")
    val calendarCategories: List<String> = listOf("Alle", "Coffee", "Music", "Outdoors", "Creative")

    val voiceSuggestions: List<String> = listOf(
        "Spontan 60 Min. Kaffee in der Schanze",
        "Offener 4er-Tisch heute Abend",
        "2-für-1 Kiez-Vorteile zeigen",
        "Language Café Deutsch üben",
        "Wer passt heute zu meiner Welle?",
    )

    val luisProfile = UserProfile(
        id = "luis",
        name = "Luis Vega",
        age = 27,
        role = "Produktdesigner & Vinyl-Sammler",
        memberCode = "PASS NO. 00 · SEIT OKT 2025",
        bio = "Mag ehrlichen Filterkaffee, analoge 35mm-Fotografie und ruhige Gespräche im Viertel ohne Handy auf dem Tisch.",
        photoURL = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=300&q=85",
        paletteHexes = listOf("#c9b29b", "#9c664e", "#261e1c", "#3e6b73"),
        verifiedCount = 22,
    )

    val luisVector = PersonalityVector(
        tiefe = 0.84, energie = 0.66, humor = 0.76, praesenz = 0.90, ruhe = 0.82,
    )

    val people: List<Person> = listOf(
        Person(
            id = "maya", name = "Maya Chen", age = 26, area = "Hamburg-Mitte",
            spot = "Café Neustadt", kiezSpot = "Café Neustadt · Mitte",
            tapeNo = "NO. 01 · VINYL & PRINT", sectorCode = "PLAN Q-B2",
            tags = listOf("Coffee", "Talks", "Design"), isLiveNow = true, baseResonance = 96,
            moodLabel = "Ruhig & gesprächig",
            moodAffinityNote = "Gleiche ruhige Stimmung für Filterkaffee und ein ehrliches Gespräch ohne Eile.",
            photoURL = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=760&q=85",
            distanceMeters = 280, distanceLabel = "280 m", activeStatus = "Im Café aktiv",
            geo = GeoCoordinate.fromLegacyMap(63.0, 50.0), paletteHexes = listOf("#dce8e8", "#d5a083", "#231d1b", "#202c2f"),
            avatarStyle = 0, theyWantMeetAgain = true,
        ),
        Person(
            id = "jordan", name = "Jordan Ellis", age = 28, area = "Sternschanze",
            spot = "Rösterei Schanze", kiezSpot = "Rösterei · Schanze",
            tapeNo = "NO. 02 · 35MM ANALOG", sectorCode = "PLAN Q-A4",
            tags = listOf("Coffee", "Photography", "Talks"), isLiveNow = true, baseResonance = 92,
            moodLabel = "Entspannt unterwegs",
            moodAffinityNote = "Ähnlich gelassenes Tempo für einen kurzen Espresso und einen Gang durchs Viertel.",
            photoURL = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=760&q=85",
            distanceMeters = 420, distanceLabel = "420 m", activeStatus = "Vor 4 Min. nah",
            geo = GeoCoordinate.fromLegacyMap(31.0, 41.0), paletteHexes = listOf("#d4dce4", "#9c614a", "#2c2428", "#394c56"),
            avatarStyle = 1, theyWantMeetAgain = false,
        ),
        Person(
            id = "julia", name = "Julia Weber", age = 27, area = "St. Georg",
            spot = "Café Koppel", kiezSpot = "Café Koppel · St. Georg",
            tapeNo = "NO. 04 · ARCHITEKTUR", sectorCode = "PLAN Q-C3",
            tags = listOf("Design", "Live music", "Photography"), isLiveNow = true, baseResonance = 95,
            moodLabel = "Offen & spontan",
            moodAffinityNote = "Eure Stimmung passt gut für eine unkomplizierte Feierabendrunde im Kiez.",
            photoURL = "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=760&q=85",
            distanceMeters = 540, distanceLabel = "540 m", activeStatus = "Offen für Pläne",
            geo = GeoCoordinate.fromLegacyMap(75.0, 61.0), paletteHexes = listOf("#e2d6ca", "#b67f68", "#2d2326", "#3d5854"),
            avatarStyle = 0, theyWantMeetAgain = true,
        ),
        Person(
            id = "lukas", name = "Lukas Brandt", age = 30, area = "St. Georg",
            spot = "Lange Reihe", kiezSpot = "Lange Reihe · St. Georg",
            tapeNo = "NO. 05 · EDITORIAL", sectorCode = "PLAN Q-C1",
            tags = listOf("Talks", "Coffee"), isLiveNow = false, baseResonance = 91,
            moodLabel = "Aufmerksam & ruhig",
            moodAffinityNote = "Sehr nah an deinem Mood: stille Eckcafés und Gespräche ohne Handy auf dem Tisch.",
            photoURL = "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?auto=format&fit=crop&w=760&q=85",
            distanceMeters = 610, distanceLabel = "610 m", activeStatus = "Heute im Viertel",
            geo = GeoCoordinate.fromLegacyMap(71.0, 43.0), paletteHexes = listOf("#d7dfd8", "#c69378", "#2c231e", "#2f4542"),
            avatarStyle = 1, theyWantMeetAgain = true,
        ),
        Person(
            id = "leila", name = "Leila Moreno", age = 25, area = "Hamburg-Mitte",
            spot = "Binnenalster Ufer", kiezSpot = "Binnenalster Ufer",
            tapeNo = "NO. 03 · AKUSTIK & UFER", sectorCode = "PLAN Q-B1",
            tags = listOf("Outdoors", "Live music", "Coffee"), isLiveNow = true, baseResonance = 89,
            moodLabel = "Gelassen am Wasser",
            moodAffinityNote = "Ruhige Wellenlänge für einen langsamen Spaziergang mit Kaffee am Ufer.",
            photoURL = "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=760&q=85",
            distanceMeters = 740, distanceLabel = "740 m", activeStatus = "Heute unterwegs",
            geo = GeoCoordinate.fromLegacyMap(52.0, 38.0), paletteHexes = listOf("#adb5a0", "#bf805d", "#382a2d", "#5c6b4e"),
            avatarStyle = 2, theyWantMeetAgain = true,
        ),
        Person(
            id = "sofia", name = "Sofia Lindqvist", age = 26, area = "Sternschanze",
            spot = "Atelier Schanze", kiezSpot = "Atelier Schanze",
            tapeNo = "NO. 06 · SKETCH & PRINT", sectorCode = "PLAN Q-A2",
            tags = listOf("Design", "Coffee", "Talks"), isLiveNow = false, baseResonance = 94,
            moodLabel = "Kreativ & entspannt",
            moodAffinityNote = "Fast identische Stimmung heute: warme Café-Atmosphäre und leiser Ideenaustausch.",
            photoURL = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=760&q=85",
            distanceMeters = 830, distanceLabel = "830 m", activeStatus = "Offen am Abend",
            geo = GeoCoordinate.fromLegacyMap(37.0, 49.0), paletteHexes = listOf("#e5dcd2", "#d7a892", "#3d2e26", "#35595e"),
            avatarStyle = 0, theyWantMeetAgain = true,
        ),
        Person(
            id = "mateo", name = "Mateo Álvarez", age = 29, area = "Sternschanze",
            spot = "Cantina Schanze", kiezSpot = "Cantina Schanze",
            tapeNo = "NO. 07 · OFFENER TISCH", sectorCode = "PLAN Q-A5",
            tags = listOf("Design", "Outdoors", "Talks"), isLiveNow = true, baseResonance = 89,
            moodLabel = "Herzlich & präsent",
            moodAffinityNote = "Angenehme, unaufgeregte Energie für einen offenen Tisch am frühen Abend.",
            photoURL = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=760&q=85",
            distanceMeters = 920, distanceLabel = "920 m", activeStatus = "Am Tisch aktiv",
            geo = GeoCoordinate.fromLegacyMap(28.0, 62.0), paletteHexes = listOf("#dcd4c8", "#b58367", "#261f1d", "#3e594c"),
            avatarStyle = 1, theyWantMeetAgain = false,
        ),
        Person(
            id = "hannah", name = "Hannah Vogt", age = 24, area = "Hamburg-Mitte",
            spot = "Fleet Weinbar", kiezSpot = "Fleet Weinbar · Neustadt",
            tapeNo = "NO. 08 · VINYL & WEIN", sectorCode = "PLAN Q-B4",
            tags = listOf("Design", "Live music", "Talks"), isLiveNow = false, baseResonance = 90,
            moodLabel = "Leicht & humorvoll",
            moodAffinityNote = "Gute Balance aus Ruhe und feinem Humor für eine kleine Runde am Abend.",
            photoURL = "https://images.unsplash.com/photo-1531746020798-e6953c6e8e04?auto=format&fit=crop&w=760&q=85",
            distanceMeters = 1050, distanceLabel = "1,0 km", activeStatus = "Später offen",
            geo = GeoCoordinate.fromLegacyMap(58.0, 69.0), paletteHexes = listOf("#dde5e2", "#cfa089", "#2b2220", "#485a64"),
            avatarStyle = 2, theyWantMeetAgain = true,
        ),
        Person(
            id = "jonas", name = "Jonas Krüger", age = 31, area = "St. Georg",
            spot = "Außenalster Steg", kiezSpot = "Außenalster Steg",
            tapeNo = "NO. 09 · ALSTER RUN", sectorCode = "PLAN Q-C2",
            tags = listOf("Outdoors", "Coffee", "Photography"), isLiveNow = false, baseResonance = 87,
            moodLabel = "Klar & ausgeglichen",
            moodAffinityNote = "Entspannte Nachmittags-Welle für frische Luft und einen Filterkaffee danach.",
            photoURL = "https://images.unsplash.com/photo-1492562080023-ab3db95bfbce?auto=format&fit=crop&w=760&q=85",
            distanceMeters = 1200, distanceLabel = "1,2 km", activeStatus = "Am Ufer aktiv",
            geo = GeoCoordinate.fromLegacyMap(60.0, 35.0), paletteHexes = listOf("#d6e0d8", "#be8b70", "#2b2420", "#33535b"),
            avatarStyle = 1, theyWantMeetAgain = false,
        ),
        Person(
            id = "clara", name = "Clara Niemann", age = 27, area = "Hamburg-Mitte",
            spot = "Programmkino Mitte", kiezSpot = "Programmkino · Mitte",
            tapeNo = "NO. 10 · 35MM FILM", sectorCode = "PLAN Q-B3",
            tags = listOf("Talks", "Photography", "Coffee"), isLiveNow = false, baseResonance = 92,
            moodLabel = "Neugierig & ruhig",
            moodAffinityNote = "Hoher Einklang bei ruhigen Zweiergesprächen über Alltag, Film und Nachbarschaft.",
            photoURL = "https://images.unsplash.com/photo-1488426862026-3ee34a7d66df?auto=format&fit=crop&w=760&q=85",
            distanceMeters = 1380, distanceLabel = "1,4 km", activeStatus = "Heute Abend offen",
            geo = GeoCoordinate.fromLegacyMap(47.0, 58.0), paletteHexes = listOf("#e2dad2", "#c89278", "#261e1d", "#3a545c"),
            avatarStyle = 0, theyWantMeetAgain = true,
        ),
    )

    val identityVerifications: Map<String, IdentityVerification> = mapOf(
        "maya" to IdentityVerification("maya", 14, 10, 4, listOf("julia", "jordan", "lukas"), "Zuletzt gestern im Café Neustadt bestätigt"),
        "jordan" to IdentityVerification("jordan", 9, 6, 3, listOf("maya", "sofia", "lukas"), "Zuletzt vor 2 Tagen in der Schanze bestätigt"),
        "julia" to IdentityVerification("julia", 12, 9, 3, listOf("maya", "leila", "sofia"), "Zuletzt am Donnerstag im Café Koppel bestätigt"),
        "lukas" to IdentityVerification("lukas", 16, 13, 3, listOf("maya", "julia", "jordan"), "Stammgast · 16× im Kiez verifiziert"),
        "leila" to IdentityVerification("leila", 8, 6, 2, listOf("julia", "maya"), "Zuletzt am Alsterufer bestätigt"),
        "sofia" to IdentityVerification("sofia", 11, 8, 3, listOf("maya", "julia", "jordan"), "Zuletzt im Atelier Schanze bestätigt"),
        "mateo" to IdentityVerification("mateo", 7, 5, 2, listOf("jordan", "sofia"), "Zuletzt am offenen Tisch bestätigt"),
        "hannah" to IdentityVerification("hannah", 6, 4, 2, listOf("maya", "leila"), "Zuletzt in der Fleet Weinbar bestätigt"),
        "jonas" to IdentityVerification("jonas", 10, 8, 2, listOf("lukas", "leila"), "Zuletzt beim Alster Run bestätigt"),
        "clara" to IdentityVerification("clara", 9, 7, 2, listOf("maya", "lukas"), "Zuletzt im Programmkino Mitte bestätigt"),
    )

    val personalityVectors: Map<String, PersonalityVector> = mapOf(
        "maya" to PersonalityVector(tiefe = 0.86, energie = 0.46, humor = 0.58, praesenz = 0.88, ruhe = 0.82),
        "jordan" to PersonalityVector(tiefe = 0.68, energie = 0.54, humor = 0.64, praesenz = 0.78, ruhe = 0.80),
        "leila" to PersonalityVector(tiefe = 0.74, energie = 0.62, humor = 0.60, praesenz = 0.70, ruhe = 0.88),
        "julia" to PersonalityVector(tiefe = 0.72, energie = 0.86, humor = 0.82, praesenz = 0.80, ruhe = 0.50),
    )

    val highPrecisionMatches: List<HighPrecisionMatch> = listOf(
        HighPrecisionMatch(
            id = "top-group-atelier", kind = MeetingKind.GROUP, area = "Sternschanze",
            freqCode = "FM 97.4 · CH-A", precisionLabel = "97% Resonanz",
            title = "Atelier & Filterkaffee",
            description = "Eine kleine analoge Runde für Skizzenbücher, Vinyl-Atmosphäre und Ideen, die entspannt im Gespräch entstehen.",
            tags = listOf(MatchTag("Coffee", FlatStampKind.CAFE), MatchTag("Talks", FlatStampKind.TALKS), MatchTag("Design", FlatStampKind.DESIGN)),
            memberIds = listOf("maya", "julia", "jordan"), linkedEventId = "ev-8",
        ),
        HighPrecisionMatch(
            id = "top-person-maya", kind = MeetingKind.PERSON, area = "Hamburg-Mitte",
            freqCode = "FM 98.2 · CH-B", precisionLabel = "98% Resonanz",
            title = "Maya Chen",
            description = "Eure Wellen schwingen außergewöhnlich nah bei ruhigen Café-Gesprächen, Illustration und Stadtteilkultur.",
            tags = listOf(MatchTag("Coffee", FlatStampKind.CAFE), MatchTag("Talks", FlatStampKind.TALKS), MatchTag("Design", FlatStampKind.DESIGN)),
            memberIds = listOf("maya"), linkedEventId = "ev-2",
        ),
    )

    val kiezMedals: List<KiezMedal> = listOf(
        KiezMedal("medal-neustadt", "Café Neustadt", "Gold", 5, 5, "Offener Anker · Filterkaffee aufs Haus"),
        KiezMedal("medal-koppel", "Café Koppel", "Silber", 2, 3, "Noch 1 verifizierter Nachklang bis Gold"),
        KiezMedal("medal-schanze", "Sternschanze Kiez", "Bronze", 1, 3, "Priorität beim Donnerstags Kiez-Puls"),
    )
}
