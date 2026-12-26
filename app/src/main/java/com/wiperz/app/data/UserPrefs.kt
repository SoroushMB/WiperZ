package com.wiperz.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import uniffi.wiperz_core.AccessMode

private val Context.dataStore by preferencesDataStore(name = "wiperz_prefs")

data class AppSettings(
    val onboardingCompleted: Boolean = false,
    val accessMode: AccessMode = AccessMode.NORMAL,
    val useDynamicColor: Boolean = true,
    val biometricLockEnabled: Boolean = false,
    val purgeRoots: Set<String> = emptySet(),
    val purgeMaxAgeDays: Int = 30,
    val includeDevArtifacts: Boolean = true,
)

class UserPrefs(private val context: Context) {

    private object Keys {
        val onboardingCompleted = booleanPreferencesKey("onboarding_completed")
        val accessMode = stringPreferencesKey("access_mode")
        val useDynamicColor = booleanPreferencesKey("use_dynamic_color")
        val biometricLock = booleanPreferencesKey("biometric_lock")
        val purgeRoots = stringSetPreferencesKey("purge_roots")
        val purgeMaxAgeDays = intPreferencesKey("purge_max_age_days")
        val includeDevArtifacts = booleanPreferencesKey("include_dev_artifacts")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            onboardingCompleted = prefs[Keys.onboardingCompleted] ?: false,
            accessMode = if (prefs[Keys.accessMode] == AccessMode.FULL_SHIZUKU.name) {
                AccessMode.FULL_SHIZUKU
            } else {
                AccessMode.NORMAL
            },
            useDynamicColor = prefs[Keys.useDynamicColor] ?: true,
            biometricLockEnabled = prefs[Keys.biometricLock] ?: false,
            purgeRoots = prefs[Keys.purgeRoots] ?: emptySet(),
            purgeMaxAgeDays = prefs[Keys.purgeMaxAgeDays] ?: 30,
            includeDevArtifacts = prefs[Keys.includeDevArtifacts] ?: true,
        )
    }

    suspend fun completeOnboarding(mode: AccessMode) {
        context.dataStore.edit {
            it[Keys.onboardingCompleted] = true
            it[Keys.accessMode] = mode.name
        }
    }

    suspend fun setAccessMode(mode: AccessMode) {
        context.dataStore.edit { it[Keys.accessMode] = mode.name }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.dataStore.edit { it[Keys.useDynamicColor] = enabled }
    }

    suspend fun setBiometricLock(enabled: Boolean) {
        context.dataStore.edit { it[Keys.biometricLock] = enabled }
    }

    suspend fun setPurgeConfig(roots: Set<String>, maxAgeDays: Int, includeDevArtifacts: Boolean) {
        context.dataStore.edit {
            it[Keys.purgeRoots] = roots
            it[Keys.purgeMaxAgeDays] = maxAgeDays
            it[Keys.includeDevArtifacts] = includeDevArtifacts
        }
    }
}
