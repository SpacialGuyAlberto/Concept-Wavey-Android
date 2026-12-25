package com.wavey.core.shared

import kotlinx.serialization.Serializable

@Serializable
enum class AnalogEmojiID(
    val id: String,
    val label: String,
    val shortLabel: String,
    val circleHex: String,
    val dailyMoodLabel: String,
) {
    KLAR(
        id = "klar",
        label = "Gute Welle",
        shortLabel = "Klar",
        circleHex = "#3B73B5",
        dailyMoodLabel = "Ruhiger Kaffee & offene Gespräche",
    ),
    APPLAUS(
        id = "applaus",
        label = "Starker Plan",
        shortLabel = "Applaus",
        circleHex = "#5B8E4E",
        dailyMoodLabel = "Offen für einen gemeinsamen Plan im Kiez",
    ),
    FUERSORGE(
        id = "fuersorge",
        label = "Offene Wärme",
        shortLabel = "Wärme",
        circleHex = "#9588A5",
        dailyMoodLabel = "Herzliche Runde & entspanntes Zuhören",
    ),
    RESONANZ(
        id = "resonanz",
        label = "Tiefe Resonanz",
        shortLabel = "Herz",
        circleHex = "#B3644B",
        dailyMoodLabel = "Tiefe Gespräche ohne Eile",
    ),
    IMPULS(
        id = "impuls",
        label = "Guter Impuls",
        shortLabel = "Impuls",
        circleHex = "#C99853",
        dailyMoodLabel = "Kreativer Austausch & frische Ideen",
    ),
    FREUDE(
        id = "freude",
        label = "Feiner Humor",
        shortLabel = "Freude",
        circleHex = "#3E92A3",
        dailyMoodLabel = "Leichter Feierabend & feiner Humor",
    ),
}

@Serializable
enum class FlatStampKind(val rawValue: String) {
    CAFE("cafe"),
    BAR("bar"),
    RESTAURANT("restaurant"),
    BOWLING("bowling"),
    HIKING("hiking"),
    OUTDOORS("outdoors"),
    TISCH("tisch"),
    MUSIC("music"),
    BUSINESS("business"),
    READING("reading"),
    GAMING("gaming"),
    SOCCER("soccer"),
    KARAOKE("karaoke"),
    PHOTOGRAPHY("photography"),
    DESIGN("design"),
    TALKS("talks"),
    WINE("wine"),
    BOARDGAMES("boardgames"),
    RUNNING("running"),
    SPONTAN("spontan"),
    LOCKRUF("lockruf"),
    KASSENBON("kassenbon"),
    KAPSEL("kapsel"),
    STAMMGAST("stammgast"),
    ANKER("anker"),
    VERIFIED_SHIELD("verifiedShield"),
    VIDEO_CHECK("videoCheck");

    val diskHex: String
        get() = when (this) {
            CAFE, RESTAURANT, WINE, SPONTAN -> "#B3644B"
            BAR, READING, DESIGN, LOCKRUF -> "#C99853"
            BOWLING, GAMING, PHOTOGRAPHY, ANKER -> "#3B73B5"
            HIKING, OUTDOORS, SOCCER, RUNNING, KAPSEL, VERIFIED_SHIELD -> "#5B8E4E"
            TISCH, BUSINESS, TALKS, KASSENBON, VIDEO_CHECK -> "#3E92A3"
            MUSIC, KARAOKE, BOARDGAMES, STAMMGAST -> "#9588A5"
        }

    companion object {
        fun fromRaw(raw: String): FlatStampKind =
            entries.firstOrNull { it.rawValue.equals(raw, ignoreCase = true) } ?: CAFE

        fun forWaveTag(tag: String): FlatStampKind = when (tag) {
            "Coffee" -> CAFE
            "Talks" -> TALKS
            "Design" -> DESIGN
            "Live music" -> MUSIC
            "Outdoors" -> HIKING
            "Photography" -> PHOTOGRAPHY
            else -> CAFE
        }
    }
}
