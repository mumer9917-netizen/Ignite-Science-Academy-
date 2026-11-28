package com.ignitescience.academy.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "academy_settings")

data class AcademyPreferences(
    val languageCode: String = "en",
    val darkMode: Boolean = false,
    val feeReminderDay: Int = 5,
    val defaultMonthlyFee: Int = 4500,
    val enableFeeReminders: Boolean = true,
    val enableExamAlerts: Boolean = true
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val FEE_REMINDER_DAY = intPreferencesKey("fee_reminder_day")
        val DEFAULT_FEE = intPreferencesKey("default_monthly_fee")
        val ENABLE_FEE_REMINDERS = booleanPreferencesKey("enable_fee_reminders")
        val ENABLE_EXAM_ALERTS = booleanPreferencesKey("enable_exam_alerts")
    }

    val preferences: Flow<AcademyPreferences> = context.dataStore.data.map { prefs ->
        AcademyPreferences(
            languageCode = prefs[Keys.LANGUAGE] ?: "en",
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            feeReminderDay = prefs[Keys.FEE_REMINDER_DAY] ?: 5,
            defaultMonthlyFee = prefs[Keys.DEFAULT_FEE] ?: 4500,
            enableFeeReminders = prefs[Keys.ENABLE_FEE_REMINDERS] ?: true,
            enableExamAlerts = prefs[Keys.ENABLE_EXAM_ALERTS] ?: true
        )
    }

    suspend fun setLanguage(code: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = code }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setFeeReminderDay(day: Int) {
        context.dataStore.edit { it[Keys.FEE_REMINDER_DAY] = day.coerceIn(1, 28) }
    }

    suspend fun setDefaultFee(amount: Int) {
        context.dataStore.edit { it[Keys.DEFAULT_FEE] = amount.coerceAtLeast(0) }
    }

    suspend fun setFeeRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ENABLE_FEE_REMINDERS] = enabled }
    }

    suspend fun setExamAlertsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ENABLE_EXAM_ALERTS] = enabled }
    }
}
