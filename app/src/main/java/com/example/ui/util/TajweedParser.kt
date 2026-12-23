package com.example.ui.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle

data class TajweedLegendItem(
    val code: Char,
    val titleEn: String,
    val titleBn: String,
    val lightColor: Color,
    val darkColor: Color
)

object TajweedParser {
    private val TAG_PATTERN = Regex("""\[([a-z])(?::\d+)?\[([^\[\]]*)]""")

    // Authentic Mushaf Tajweed palette tuned for crisp contrast in both light & dark themes
    private val lightColors = mapOf(
        'h' to Color(0xFF94A3B8), // Hamzatul Wasl (silent)
        's' to Color(0xFF94A3B8), // Silent letter
        'l' to Color(0xFF94A3B8), // Lam Shamsiyyah
        'u' to Color(0xFF7D8C85), // Idgham without Ghunnah
        'd' to Color(0xFF7D8C85), // Idgham Mutajanisayn
        'b' to Color(0xFF7D8C85), // Idgham Mutaqaribayn
        'n' to Color(0xFFB7791F), // Madd Normal (2 harakat)
        'p' to Color(0xFFD96B16), // Madd Permissible (2/4/6)
        'm' to Color(0xFFC02626), // Madd Lazim (6)
        'o' to Color(0xFFD9383A), // Madd Obligatory (4/5)
        'q' to Color(0xFF1D6FA5), // Qalqalah (echo)
        'c' to Color(0xFFC2185B), // Ikhfa Shafawi
        'f' to Color(0xFFAD1457), // Ikhfa
        'w' to Color(0xFF15803D), // Idgham Shafawi
        'a' to Color(0xFF15803D), // Idgham with Ghunnah
        'g' to Color(0xFF1E9E58), // Ghunnah (nasalization)
        'i' to Color(0xFF0F766E)  // Iqlab
    )

    private val darkColors = mapOf(
        'h' to Color(0xFF6B7C75),
        's' to Color(0xFF6B7C75),
        'l' to Color(0xFF6B7C75),
        'u' to Color(0xFF83968E),
        'd' to Color(0xFF83968E),
        'b' to Color(0xFF83968E),
        'n' to Color(0xFFE9B949),
        'p' to Color(0xFFF59E42),
        'm' to Color(0xFFFF6B6B),
        'o' to Color(0xFFFF7D7D),
        'q' to Color(0xFF60B2F5),
        'c' to Color(0xFFF472B6),
        'f' to Color(0xFFEC4899),
        'w' to Color(0xFF4ADE80),
        'a' to Color(0xFF4ADE80),
        'g' to Color(0xFF6EE7A0),
        'i' to Color(0xFF2DD4BF)
    )

    val legendItems = listOf(
        TajweedLegendItem('g', "Ghunnah (Nasalization)", "গুন্নাহ (নাসিক্য উচ্চারণ)", Color(0xFF1E9E58), Color(0xFF6EE7A0)),
        TajweedLegendItem('q', "Qalqalah (Echo)", "কলকলাহ (প্রতিধ্বনি)", Color(0xFF1D6FA5), Color(0xFF60B2F5)),
        TajweedLegendItem('f', "Ikhfa (Concealment)", "ইখফা (গোপন উচ্চারণ)", Color(0xFFAD1457), Color(0xFFEC4899)),
        TajweedLegendItem('a', "Idgham with Ghunnah", "ইদগাম বা-গুন্নাহ", Color(0xFF15803D), Color(0xFF4ADE80)),
        TajweedLegendItem('i', "Iqlab (Conversion)", "ইকলাব (পরিবর্তন)", Color(0xFF0F766E), Color(0xFF2DD4BF)),
        TajweedLegendItem('n', "Madd Normal (2)", "মাদ্দে তাবীঈ (২ আলিফ)", Color(0xFFB7791F), Color(0xFFE9B949)),
        TajweedLegendItem('p', "Madd Permissible (2–6)", "মাদ্দে জায়িয (২–৬)", Color(0xFFD96B16), Color(0xFFF59E42)),
        TajweedLegendItem('m', "Madd Necessary (4–6)", "মাদ্দে লাযিম / ওয়াজিব (৪–৬)", Color(0xFFC02626), Color(0xFFFF6B6B)),
        TajweedLegendItem('h', "Silent / Wasl / Shamsiyyah", "সাইলেন্ট / হামযাতুল ওয়াসল", Color(0xFF94A3B8), Color(0xFF6B7C75))
    )

    fun parseTajweed(
        raw: String,
        isDarkTheme: Boolean,
        defaultColor: Color
    ): AnnotatedString {
        val palette = if (isDarkTheme) darkColors else lightColors
        return buildAnnotatedString {
            var cursor = 0
            val matches = TAG_PATTERN.findAll(raw)
            for (match in matches) {
                if (match.range.first > cursor) {
                    append(raw.substring(cursor, match.range.first))
                }
                val code = match.groupValues[1].firstOrNull()
                val inner = match.groupValues[2]
                val color = palette[code] ?: defaultColor
                withStyle(SpanStyle(color = color)) {
                    append(inner)
                }
                cursor = match.range.last + 1
            }
            if (cursor < raw.length) {
                // Remove any unmatched nested leftover bracket syntax gracefully
                append(raw.substring(cursor))
            }
        }
    }

    fun stripTags(raw: String): String {
        return TAG_PATTERN.replace(raw) { it.groupValues[2] }
    }
}
