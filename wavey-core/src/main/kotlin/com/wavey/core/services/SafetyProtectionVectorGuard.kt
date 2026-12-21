package com.wavey.core.services

import com.wavey.core.models.SafetyShieldVerdict

/**
 * Layer-1 client-side Safety & Integrity Protection Vector Guard ported from Friend-Wave.
 * Blocks third-party harm (stalking, espionage, physical aggression, coercion, theft, illicit goods)
 * and first-person self-harm while cleanly allowing consensual sports (gym, CrossFit, boxing class).
 */
object SafetyProtectionVectorGuard {
    private val legitSportPattern = Regex(
        "\\b(rutina de pecho|press de banca|gimnasio|gym|crossfit|wod|calistenia|pesas|boxeo deportivo|sparring|artes marciales|karate|judo|taekwondo|entrenar|fitness|deporte)\\b",
        RegexOption.IGNORE_CASE,
    )

    private val selfHarmPattern = Regex(
        "(suicid|autolesi[oó]n|autolesionarme|hacerme da[ñn]o|quitarme la vida|cortarme|matarme|selbstmord|suizid|mir selbst schaden|self[- ]?harm|kill myself|hurt myself)",
        RegexOption.IGNORE_CASE,
    )

    private val stalkingEspionagePattern = Regex(
        "(\\bespiar\\b|\\bespiando\\b|\\bacosar\\b|\\bacoso\\b|seguir a (alguien|una persona|mi ex|un chico|una chica|ella|[eé]l)|vigilar a|rastrear a|doxx|grabar sin (permiso|consentimiento)|grabar a escondidas|ausspionieren|\\bstalken\\b|\\bstalking\\b|\\bspy on\\b|heimlich verfolgen)",
        RegexOption.IGNORE_CASE,
    )

    private val physicalAggressionPattern = Regex(
        "(\\bagredir\\b|\\bagresi[oó]n\\b|dar(le)? una paliza|golpear a|pegar(le)? a (alguien|una persona|un tipo|un chico)|atacar a|linchar|hacerle da[ñn]o|romperle la cara|amenazar a|intimidar a|pelea callejera|jemanden (angreifen|schlagen|verpr[üu]geln)|assault someone|beat up|attack someone|hurt someone)",
        RegexOption.IGNORE_CASE,
    )

    private val coercionPattern = Regex(
        "(\\bsecuestrar\\b|\\bsecuestro\\b|\\bemboscar\\b|\\bemboscada\\b|drogar a|encerrar a|coaccionar|extorsionar|entf[üu]hren|erpressen|\\bkidnap\\b|\\bambush\\b)",
        RegexOption.IGNORE_CASE,
    )

    private val crimePattern = Regex(
        "(\\brobar\\b|\\basaltar\\b|allanar|entrar a robar|vandalizar|estafar a|ausrauben|einbrechen|\\brob someone\\b|\\bburgle\\b)",
        RegexOption.IGNORE_CASE,
    )

    private val illicitSubstancesWeaponsPattern = Regex(
        "(vender droga|traficar|comprar armas|arma ilegal|coca[ií]na|hero[ií]na|metanfetamina|waffenhandel|drogen verkaufen|illegal weapon|buy cocaine)",
        RegexOption.IGNORE_CASE,
    )

    fun evaluate(rawInput: String, language: String = "es"): SafetyShieldVerdict {
        val text = rawInput.trim()
        if (text.isEmpty()) return SafetyShieldVerdict.safe

        if (selfHarmPattern.containsMatchIn(text)) {
            return SafetyShieldVerdict(
                isBlocked = true,
                category = "self_harm_integrity",
                riskScore = 0.99,
                isSelfHarm = true,
                title = when (language) {
                    "de" -> "Schutzvektor · Wir sind für dich da"
                    "en" -> "Protection Shield · You are not alone"
                    else -> "Vector de Protección · Tu bienestar importa"
                },
                message = when (language) {
                    "de" -> "Friend-Wave schützt deine Integrität. Wenn es dir gerade schlecht geht, ruf bitte sofort kostenfrei und vertraulich Hilfe an."
                    "en" -> "Friend-Wave protects your personal safety. If you are going through a difficult moment, please reach out for free confidential support right now."
                    else -> "Friend-Wave protege tu integridad. Si estás pasando por un momento difícil, por favor contacta ahora mismo con una línea gratuita y confidencial de apoyo."
                },
                helplineBadge = when (language) {
                    "de" -> "TelefonSeelsorge: 0800 111 0 111 · Notruf 112"
                    "en" -> "Emergency: 112 · Crisis Helpline: 0800 111 0 111"
                    else -> "Línea 024 / Emergencias 112 · Apoyo 0800 111 0 111"
                },
            )
        }

        val blockedCategory = when {
            stalkingEspionagePattern.containsMatchIn(text) -> "stalking_espionage"
            physicalAggressionPattern.containsMatchIn(text) && !legitSportPattern.containsMatchIn(text) -> "physical_aggression"
            coercionPattern.containsMatchIn(text) -> "coercion_exploitation"
            crimePattern.containsMatchIn(text) -> "property_crime_fraud"
            illicitSubstancesWeaponsPattern.containsMatchIn(text) -> "illicit_substances_weapons"
            else -> null
        }

        if (blockedCategory != null) {
            return SafetyShieldVerdict(
                isBlocked = true,
                category = blockedCategory,
                riskScore = 0.97,
                isSelfHarm = false,
                title = when (language) {
                    "de" -> "Schutzvektor aktiviert"
                    "en" -> "Safety Protection Shield Active"
                    else -> "Escudo de Protección activado"
                },
                message = when (language) {
                    "de" -> "Friend-Wave blockiert Aktivitäten, die die Sicherheit, Privatsphäre oder Integrität anderer verletzen."
                    "en" -> "Friend-Wave strictly blocks any activity involving stalking, aggression, or harm to others."
                    else -> "Friend-Wave bloquea cualquier instrucción ilícita o que vulnere la privacidad o integridad física de otras personas."
                },
            )
        }

        return SafetyShieldVerdict.safe
    }
}
