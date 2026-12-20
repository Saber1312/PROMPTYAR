package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppLanguage
import com.example.domain.model.OutputLanguage
import com.example.domain.model.ThemeMode
import com.example.domain.model.WorkflowMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.promptyarPrefs: DataStore<Preferences> by preferencesDataStore(
    name = "promptyar_preferences"
)

data class UserPreferences(
    val uiLanguage: AppLanguage = AppLanguage.FA,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val defaultOutputLanguage: OutputLanguage = OutputLanguage.FA,
    val defaultWorkflowMode: WorkflowMode = WorkflowMode.GUIDED,
    val autoDetectDomain: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val preferredProviderId: String = "gemini",
    val executionPreference: String = "CLOUD"
)

class UserPreferencesStore(private val context: Context) {
    private object Keys {
        val UI_LANGUAGE = stringPreferencesKey("ui_language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DEFAULT_OUTPUT_LANGUAGE = stringPreferencesKey("default_output_language")
        val DEFAULT_WORKFLOW_MODE = stringPreferencesKey("default_workflow_mode")
        val AUTO_DETECT_DOMAIN = booleanPreferencesKey("auto_detect_domain")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val PREFERRED_PROVIDER_ID = stringPreferencesKey("preferred_provider_id")
        val EXECUTION_PREFERENCE = stringPreferencesKey("execution_preference")
    }

    val preferencesFlow: Flow<UserPreferences> = context.promptyarPrefs.data.map { prefs ->
        UserPreferences(
            uiLanguage = AppLanguage.fromCode(prefs[Keys.UI_LANGUAGE]),
            themeMode = ThemeMode.fromCode(prefs[Keys.THEME_MODE]),
            defaultOutputLanguage = OutputLanguage.fromCode(prefs[Keys.DEFAULT_OUTPUT_LANGUAGE]),
            defaultWorkflowMode = WorkflowMode.fromCode(prefs[Keys.DEFAULT_WORKFLOW_MODE]),
            autoDetectDomain = prefs[Keys.AUTO_DETECT_DOMAIN] ?: true,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            preferredProviderId = prefs[Keys.PREFERRED_PROVIDER_ID] ?: "gemini",
            executionPreference = prefs[Keys.EXECUTION_PREFERENCE] ?: "CLOUD"
        )
    }

    suspend fun setUiLanguage(language: AppLanguage) {
        context.promptyarPrefs.edit { it[Keys.UI_LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        context.promptyarPrefs.edit { it[Keys.THEME_MODE] = themeMode.code }
    }

    suspend fun setDefaultOutputLanguage(outputLanguage: OutputLanguage) {
        context.promptyarPrefs.edit { it[Keys.DEFAULT_OUTPUT_LANGUAGE] = outputLanguage.code }
    }

    suspend fun setDefaultWorkflowMode(mode: WorkflowMode) {
        context.promptyarPrefs.edit { it[Keys.DEFAULT_WORKFLOW_MODE] = mode.code }
    }

    suspend fun setAutoDetectDomain(enabled: Boolean) {
        context.promptyarPrefs.edit { it[Keys.AUTO_DETECT_DOMAIN] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.promptyarPrefs.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setPreferredProvider(providerId: String) {
        context.promptyarPrefs.edit { it[Keys.PREFERRED_PROVIDER_ID] = providerId }
    }

    suspend fun setExecutionPreference(mode: String) {
        context.promptyarPrefs.edit { it[Keys.EXECUTION_PREFERENCE] = mode }
    }
}
