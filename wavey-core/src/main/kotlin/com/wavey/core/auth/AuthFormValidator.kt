package com.wavey.core.auth

/** Modes of the Wavey account form. */
enum class AuthMode { LOGIN, REGISTER, RESET }

/** Field-level validation errors (German copy, shown as-is in the UI). */
data class AuthValidationResult(
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
) {
    val isValid: Boolean
        get() = nameError == null && emailError == null && passwordError == null
}

/** Pure, platform-independent validation for the login / register / reset form. */
object AuthFormValidator {
    const val MIN_PASSWORD_LENGTH = 8

    private val emailRegex = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    fun isValidEmail(email: String): Boolean = emailRegex.matches(email.trim())

    fun validate(
        mode: AuthMode,
        name: String,
        email: String,
        password: String,
    ): AuthValidationResult {
        val nameError = if (mode == AuthMode.REGISTER && name.isBlank()) {
            "Bitte gib deinen Namen ein."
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
        return AuthValidationResult(nameError, emailError, passwordError)
    }
}
