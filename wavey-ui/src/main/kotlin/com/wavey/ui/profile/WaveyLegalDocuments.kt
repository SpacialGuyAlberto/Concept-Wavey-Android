package com.wavey.ui.profile

enum class WaveyLegalDocumentKind(val title: String, val subtitle: String) {
    IMPRESSUM(
        title = "Impressum",
        subtitle = "Angaben gemäß § 5 DDG & § 18 Abs. 2 MStV",
    ),
    PRIVACY_DSGVO(
        title = "Datenschutzerklärung (DSGVO)",
        subtitle = "Informationen gemäß Art. 13 & 14 DSGVO · Stand Dez. 2026",
    ),
}

data class LegalDocumentSection(
    val heading: String,
    val body: String,
)

object WaveyLegalDocuments {
    fun sectionsFor(kind: WaveyLegalDocumentKind): List<LegalDocumentSection> = when (kind) {
        WaveyLegalDocumentKind.IMPRESSUM -> impressumSections
        WaveyLegalDocumentKind.PRIVACY_DSGVO -> privacySections
    }

    private val impressumSections = listOf(
        LegalDocumentSection(
            heading = "Anbieter & Verantwortlicher",
            body = "Wavey – Soziale Begegnungsplattform (Concept-Wavey)\nMetropolregion Nürnberg · Erlangen · Fürth\nDeutschland\n\nKontakt: support@wavey-app.de",
        ),
        LegalDocumentSection(
            heading = "Verantwortlich für den Inhalt (§ 18 Abs. 2 MStV)",
            body = "Wavey Produkt- & Entwicklungsteam, Metropolregion Nürnberg–Erlangen–Fürth. Anfragen zu Inhalten, Datenschutz oder Meldungen werden über support@wavey-app.de bearbeitet.",
        ),
        LegalDocumentSection(
            heading = "Altersbeschränkung & Nutzungshinweis",
            body = "Die Nutzung von Wavey ist ausschließlich volljährigen Personen ab 18 Jahren gestattet. Wavey vermittelt echte, respektvolle Freizeit- und Gemeinschaftstreffen an öffentlichen Orten.",
        ),
        LegalDocumentSection(
            heading = "Streitbeilegung",
            body = "Wir sind weder verpflichtet noch bereit, an einem Streitbeilegungsverfahren vor einer Verbraucherschlichtungsstelle teilzunehmen.",
        ),
    )

    private val privacySections = listOf(
        LegalDocumentSection(
            heading = "1. Verantwortlicher & Grundsatz (Privacy-First)",
            body = "Verantwortlich im Sinne der DSGVO ist das Wavey-Team (support@wavey-app.de). Wavey verfolgt ein DSGVO-First-Prinzip: keine personalisierte Werbeverfolgung, kein Verkauf von Standortdaten und kein Datenaustausch mit Werbenetzwerken.",
        ),
        LegalDocumentSection(
            heading = "2. Verarbeitete Daten & Rechtsgrundlagen",
            body = "• Kontodaten (E-Mail-Adresse, verschlüsseltes Passwort, Altersbestätigung 18+): Vertragserfüllung gemäß Art. 6 Abs. 1 lit. b DSGVO.\n• Öffentliches Profil & Profilbild (Name, Alter, Kurzprofil, Bio, Profilfoto in Supabase Storage): Vertragserfüllung bzw. Einwilligung (Art. 6 Abs. 1 lit. a & b DSGVO).\n• Ungefähre Kiez-/Standortdaten für Karten- und Routenfunktionen: nur nach ausdrücklicher Geräte-Freigabe (Art. 6 Abs. 1 lit. a DSGVO).\n• Optionale Sprachfunktionen: Spracherkennung erfolgt bevorzugt direkt auf dem Gerät (On-Device). Temporäre Sprachausgaben werden nach der Wiedergabe sofort gelöscht (Zero-Retention).",
        ),
        LegalDocumentSection(
            heading = "3. Hosting & Auftragsverarbeitung (Supabase)",
            body = "Authentifizierung, Datenbank und Dateispeicher (Bucket „avatars“) werden über Supabase bereitgestellt. Der Zugriff auf eigene Profildaten und Bilder ist durch Row Level Security (RLS) strikt auf dein authentifiziertes Konto beschränkt.",
        ),
        LegalDocumentSection(
            heading = "4. Speicherdauer & sofortige Kontolöschung (Art. 17 DSGVO)",
            body = "Deine Daten werden gespeichert, solange dein Konto aktiv ist. Du kannst dein Konto jederzeit direkt in der App unter Profil → Einstellungen → „Konto endgültig löschen“ vollständig entfernen. Dabei werden Authentifizierungskonto, Profildaten, hochgeladene Profilbilder sowie von dir erstellte Einträge dauerhaft gelöscht.",
        ),
        LegalDocumentSection(
            heading = "5. Deine Rechte & Aufsichtsbehörde",
            body = "Du hast das Recht auf Auskunft (Art. 15), Berichtigung (Art. 16), Löschung (Art. 17), Einschränkung (Art. 18), Datenübertragbarkeit (Art. 20) und Widerruf erteilter Einwilligungen (Art. 7 Abs. 3 DSGVO).\n\nZuständige Datenschutzaufsichtsbehörde in Bayern: Bayerisches Landesamt für Datenschutzaufsicht (BayLDA), Promenade 18, 91522 Ansbach.",
        ),
    )
}
