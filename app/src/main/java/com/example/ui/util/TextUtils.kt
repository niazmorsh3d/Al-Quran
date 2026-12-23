package com.example.ui.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import com.example.data.model.AppSettings
import com.example.data.model.ArabicScript
import com.example.data.model.Ayah
import com.example.data.model.Surah
import java.util.Locale

fun Int.toArabicIndicDigits(): String {
    val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return this.toString().map { ch ->
        if (ch in '0'..'9') arabicDigits[ch - '0'] else ch
    }.joinToString("")
}

fun Int.toBengaliDigits(): String {
    val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return this.toString().map { ch ->
        if (ch in '0'..'9') bnDigits[ch - '0'] else ch
    }.joinToString("")
}

fun formatPercentage(value: Double): String {
    return String.format(Locale.US, "%.2f%%", value)
}

fun copyAyahToClipboard(
    context: Context,
    surah: Surah,
    ayah: Ayah,
    settings: AppSettings
) {
    val arabicText = when (settings.arabicScript) {
        ArabicScript.UTHMANI -> ayah.uthmaniText
        ArabicScript.INDOPAK -> ayah.indopakText
    }
    val sb = StringBuilder()
    sb.append(arabicText).append("\n\n")
    if (settings.showEnglishTransliteration && ayah.englishTransliteration.isNotBlank()) {
        sb.append(ayah.englishTransliteration).append("\n\n")
    }
    if (settings.showBengaliTransliteration && ayah.bengaliTransliteration.isNotBlank()) {
        sb.append(ayah.bengaliTransliteration).append("\n\n")
    }
    if (settings.showEnglishTranslation && ayah.englishTranslation.isNotBlank()) {
        sb.append(ayah.englishTranslation).append("\n\n")
    }
    if (settings.showBengaliTranslation && ayah.bengaliTranslation.isNotBlank()) {
        sb.append(ayah.bengaliTranslation).append("\n\n")
    }
    sb.append("— Surah ${surah.englishName} (${surah.number}:${ayah.number})")

    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Quran ${surah.number}:${ayah.number}", sb.toString()))
}
