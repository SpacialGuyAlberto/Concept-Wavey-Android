package com.wavey.core.data

import com.wavey.core.map.CalendarEvent
import com.wavey.core.map.CuratedPhotoItem
import com.wavey.core.map.GeoCoordinate
import com.wavey.core.map.KiezNeighborhood
import com.wavey.core.map.MapLayerFilter
import com.wavey.core.map.MapPlace
import com.wavey.core.map.PredeterminedTheme
import com.wavey.core.map.RouteWaypoint
import com.wavey.core.meetings.AcceptedMeeting
import com.wavey.core.meetings.MeetingKind
import com.wavey.core.shared.FlatStampKind

object SeedEventsData {
    val neighborhoods: List<KiezNeighborhood> = listOf(
        KiezNeighborhood(
            id = "all-kiez",
            name = "Ganz Hamburg",
            geo = GeoCoordinate(53.5562, 9.9855),
            cameraDistance = 4200.0,
        ),
        KiezNeighborhood(
            id = "Sternschanze",
            name = "Sternschanze",
            geo = GeoCoordinate(53.5624, 9.9632),
            cameraDistance = 1850.0,
        ),
        KiezNeighborhood(
            id = "Hamburg-Mitte",
            name = "Hamburg-Mitte",
            geo = GeoCoordinate(53.5518, 9.9885),
            cameraDistance = 2100.0,
        ),
        KiezNeighborhood(
            id = "St. Georg",
            name = "St. Georg",
            geo = GeoCoordinate(53.5572, 10.0098),
            cameraDistance = 1850.0,
        ),
    )

    val places: List<MapPlace> = listOf(
        MapPlace("cafe-neustadt", "Café Neustadt", "Hamburg-Mitte", "Filterkaffee & Offene Tische", "280 m", GeoCoordinate(53.5512, 9.9834), FlatStampKind.CAFE),
        MapPlace("fleet-club", "Fleet Club", "Hamburg-Mitte", "Vinyl & Akustik am Wasser", "590 m", GeoCoordinate(53.5469, 9.9876), FlatStampKind.MUSIC),
        MapPlace("atelier-schanze", "Atelier Schanze", "Sternschanze", "Print, Skizzen & Espresso", "420 m", GeoCoordinate(53.5621, 9.9658), FlatStampKind.DESIGN),
        MapPlace("roesterei-schanze", "Rösterei Sternschanze", "Sternschanze", "Kaffeerösterei & Terrasse", "480 m", GeoCoordinate(53.5642, 9.9614), FlatStampKind.CAFE),
        MapPlace("bar-rossi", "Bar Rossi", "Sternschanze", "2-für-1 Aperitivo & Bar", "640 m", GeoCoordinate(53.5608, 9.9598), FlatStampKind.LOCKRUF),
        MapPlace("schanzenbraeu", "Schanzenbräu Stube", "Sternschanze", "Kneipe & Brettspiele", "710 m", GeoCoordinate(53.5588, 9.9669), FlatStampKind.BAR),
        MapPlace("cafe-koppel", "Café Koppel", "St. Georg", "Hofcafé & Kultur", "540 m", GeoCoordinate(53.5592, 10.0118), FlatStampKind.SPONTAN),
        MapPlace("kiez-bowling", "Kiez Bowling St. Georg", "St. Georg", "Retro Holzbahnen", "800 m", GeoCoordinate(53.5546, 10.0085), FlatStampKind.BOWLING),
        MapPlace("buchhandlung-lange-reihe", "Buchhandlung Lange Reihe", "St. Georg", "Lesekreis & Literatur", "690 m", GeoCoordinate(53.5576, 10.0092), FlatStampKind.READING),
        MapPlace("binnenalster-ufer", "Binnenalster Ufer", "Hamburg-Mitte", "Uferweg & 35mm Walk", "500 m", GeoCoordinate(53.5554, 9.9942), FlatStampKind.PHOTOGRAPHY),
    )

    val themes: List<PredeterminedTheme> = listOf(
        PredeterminedTheme("kaffee-talk", "Filterkaffee & Gespräche", "Kaffee & Talk", "Coffee", FlatStampKind.CAFE, "#B3644B", MapLayerFilter.TISCHE, listOf("https://images.unsplash.com/photo-1501339847302-ac426a4a7cbb?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?auto=format&fit=crop&w=900&q=80")),
        PredeterminedTheme("offener-tisch", "Offener 4er-Tisch", "4er-Tisch", "Coffee", FlatStampKind.TISCH, "#5B8E4E", MapLayerFilter.TISCHE, listOf("https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1554118811-1e0d58224f24?auto=format&fit=crop&w=900&q=80")),
        PredeterminedTheme("drinks-aperitivo", "Feierabend Drinks & Bar", "Drinks & Bar", "Coffee", FlatStampKind.BAR, "#C99853", MapLayerFilter.EVENTS, listOf("https://images.unsplash.com/photo-1514933651103-005eec06c04b?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1470337458703-46ad1756a187?auto=format&fit=crop&w=900&q=80")),
        PredeterminedTheme("vinyl-musik", "Live-Musik & Vinyl", "Musik & Vinyl", "Music", FlatStampKind.MUSIC, "#9588A5", MapLayerFilter.EVENTS, listOf("https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1461784121038-f088ca1e7714?auto=format&fit=crop&w=900&q=80")),
        PredeterminedTheme("sketch-design", "Skizzenbuch & Design", "Design & Print", "Creative", FlatStampKind.DESIGN, "#C99853", MapLayerFilter.EVENTS, listOf("https://images.unsplash.com/photo-1513364776144-60967b0f800f?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1452860606245-08befc0ff44b?auto=format&fit=crop&w=900&q=80")),
        PredeterminedTheme("foto-walk", "35mm Foto-Spaziergang", "35mm Foto", "Outdoors", FlatStampKind.PHOTOGRAPHY, "#3B73B5", MapLayerFilter.EVENTS, listOf("https://images.unsplash.com/photo-1516035069371-29a1b244cc32?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?auto=format&fit=crop&w=900&q=80")),
        PredeterminedTheme("bowling-spiele", "Retro Bowling & Spiele", "Bowling & Spiele", "Outdoors", FlatStampKind.BOWLING, "#3B73B5", MapLayerFilter.EVENTS, listOf("https://images.unsplash.com/photo-1545056453-f0359c3df6db?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1610890716171-6b1bb98ffd09?auto=format&fit=crop&w=900&q=80")),
        PredeterminedTheme("lesekreis", "Lesekreis & Buchtausch", "Lesekreis", "Creative", FlatStampKind.READING, "#C99853", MapLayerFilter.EVENTS, listOf("https://images.unsplash.com/photo-1481627834876-b7833e8f5570?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?auto=format&fit=crop&w=900&q=80")),
        PredeterminedTheme("ufer-outdoors", "Ufer-Spaziergang & Draußen", "Draußen", "Outdoors", FlatStampKind.OUTDOORS, "#5B8E4E", MapLayerFilter.EVENTS, listOf("https://images.unsplash.com/photo-1473448912268-2022ce9509d8?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=900&q=80")),
        PredeterminedTheme("wandern-trail", "Wandern & Natur-Route", "Wandern", "Outdoors", FlatStampKind.HIKING, "#5B8E4E", MapLayerFilter.EVENTS, listOf("https://images.unsplash.com/photo-1551632811-561732d1e306?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1473448912268-2022ce9509d8?auto=format&fit=crop&w=900&q=80")),
        PredeterminedTheme("sprachcafe", "Sprachcafé & Austausch", "Sprachcafé", "Coffee", FlatStampKind.TALKS, "#3E92A3", MapLayerFilter.TISCHE, listOf("https://images.unsplash.com/photo-1521017432531-fbd92d768814?auto=format&fit=crop&w=900&q=80", "https://images.unsplash.com/photo-1517457373958-b7bdd4587205?auto=format&fit=crop&w=900&q=80")),
    )

    val curatedPhotoLibrary: List<CuratedPhotoItem> = listOf(
        CuratedPhotoItem("ph-cafe", "Eckcafé", "https://images.unsplash.com/photo-1501339847302-ac426a4a7cbb?auto=format&fit=crop&w=900&q=80"),
        CuratedPhotoItem("ph-table", "4er-Tisch", "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?auto=format&fit=crop&w=900&q=80"),
        CuratedPhotoItem("ph-bar", "Aperitivo Bar", "https://images.unsplash.com/photo-1514933651103-005eec06c04b?auto=format&fit=crop&w=900&q=80"),
        CuratedPhotoItem("ph-vinyl", "Vinyl & Jazz", "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?auto=format&fit=crop&w=900&q=80"),
        CuratedPhotoItem("ph-atelier", "Skizzen & Print", "https://images.unsplash.com/photo-1513364776144-60967b0f800f?auto=format&fit=crop&w=900&q=80"),
        CuratedPhotoItem("ph-35mm", "35mm Walk", "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?auto=format&fit=crop&w=900&q=80"),
        CuratedPhotoItem("ph-books", "Lesekreis", "https://images.unsplash.com/photo-1481627834876-b7833e8f5570?auto=format&fit=crop&w=900&q=80"),
        CuratedPhotoItem("ph-alster", "Alster Ufer", "https://images.unsplash.com/photo-1473448912268-2022ce9509d8?auto=format&fit=crop&w=900&q=80"),
    )

    val events: List<CalendarEvent> = listOf(
        CalendarEvent("ev-1", 0, "16:30", "60 Min. Skizzenbuch & Espresso", "roesterei-schanze", "Coffee", MapLayerFilter.SPONTAN, FlatStampKind.SPONTAN, "#B3644B", "Spontan · 2/3 Plätze", listOf("jordan", "sofia"), description = "Kurze spontane Kaffeepause mit Skizzenbuch auf der Terrasse in der Sternschanze."),
        CalendarEvent("ev-2", 0, "18:30", "Language Café & Filterkaffee", "cafe-neustadt", "Coffee", MapLayerFilter.TISCHE, FlatStampKind.TALKS, "#5B8E4E", "4er-Tisch · 3/4 dabei", listOf("maya", "jordan", "lukas"), description = "Offener 4er-Tisch für entspannte Alltagsgespräche bei frischem Filterkaffee."),
        CalendarEvent("ev-3", 0, "19:30", "2-für-1 Aperitivo am offenen Tisch", "bar-rossi", "Coffee", MapLayerFilter.PERKS, FlatStampKind.LOCKRUF, "#C99853", "Kiez-Vorteil · Noch 54 Min.", listOf("julia", "sofia"), description = "Vor-Ort-Special beim Check-in am gemeinsamen Nachbarschaftstisch."),
        CalendarEvent("ev-4", 0, "20:30", "Live Jazz & Vinyl am Fleet", "fleet-club", "Music", MapLayerFilter.EVENTS, FlatStampKind.MUSIC, "#9588A5", "Kleine Runde · 4/6 dabei", listOf("maya", "leila", "julia"), description = "Intimes Analog-Vinyl-Set direkt am Wasser ohne laute Club-Atmosphäre."),
        CalendarEvent(
            id = "ev-5", dayOffset = 1, time = "15:00", title = "35mm Golden Hour Walk", placeId = "binnenalster-ufer",
            category = "Outdoors", layer = MapLayerFilter.EVENTS, stampKind = FlatStampKind.PHOTOGRAPHY, colorHex = "#3B73B5",
            seatsLabel = "Spaziergang · 3/5 dabei", attendees = listOf("jordan", "leila"),
            description = "Analoger Fotospaziergang rund um die Binnenalster mit Kaffee im Anschluss.",
            routeWaypoints = listOf(
                RouteWaypoint("wp-ev5-1", "Start · Binnenalster", "15:00", GeoCoordinate(53.5554, 9.9942), "Treffpunkt & Film laden"),
                RouteWaypoint("wp-ev5-2", "Lombardsbrücke", "15:15", GeoCoordinate(53.5586, 9.9964), "Golden-Hour Brückenblick", isSpecialSubEvent = true),
                RouteWaypoint("wp-ev5-3", "Alsterpark Steg", "15:35", GeoCoordinate(53.5642, 9.9998), "Kurze Pause am Wasser"),
                RouteWaypoint("wp-ev5-4", "Ziel · Café Koppel", "15:55", GeoCoordinate(53.5592, 10.0118), "Filterkaffee & Austausch", isSpecialSubEvent = true),
            ),
        ),
        CalendarEvent("ev-6", 1, "20:00", "Sonntag Retro Kiez Bowling", "kiez-bowling", "Outdoors", MapLayerFilter.EVENTS, FlatStampKind.BOWLING, "#3B73B5", "2 Bahnen · 4/6 dabei", listOf("lukas", "julia", "jordan"), description = "Entspannter 80s-Bowling-Abend in kleiner Runde in St. Georg."),
        CalendarEvent("ev-7", 2, "18:30", "Stiller Lesekreis & Buchtausch", "buchhandlung-lange-reihe", "Creative", MapLayerFilter.EVENTS, FlatStampKind.READING, "#C99853", "Leserunde · 3/5 dabei", listOf("lukas", "maya"), description = "40 Minuten gemeinsam in Ruhe lesen und danach bei Tee ins Gespräch kommen."),
        CalendarEvent("ev-8", 3, "18:30", "Sketchbook & Print Social", "atelier-schanze", "Creative", MapLayerFilter.EVENTS, FlatStampKind.DESIGN, "#C99853", "Atelier-Tisch · 3/4 dabei", listOf("maya", "sofia", "julia"), description = "Ruhige Abendrunde für Illustration, Editorial-Design und Espresso."),
        CalendarEvent("ev-9", 4, "19:30", "Feierabend Pils & Brettspiele", "schanzenbraeu", "Coffee", MapLayerFilter.TISCHE, FlatStampKind.BAR, "#5B8E4E", "4er-Tisch · 2/4 dabei", listOf("jordan", "lukas"), description = "Analoger Spieleabend ohne Handy auf dem Tisch in der Schanze."),
        CalendarEvent("ev-10", 5, "17:30", "Hofcafé Filterkaffee-Runde", "cafe-koppel", "Coffee", MapLayerFilter.TISCHE, FlatStampKind.CAFE, "#5B8E4E", "4er-Tisch · 3/4 dabei", listOf("julia", "leila"), description = "Kleiner offener Tisch im grünen Innenhof der Koppel 66."),
        CalendarEvent("ev-11", 7, "11:30", "Samstags-Rösterei Tasting", "roesterei-schanze", "Coffee", MapLayerFilter.PERKS, FlatStampKind.LOCKRUF, "#C99853", "2-für-1 Espressobohnen", listOf("maya", "sofia"), description = "Gemeinsames Probieren neuer Röstungen zum Wochenendstart."),
        CalendarEvent(
            id = "ev-12", dayOffset = 9, time = "18:00", title = "Alster Ufer Wandern & Runde", placeId = "binnenalster-ufer",
            category = "Outdoors", layer = MapLayerFilter.EVENTS, stampKind = FlatStampKind.HIKING, colorHex = "#5B8E4E",
            seatsLabel = "Wandern · 4/6 dabei", attendees = listOf("leila", "lukas"),
            description = "Entspannte Feierabend-Wanderrunde am Wasser entlang mit festem Zeitplan.",
            routeWaypoints = listOf(
                RouteWaypoint("wp-ev12-1", "Start · Jungfernstieg", "18:00", GeoCoordinate(53.5535, 9.9936)),
                RouteWaypoint("wp-ev12-2", "Kennedybrücke", "18:20", GeoCoordinate(53.5597, 9.9972)),
                RouteWaypoint("wp-ev12-3", "Schwanenwik", "18:45", GeoCoordinate(53.5656, 10.0135)),
                RouteWaypoint("wp-ev12-4", "Ziel · St. Georg", "19:10", GeoCoordinate(53.5588, 10.0108)),
            ),
        ),
        CalendarEvent("ev-13", 12, "19:00", "Offener Nachbarschafts-Tisch", "cafe-neustadt", "Coffee", MapLayerFilter.TISCHE, FlatStampKind.TISCH, "#5B8E4E", "4er-Tisch · 2/4 dabei", listOf("maya", "lukas"), description = "Neue Gesichter aus Hamburg-Mitte entspannt kennenlernen."),
        CalendarEvent("ev-14", 15, "20:00", "Neujahrs-Vinyl Listening Session", "fleet-club", "Music", MapLayerFilter.EVENTS, FlatStampKind.MUSIC, "#9588A5", "Listening · 5/6 dabei", listOf("julia", "jordan", "maya"), description = "Bring deine Lieblingsplatte mit oder hör einfach entspannt zu."),
        CalendarEvent("ev-15", 19, "18:30", "Zine & Risographie Werkstatt", "atelier-schanze", "Creative", MapLayerFilter.EVENTS, FlatStampKind.DESIGN, "#C99853", "Workshop · 3/5 dabei", listOf("sofia", "maya"), description = "Gemeinsam kleine Zines gestalten und drucken in der Sternschanze."),
        CalendarEvent("ev-16", 24, "19:30", "Winter Aperitivo & Gespräche", "bar-rossi", "Coffee", MapLayerFilter.PERKS, FlatStampKind.LOCKRUF, "#C99853", "2-für-1 Special", listOf("julia", "lukas"), description = "Gemütlicher Donnerstagabend am reservierten Nachbarschaftstisch."),
    )

    val acceptedMeetings: List<AcceptedMeeting> = listOf(
        AcceptedMeeting(
            id = "zusage-maya-1on1", kind = MeetingKind.PERSON, groupTitle = null, memberIds = listOf("maya"),
            title = "Filterkaffee & Print-Gespräch", placeId = "cafe-neustadt", placeName = "Café Neustadt",
            area = "Hamburg-Mitte", distanceLabel = "280 m", whenLabel = "Heute · 18:30 Uhr",
            acceptedNote = "Maya hat deine Treff-Anfrage vor 12 Min. angenommen",
            recognitionSign = "Holztisch am Fenster · Gelbes Skizzenbuch",
            stampKind = FlatStampKind.CAFE, videoVerified = false, agreedCode = "ZUSAGE #204",
        ),
        AcceptedMeeting(
            id = "zusage-atelier-group", kind = MeetingKind.GROUP, groupTitle = "Atelier-Runde Schanze",
            memberIds = listOf("julia", "jordan", "sofia"),
            title = "Skizzenbuch & Espresso zu viert", placeId = "atelier-schanze", placeName = "Atelier Schanze",
            area = "Sternschanze", distanceLabel = "420 m", whenLabel = "Heute · 19:30 Uhr",
            acceptedNote = "Julia, Jordan & Sofia haben deine Gruppen-Anfrage angenommen",
            recognitionSign = "Großer Werkbank-Tisch hinten links",
            stampKind = FlatStampKind.TISCH, videoVerified = false, agreedCode = "GRUPPE #209",
        ),
        AcceptedMeeting(
            id = "zusage-alster-duo", kind = MeetingKind.GROUP, groupTitle = "Alster Ufer-Runde",
            memberIds = listOf("lukas", "leila"),
            title = "Abendspaziergang & Filterkaffee", placeId = "binnenalster-ufer", placeName = "Binnenalster Ufer",
            area = "Hamburg-Mitte", distanceLabel = "500 m", whenLabel = "Morgen · 16:30 Uhr",
            acceptedNote = "Lukas & Leila haben deinem Treffpunkt zugestimmt",
            recognitionSign = "Holzsteg neben dem Kaffeewagen",
            stampKind = FlatStampKind.OUTDOORS, videoVerified = true, agreedCode = "GRUPPE #212",
        ),
    )

    fun galleryImages(event: CalendarEvent): List<String> {
        if (event.images.isNotEmpty()) return event.images
        return themes.firstOrNull { it.stampKind == event.stampKind }?.defaultImages
            ?: themes[0].defaultImages
    }
}
