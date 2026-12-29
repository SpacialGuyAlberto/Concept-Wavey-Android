package com.wavey.core.auth

/** Modes of the Wavey account form. */
enum class AuthMode { LOGIN, REGISTER, RESET }

/** Field-level validation errors (German copy, shown as-is in the UI). */
data class AuthValidationResult(
    val nameError: String? = null,
    val ageError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val adultConsentError: String? = null,
    val privacyConsentError: String? = null,
) {
    val isValid: Boolean
        get() = nameError == null &&
            ageError == null &&
            emailError == null &&
            passwordError == null &&
            adultConsentError == null &&
            privacyConsentError == null
}

/** Pure, platform-independent validation for the login / register / reset form. */
object AuthFormValidator {
    const val MIN_PASSWORD_LENGTH = 8
    const val MIN_AGE = 18
    const val MAX_AGE = 99

    private val emailRegex = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    fun isValidEmail(email: String): Boolean = emailRegex.matches(email.trim())

    fun parseValidAge(ageText: String): Int? =
        ageText.trim().toIntOrNull()?.takeIf { it in MIN_AGE..MAX_AGE }

    fun validate(
        mode: AuthMode,
        name: String,
        email: String,
        password: String,
        ageText: String = "18",
        isAdultConfirmed: Boolean = true,
        hasAcceptedPrivacy: Boolean = true,
    ): AuthValidationResult {
        val nameError = if (mode == AuthMode.REGISTER && name.isBlank()) {
            "Bitte gib deinen Namen ein."
        } else {
            null
        }
        val ageError = if (mode == AuthMode.REGISTER) {
            val parsed = ageText.trim().toIntOrNull()
            when {
                parsed == null -> "Bitte gib dein Alter ein (mind. 18)."
                parsed < MIN_AGE -> "Wavey ist erst ab $MIN_AGE Jahren nutzbar."
                parsed > MAX_AGE -> "Bitte gib ein gültiges Alter ($MIN_AGE–$MAX_AGE) ein."
                else -> null
            }
        } else {
            null
        }
        val emailError = if (!isValidEmail(email)) {
            "Bitte gib eine gültige E-Mail-Adresse ein."
        } else {
            null
        }
        val passwordError = when {
            mode != AuthMode.RESET && password.isEmpty() -> "Bitte gib dein Passwort ein."
            mode == AuthMode.REGISTER && password.length < MIN_PASSWORD_LENGTH ->
                "Verwende mindestens $MIN_PASSWORD_LENGTH Zeichen."
            else -> null
        }
        val adultConsentError = if (mode == AuthMode.REGISTER && !isAdultConfirmed) {
            "Bitte bestätige, dass du mindestens 18 Jahre alt bist."
        } else {
            null
        }
        val privacyConsentError = if (mode == AuthMode.REGISTER && !hasAcceptedPrivacy) {
            "Bitte akzeptiere die Datenschutzerklärung (DSGVO)."
        } else {
            null
        }
        return AuthValidationResult(
            nameError = nameError,
            ageError = ageError,
            emailError = emailError,
            passwordError = passwordError,
            adultConsentError = adultConsentError,
            privacyConsentError = privacyConsentError,
        )
    }
}
