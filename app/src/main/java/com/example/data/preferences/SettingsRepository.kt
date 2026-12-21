package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.AppThemeMode
import com.example.data.OcrTargetLanguage
import com.example.data.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.e3refDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "e3ref_settings"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val OCR_LANG = stringPreferencesKey("ocr_target_language")
        val AUTO_SAVE = booleanPreferencesKey("auto_save_scans")
        val CONFIDENCE_WARNINGS = booleanPreferencesKey("show_confidence_warnings")
    }

    val settingsFlow: Flow<UserSettings> = context.e3refDataStore.data.map { prefs ->
        UserSettings(
            displayName = prefs[Keys.DISPLAY_NAME] ?: "مستكشف اعرف",
            themeMode = AppThemeMode.fromId(prefs[Keys.THEME_MODE] ?: AppThemeMode.SYSTEM.id),
            ocrTargetLanguage = OcrTargetLanguage.fromCode(
                prefs[Keys.OCR_LANG] ?: OcrTargetLanguage.AR.code
            ),
            autoSaveScans = prefs[Keys.AUTO_SAVE] ?: true,
            showConfidenceWarnings = prefs[Keys.CONFIDENCE_WARNINGS] ?: true
        )
    }

    suspend fun updateDisplayName(name: String) {
        val cleaned = name.trim().ifEmpty { "مستكشف اعرف" }
        context.e3refDataStore.edit { it[Keys.DISPLAY_NAME] = cleaned }
    }

    suspend fun updateThemeMode(mode: AppThemeMode) {
        context.e3refDataStore.edit { it[Keys.THEME_MODE] = mode.id }
    }

    suspend fun updateOcrLanguage(language: OcrTargetLanguage) {
        context.e3refDataStore.edit { it[Keys.OCR_LANG] = language.code }
    }

    suspend fun updateAutoSave(enabled: Boolean) {
        context.e3refDataStore.edit { it[Keys.AUTO_SAVE] = enabled }
    }

    suspend fun updateConfidenceWarnings(enabled: Boolean) {
        context.e3refDataStore.edit { it[Keys.CONFIDENCE_WARNINGS] = enabled }
    }
}
