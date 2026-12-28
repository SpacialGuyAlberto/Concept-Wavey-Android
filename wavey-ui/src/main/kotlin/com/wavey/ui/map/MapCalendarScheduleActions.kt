package com.wavey.ui.map

import com.wavey.core.map.EventScheduleItem
import java.util.Locale

fun MapCalendarViewModel.nextSuggestedScheduleTime(): String =
    composerScheduleItems.lastOrNull()?.let { addScheduleMinutes(20, it.timeLabel) } ?: composerTime

fun MapCalendarViewModel.addComposerScheduleItem(title: String, timeLabel: String?, isSpecialSubEvent: Boolean) {
    val clean = title.trim()
    if (clean.isEmpty()) return
    val finalTime = timeLabel?.takeIf { it.isNotBlank() } ?: nextSuggestedScheduleTime()
    composerScheduleItems = (composerScheduleItems + EventScheduleItem(
        timeLabel = finalTime,
        title = clean.take(80),
        isSpecialSubEvent = isSpecialSubEvent,
    )).sortedBy { parseScheduleMinutes(it.timeLabel) }
}

fun MapCalendarViewModel.shiftComposerScheduleItemTime(id: String, deltaMinutes: Int) {
    composerScheduleItems = composerScheduleItems.map { item ->
        if (item.id == id) {
            val next = (parseScheduleMinutes(item.timeLabel) + deltaMinutes).coerceIn(0, 23 * 60 + 55)
            item.copy(timeLabel = formatScheduleMinutes(next))
        } else {
            item
        }
    }.sortedBy { parseScheduleMinutes(it.timeLabel) }
}

fun MapCalendarViewModel.toggleComposerScheduleItemSpecial(id: String) {
    composerScheduleItems = composerScheduleItems.map { item ->
        if (item.id == id) item.copy(isSpecialSubEvent = !item.isSpecialSubEvent) else item
    }
}

fun MapCalendarViewModel.removeComposerScheduleItem(id: String) {
    composerScheduleItems = composerScheduleItems.filterNot { it.id == id }
}

fun MapCalendarViewModel.shiftedTimeLabel(hhmm: String, deltaMinutes: Int): String =
    addScheduleMinutes(deltaMinutes, hhmm)

internal fun parseScheduleMinutes(hhmm: String): Int {
    val parts = hhmm.split(":").mapNotNull { it.toIntOrNull() }
    return if (parts.size == 2) parts[0] * 60 + parts[1] else 19 * 60
}

internal fun formatScheduleMinutes(total: Int): String {
    val clamped = ((total % (24 * 60)) + (24 * 60)) % (24 * 60)
    return String.format(Locale.US, "%02d:%02d", clamped / 60, clamped % 60)
}

internal fun addScheduleMinutes(delta: Int, hhmm: String): String =
    formatScheduleMinutes(parseScheduleMinutes(hhmm) + delta)
