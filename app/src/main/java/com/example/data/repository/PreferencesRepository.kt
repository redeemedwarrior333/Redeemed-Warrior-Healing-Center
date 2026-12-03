package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sanctuaryDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "warrior_sanctuary_prefs"
)

class PreferencesRepository(private val context: Context) {

    private val darkModeKey = booleanPreferencesKey("dark_sanctuary_mode")
    private val reminderWindowKey = stringPreferencesKey("daily_reminder_window")

    val darkSanctuaryMode: Flow<Boolean> = context.sanctuaryDataStore.data
        .map { prefs -> prefs[darkModeKey] ?: false }

    val dailyReminderWindow: Flow<String> = context.sanctuaryDataStore.data
        .map { prefs -> prefs[reminderWindowKey] ?: "8:00 AM Morning Peace" }

    suspend fun setDarkSanctuaryMode(enabled: Boolean) {
        context.sanctuaryDataStore.edit { prefs ->
            prefs[darkModeKey] = enabled
        }
    }

    suspend fun setDailyReminderWindow(window: String) {
        context.sanctuaryDataStore.edit { prefs ->
            prefs[reminderWindowKey] = window
        }
    }
}
