package com.example.codelearn.data.local

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

/** onboardingDone == null means "not loaded yet". */
data class AppSettings(
    val onboardingDone: Boolean? = null,
    val themeMode: Int = 0, // 0 system, 1 light, 2 dark
    val language: String = "en",
    val currency: String = "USD",
    val weeklyGoal: Int = 5
)

class SettingsStore(private val ctx: Context) {
    private object K {
        val onboarding = booleanPreferencesKey("onboarding_done")
        val theme = intPreferencesKey("theme_mode")
        val language = stringPreferencesKey("language")
        val currency = stringPreferencesKey("currency")
        val goal = intPreferencesKey("weekly_goal")
    }

    val flow: Flow<AppSettings> = ctx.settingsDataStore.data.map { p: Preferences ->
        AppSettings(
            onboardingDone = p[K.onboarding] ?: false,
            themeMode = p[K.theme] ?: 0,
            language = p[K.language] ?: "en",
            currency = p[K.currency] ?: "USD",
            weeklyGoal = p[K.goal] ?: 5
        )
    }

    suspend fun setOnboardingDone() = ctx.settingsDataStore.edit { it[K.onboarding] = true }
    suspend fun setTheme(v: Int) = ctx.settingsDataStore.edit { it[K.theme] = v }
    suspend fun setLanguage(v: String) = ctx.settingsDataStore.edit { it[K.language] = v }
    suspend fun setCurrency(v: String) = ctx.settingsDataStore.edit { it[K.currency] = v }
    suspend fun setWeeklyGoal(v: Int) = ctx.settingsDataStore.edit { it[K.goal] = v }
}
