package com.example.data.model

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val isRtl: Boolean = false
) {
    ENGLISH("en", "English", false),
    BENGALI("bn", "বাংলা", false),
    ARABIC("ar", "العربية", true),
    URDU("ur", "اردو", true),
    INDONESIAN("id", "Bahasa Indonesia", false)
}

enum class ArabicScript(val labelEn: String, val labelBn: String) {
    UTHMANI("Uthmani", "উসমানি"),
    INDOPAK("IndoPak", "ইন্দোপাক")
}

enum class ReadingViewMode {
    VERSE_LIST,
    PAGE_VIEW
}

enum class ThemeMode(val labelEn: String, val labelBn: String) {
    SYSTEM("System", "সিস্টেম"),
    LIGHT("Light", "সাদা"),
    DARK("Dark", "কালো")
}

data class Ayah(
    val number: Int,
    val globalIndex: Int,
    val uthmaniText: String,
    val indopakText: String,
    val tajweedText: String,
    val englishTransliteration: String,
    val bengaliTransliteration: String,
    val englishTranslation: String,
    val bengaliTranslation: String
)

data class Surah(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val englishMeaning: String,
    val bengaliName: String,
    val revelationType: String,
    val ayahCount: Int,
    val hasBismillahHeader: Boolean,
    val ayahs: List<Ayah>
)

data class AppSettings(
    val appLanguage: AppLanguage = AppLanguage.ENGLISH,
    val arabicScript: ArabicScript = ArabicScript.UTHMANI,
    val tajweedEnabled: Boolean = false,
    val showEnglishTranslation: Boolean = true,
    val showBengaliTranslation: Boolean = false,
    val showEnglishTransliteration: Boolean = false,
    val showBengaliTransliteration: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val arabicFontSizeSp: Float = 28f,
    val welcomeBannerDismissed: Boolean = false,
    val keepScreenOn: Boolean = true,
    val showLastRead: Boolean = true,
    val lastReadSurah: Int = 0,
    val lastReadAyah: Int = 1,
    val viewMode: ReadingViewMode = ReadingViewMode.VERSE_LIST
)

data class AyahSearchResult(
    val surah: Surah,
    val ayah: Ayah,
    val matchedField: String
)

sealed class QuranLoadState {
    data object Loading : QuranLoadState()
    data class Ready(val surahs: List<Surah>) : QuranLoadState()
    data class Error(val message: String) : QuranLoadState()
}

const val TOTAL_QURAN_AYAHS = 6236
const val TOTAL_QURAN_SURAHS = 114
