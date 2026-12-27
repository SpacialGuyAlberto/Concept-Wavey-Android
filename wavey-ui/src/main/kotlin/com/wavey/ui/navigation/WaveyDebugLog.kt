package com.wavey.ui.navigation

import android.util.Log

/**
 * Lightweight debug logger for Android Studio Logcat (`tag:Wavey` / `package:com.wavey.app`).
 * Enabled automatically in debug builds from MainActivity.
 */
object WaveyDebugLog {
    const val TAG: String = "Wavey"

    @Volatile
    var isEnabled: Boolean = true

    fun d(category: String, message: String) {
        if (!isEnabled) return
        Log.d(TAG, "[$category] $message")
    }

    fun i(category: String, message: String) {
        if (!isEnabled) return
        Log.i(TAG, "[$category] $message")
    }

    fun w(category: String, message: String) {
        if (!isEnabled) return
        Log.w(TAG, "[$category] $message")
    }

    fun e(category: String, message: String, throwable: Throwable? = null) {
        if (!isEnabled) return
        if (throwable != null) {
            Log.e(TAG, "[$category] $message", throwable)
        } else {
            Log.e(TAG, "[$category] $message")
        }
    }
}
