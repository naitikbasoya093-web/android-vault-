package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.vaultDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "koshvault_preferences"
)

enum class AutoLockTimeout(val label: String, val millis: Long) {
    IMMEDIATE("Immediately", 0L),
    ONE_MIN("1 minute", 60_000L),
    FIVE_MIN("5 minutes", 300_000L),
    NEVER("Keep open in session", -1L)
}

data class SecuritySettings(
    val isPinConfigured: Boolean = false,
    val pinLength: Int = 4,
    val pinSalt: String = "",
    val pinHash: String = "",
    val biometricEnabled: Boolean = false,
    val screenPrivacyEnabled: Boolean = false,
    val darkThemeEnabled: Boolean = true,
    val autoLockTimeout: AutoLockTimeout = AutoLockTimeout.ONE_MIN,
    val examplesSeeded: Boolean = false,
    val failedAttempts: Int = 0,
    val lockoutUntilEpochMs: Long = 0L
)

class SecurityPreferences(private val context: Context) {
    private object Keys {
        val PIN_CONFIGURED = booleanPreferencesKey("pin_configured")
        val PIN_LENGTH = intPreferencesKey("pin_length")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val SCREEN_PRIVACY = booleanPreferencesKey("screen_privacy")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val AUTO_LOCK = stringPreferencesKey("auto_lock")
        val EXAMPLES_SEEDED = booleanPreferencesKey("examples_seeded")
        val FAILED_ATTEMPTS = intPreferencesKey("failed_attempts")
        val LOCKOUT_UNTIL = longPreferencesKey("lockout_until")
    }

    val settingsFlow: Flow<SecuritySettings> = context.vaultDataStore.data.map { prefs ->
        val timeoutName = prefs[Keys.AUTO_LOCK] ?: AutoLockTimeout.ONE_MIN.name
        val timeout = AutoLockTimeout.entries.firstOrNull { it.name == timeoutName }
            ?: AutoLockTimeout.ONE_MIN
        SecuritySettings(
            isPinConfigured = prefs[Keys.PIN_CONFIGURED] ?: false,
            pinLength = prefs[Keys.PIN_LENGTH] ?: 4,
            pinSalt = prefs[Keys.PIN_SALT] ?: "",
            pinHash = prefs[Keys.PIN_HASH] ?: "",
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: false,
            screenPrivacyEnabled = prefs[Keys.SCREEN_PRIVACY] ?: false,
            darkThemeEnabled = prefs[Keys.DARK_THEME] ?: true,
            autoLockTimeout = timeout,
            examplesSeeded = prefs[Keys.EXAMPLES_SEEDED] ?: false,
            failedAttempts = prefs[Keys.FAILED_ATTEMPTS] ?: 0,
            lockoutUntilEpochMs = prefs[Keys.LOCKOUT_UNTIL] ?: 0L
        )
    }

    suspend fun savePin(pinLength: Int, saltBase64: String, hashBase64: String, enableBiometric: Boolean? = null) {
        context.vaultDataStore.edit { prefs ->
            prefs[Keys.PIN_CONFIGURED] = true
            prefs[Keys.PIN_LENGTH] = pinLength
            prefs[Keys.PIN_SALT] = saltBase64
            prefs[Keys.PIN_HASH] = hashBase64
            prefs[Keys.FAILED_ATTEMPTS] = 0
            prefs[Keys.LOCKOUT_UNTIL] = 0L
            if (enableBiometric != null) {
                prefs[Keys.BIOMETRIC_ENABLED] = enableBiometric
            }
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.vaultDataStore.edit { it[Keys.BIOMETRIC_ENABLED] = enabled }
    }

    suspend fun setScreenPrivacyEnabled(enabled: Boolean) {
        context.vaultDataStore.edit { it[Keys.SCREEN_PRIVACY] = enabled }
    }

    suspend fun setDarkThemeEnabled(enabled: Boolean) {
        context.vaultDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setAutoLockTimeout(timeout: AutoLockTimeout) {
        context.vaultDataStore.edit { it[Keys.AUTO_LOCK] = timeout.name }
    }

    suspend fun markExamplesSeeded() {
        context.vaultDataStore.edit { it[Keys.EXAMPLES_SEEDED] = true }
    }

    suspend fun recordFailedAttempt(newAttempts: Int, lockoutUntil: Long) {
        context.vaultDataStore.edit { prefs ->
            prefs[Keys.FAILED_ATTEMPTS] = newAttempts
            prefs[Keys.LOCKOUT_UNTIL] = lockoutUntil
        }
    }

    suspend fun resetFailedAttempts() {
        context.vaultDataStore.edit { prefs ->
            prefs[Keys.FAILED_ATTEMPTS] = 0
            prefs[Keys.LOCKOUT_UNTIL] = 0L
        }
    }

    suspend fun wipeAllPreferences() {
        context.vaultDataStore.edit { it.clear() }
    }
}
