package com.streamalert.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.streamalert.app.data.remote.TmdbKeyStore
import com.streamalert.app.model.StreamingService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "stream_alert_prefs")

data class UserSettings(
    val onboardingCompleted: Boolean = true,
    val selectedServiceKeys: Set<String> = StreamingService.entries.map { it.key }.toSet(),
    val region: String = "US",
    val alertsEnabled: Boolean = true,
    val rentAlertsEnabled: Boolean = false,
    val lastGlobalCheckEpochMs: Long = 0L,
    val tmdbApiKey: String = ""
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val SELECTED_SERVICES = stringSetPreferencesKey("selected_services")
        val REGION = stringPreferencesKey("region")
        val ALERTS_ENABLED = booleanPreferencesKey("alerts_enabled")
        val RENT_ALERTS_ENABLED = booleanPreferencesKey("rent_alerts_enabled")
        val LAST_GLOBAL_CHECK = longPreferencesKey("last_global_check")
        val TMDB_API_KEY = stringPreferencesKey("tmdb_api_key")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            onboardingCompleted = true,
            selectedServiceKeys = StreamingService.entries.map { it.key }.toSet(),
            region = prefs[Keys.REGION] ?: "US",
            alertsEnabled = prefs[Keys.ALERTS_ENABLED] ?: true,
            rentAlertsEnabled = prefs[Keys.RENT_ALERTS_ENABLED] ?: false,
            lastGlobalCheckEpochMs = prefs[Keys.LAST_GLOBAL_CHECK] ?: 0L,
            tmdbApiKey = (prefs[Keys.TMDB_API_KEY] ?: "").also { TmdbKeyStore.apiKey = it }
        )
    }

    suspend fun getSettingsOnce(): UserSettings = settingsFlow.first()

    suspend fun completeOnboarding(selectedKeys: Set<String>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_SERVICES] = selectedKeys
            prefs[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun setSelectedServices(selectedKeys: Set<String>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_SERVICES] = selectedKeys
        }
    }

    suspend fun setTmdbApiKey(key: String) {
        TmdbKeyStore.apiKey = key.trim()
        context.dataStore.edit { prefs -> prefs[Keys.TMDB_API_KEY] = key.trim() }
    }

    suspend fun setRegion(region: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.REGION] = region
        }
    }

    suspend fun setAlertsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ALERTS_ENABLED] = enabled
        }
    }

    suspend fun setRentAlertsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.RENT_ALERTS_ENABLED] = enabled
        }
    }

    suspend fun setLastGlobalCheck(epochMs: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_GLOBAL_CHECK] = epochMs
        }
    }
}
