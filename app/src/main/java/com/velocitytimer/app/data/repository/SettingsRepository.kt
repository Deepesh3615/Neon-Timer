package com.velocitytimer.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.velocitytimer.app.data.model.AppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences>
    by preferencesDataStore(name = "velocity_timer_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val KEEP_AWAKE  = booleanPreferencesKey("keep_awake")
        val INSPECTION  = booleanPreferencesKey("inspection")
        val HOLD_MS     = intPreferencesKey("hold_ms")
        val SOUND       = booleanPreferencesKey("sound")
        val VIBRATION   = booleanPreferencesKey("vibration")
        val ACCENT      = stringPreferencesKey("accent")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs ->
            AppSettings(
                keepAwake  = prefs[Keys.KEEP_AWAKE]  ?: true,
                inspection = prefs[Keys.INSPECTION]  ?: false,
                holdMs     = prefs[Keys.HOLD_MS]     ?: 500,
                sound      = prefs[Keys.SOUND]       ?: false,
                vibration  = prefs[Keys.VIBRATION]   ?: true,
                accent     = prefs[Keys.ACCENT]      ?: "cyan"
            )
        }

    suspend fun save(settings: AppSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.KEEP_AWAKE]  = settings.keepAwake
            prefs[Keys.INSPECTION]  = settings.inspection
            prefs[Keys.HOLD_MS]     = settings.holdMs
            prefs[Keys.SOUND]       = settings.sound
            prefs[Keys.VIBRATION]   = settings.vibration
            prefs[Keys.ACCENT]      = settings.accent
        }
    }
}
