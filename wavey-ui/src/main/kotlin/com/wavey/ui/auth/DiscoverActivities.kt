package com.wavey.ui.auth

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.ui.graphics.vector.ImageVector

/** A suggestion for a real-life meetup shown on the Discover stage. */
internal data class ActivityIdea(
    val id: String,
    val icon: ImageVector,
    val category: String,
    val title: String,
    val detail: String,
    val search: String,
    val link: String,
)

internal val discoverActivities = listOf(
    ActivityIdea(
        id = "coffee",
        icon = Icons.Outlined.LocalCafe,
        category = "Kaffee",
        title = "Kaffee & Gespräch",
        detail = "Verabrede dich auf einen Kaffee und nehmt euch Zeit zum Kennenlernen.",
        search = "Cafés in meiner Nähe",
        link = "Cafés suchen",
    ),
    ActivityIdea(
        id = "walk",
        icon = Icons.Outlined.Eco,
        category = "Draußen",
        title = "Eine Runde im Grünen",
        detail = "Such einen öffentlichen Park aus und lade jemanden zu einem Spaziergang ein.",
        search = "Parks in meiner Nähe",
        link = "Parks suchen",
    ),
    ActivityIdea(
        id = "culture",
        icon = Icons.Outlined.AutoAwesome,
        category = "Kultur",
        title = "Zusammen was entdecken",
        detail = "Entdecke mit anderen eine Ausstellung oder einen Workshop vor Ort.",
        search = "Kulturzentren in meiner Nähe",
        link = "Kulturorte suchen",
    ),
)

/** Opens Google Maps (app or web) with a search for [query]. */
internal fun Context.openMapsSearch(query: String) {
    val uri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(query)}")
    safeStart(Intent(Intent.ACTION_VIEW, uri))
}

/** Opens the mail app with a pre-filled invitation draft. Wavey never sends anything itself. */
internal fun Context.openInvitationDraft(activity: ActivityIdea) {
    val body = "Hey! Hast du Lust auf „${activity.title}“?\n\n" +
        "Treffpunkt: \nTag und Uhrzeit: \n\nSag mir Bescheid, ob du Zeit hast!"
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
        putExtra(Intent.EXTRA_SUBJECT, activity.title)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    safeStart(intent)
}

private fun Context.safeStart(intent: Intent) {
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // No compatible app installed (e.g. emulator without mail client) — ignore gracefully.
    }
}
