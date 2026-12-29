package com.wavey.core.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthFormValidatorTests {

    @Test
    fun loginRequiresValidEmailAndPassword() {
        val result = AuthFormValidator.validate(AuthMode.LOGIN, name = "", email = "nope", password = "")
        assertFalse(result.isValid)
        assertNull(result.nameError)
        assertEquals("Bitte gib eine gültige E-Mail-Adresse ein.", result.emailError)
        assertEquals("Bitte gib dein Passwort ein.", result.passwordError)
    }

    @Test
    fun registerRequiresNameAndMinimumPasswordLength() {
        val result = AuthFormValidator.validate(AuthMode.REGISTER, name = "  ", email = "du@beispiel.de", password = "1234")
        assertEquals("Bitte gib deinen Namen ein.", result.nameError)
        assertNull(result.emailError)
        assertEquals("Verwende mindestens 8 Zeichen.", result.passwordError)
    }

    @Test
    fun resetOnlyValidatesEmail() {
        val result = AuthFormValidator.validate(AuthMode.RESET, name = "", email = " du@beispiel.de ", password = "")
        assertTrue(result.isValid)
    }

    @Test
    fun validRegistrationPasses() {
        val result = AuthFormValidator.validate(
            AuthMode.REGISTER,
            name = "Luis",
            email = "luis@wavey.de",
            password = "12345678",
            ageText = "27",
            isAdultConfirmed = true,
            hasAcceptedPrivacy = true,
        )
        assertTrue(result.isValid)
    }

    @Test
    fun registerRejectsUnderageAndMissingConsents() {
        val result = AuthFormValidator.validate(
            AuthMode.REGISTER,
            name = "Luis",
            email = "luis@wavey.de",
            password = "12345678",
            ageText = "17",
            isAdultConfirmed = false,
            hasAcceptedPrivacy = false,
        )
        assertFalse(result.isValid)
        assertEquals("Wavey ist erst ab 18 Jahren nutzbar.", result.ageError)
        assertEquals("Bitte bestätige, dass du mindestens 18 Jahre alt bist.", result.adultConsentError)
        assertEquals("Bitte akzeptiere die Datenschutzerklärung (DSGVO).", result.privacyConsentError)
    }
}
