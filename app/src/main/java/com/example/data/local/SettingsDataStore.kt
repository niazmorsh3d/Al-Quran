package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.ArabicScript
import com.example.data.model.ReadingViewMode
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "quran_settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val ARABIC_SCRIPT = stringPreferencesKey("arabic_script")
        val TAJWEED_ENABLED = booleanPreferencesKey("tajweed_enabled")
        val SHOW_EN_TRANSLATION = booleanPreferencesKey("show_en_translation")
        val SHOW_BN_TRANSLATION = booleanPreferencesKey("show_bn_translation")
        val SHOW_EN_TRANSLITERATION = booleanPreferencesKey("show_en_transliteration")
        val SHOW_BN_TRANSLITERATION = booleanPreferencesKey("show_bn_transliteration")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
        val WELCOME_BANNER_DISMISSED = booleanPreferencesKey("welcome_banner_dismissed")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val SHOW_LAST_READ = booleanPreferencesKey("show_last_read")
        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        val VIEW_MODE = stringPreferencesKey("view_mode")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        val langName = prefs[Keys.APP_LANGUAGE] ?: AppLanguage.ENGLISH.name
        val scriptName = prefs[Keys.ARABIC_SCRIPT] ?: ArabicScript.UTHMANI.name
        val themeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val viewModeName = prefs[Keys.VIEW_MODE] ?: ReadingViewMode.VERSE_LIST.name
        AppSettings(
            appLanguage = runCatching { AppLanguage.valueOf(langName) }.getOrDefault(AppLanguage.ENGLISH),
            arabicScript = runCatching { ArabicScript.valueOf(scriptName) }.getOrDefault(ArabicScript.UTHMANI),
            tajweedEnabled = prefs[Keys.TAJWEED_ENABLED] ?: false,
            showEnglishTranslation = prefs[Keys.SHOW_EN_TRANSLATION] ?: true,
            showBengaliTranslation = prefs[Keys.SHOW_BN_TRANSLATION] ?: false,
            showEnglishTransliteration = prefs[Keys.SHOW_EN_TRANSLITERATION] ?: false,
            showBengaliTransliteration = prefs[Keys.SHOW_BN_TRANSLITERATION] ?: false,
            themeMode = runCatching { ThemeMode.valueOf(themeName) }.getOrDefault(ThemeMode.SYSTEM),
            arabicFontSizeSp = prefs[Keys.ARABIC_FONT_SIZE] ?: 28f,
            welcomeBannerDismissed = prefs[Keys.WELCOME_BANNER_DISMISSED] ?: false,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            showLastRead = prefs[Keys.SHOW_LAST_READ] ?: true,
            lastReadSurah = prefs[Keys.LAST_READ_SURAH] ?: 0,
            lastReadAyah = prefs[Keys.LAST_READ_AYAH] ?: 1,
            viewMode = runCatching { ReadingViewMode.valueOf(viewModeName) }.getOrDefault(ReadingViewMode.VERSE_LIST)
        )
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.settingsDataStore.edit { it[Keys.APP_LANGUAGE] = language.name }
    }

    suspend fun setArabicScript(script: ArabicScript) {
        context.settingsDataStore.edit { it[Keys.ARABIC_SCRIPT] = script.name }
    }

    suspend fun setTajweedEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.TAJWEED_ENABLED] = enabled }
    }

    suspend fun setShowEnglishTranslation(show: Boolean) {
        context.settingsDataStore.edit { it[Keys.SHOW_EN_TRANSLATION] = show }
    }

    suspend fun setShowBengaliTranslation(show: Boolean) {
        context.settingsDataStore.edit { it[Keys.SHOW_BN_TRANSLATION] = show }
    }

    suspend fun setShowEnglishTransliteration(show: Boolean) {
        context.settingsDataStore.edit { it[Keys.SHOW_EN_TRANSLITERATION] = show }
    }

    suspend fun setShowBengaliTransliteration(show: Boolean) {
        context.settingsDataStore.edit { it[Keys.SHOW_BN_TRANSLITERATION] = show }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setArabicFontSize(sizeSp: Float) {
        context.settingsDataStore.edit { it[Keys.ARABIC_FONT_SIZE] = sizeSp.coerceIn(20f, 44f) }
    }

    suspend fun setWelcomeBannerDismissed(dismissed: Boolean) {
        context.settingsDataStore.edit { it[Keys.WELCOME_BANNER_DISMISSED] = dismissed }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun setShowLastRead(show: Boolean) {
        context.settingsDataStore.edit { it[Keys.SHOW_LAST_READ] = show }
    }

    suspend fun setLastRead(surahNumber: Int, ayahNumber: Int) {
        context.settingsDataStore.edit {
            it[Keys.LAST_READ_SURAH] = surahNumber
            it[Keys.LAST_READ_AYAH] = ayahNumber.coerceAtLeast(1)
        }
    }

    suspend fun setViewMode(mode: ReadingViewMode) {
        context.settingsDataStore.edit { it[Keys.VIEW_MODE] = mode.name }
    }
}
