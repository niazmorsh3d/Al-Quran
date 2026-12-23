package com.example.data.repository

import android.content.Context
import android.util.JsonReader
import com.example.data.local.HifzAyahEntity
import com.example.data.local.HifzDao
import com.example.data.model.Ayah
import com.example.data.model.AyahSearchResult
import com.example.data.model.Surah
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.InputStreamReader
import java.util.zip.GZIPInputStream

class QuranRepository(
    private val context: Context,
    private val hifzDao: HifzDao
) {
    @Volatile
    private var cachedSurahs: List<Surah>? = null

    val memorizedGlobalIndices: Flow<Set<Int>> = hifzDao.observeMemorizedIndices()
        .map { it.toSet() }

    suspend fun loadAllSurahs(): List<Surah> {
        cachedSurahs?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedSurahs?.let { return@withContext it }
            val result = ArrayList<Surah>(114)
            val assetStream = runCatching { context.assets.open("quran_data.json") }
                .getOrElse { context.assets.open("quran_data.json.gz") }
            assetStream.use { raw ->
                val buffered = BufferedInputStream(raw, 65536)
                buffered.mark(2)
                val b1 = buffered.read()
                val b2 = buffered.read()
                buffered.reset()
                val jsonStream = if (b1 == 0x1F && b2 == 0x8B) {
                    GZIPInputStream(buffered)
                } else {
                    buffered
                }
                jsonStream.use { input ->
                    JsonReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
                        reader.beginArray()
                        while (reader.hasNext()) {
                            result.add(readSurah(reader))
                        }
                        reader.endArray()
                    }
                }
            }
            cachedSurahs = result
            result
        }
    }

    private fun readSurah(reader: JsonReader): Surah {
        var number = 0
        var arabicName = ""
        var englishName = ""
        var englishMeaning = ""
        var bengaliName = ""
        var revelationType = ""
        var ayahCount = 0
        var hasBismillah = true
        val ayahs = ArrayList<Ayah>()

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "n" -> number = reader.nextInt()
                "ar" -> arabicName = reader.nextString()
                "en" -> englishName = reader.nextString()
                "enM" -> englishMeaning = reader.nextString()
                "bn" -> bengaliName = reader.nextString()
                "rev" -> revelationType = reader.nextString()
                "cnt" -> ayahCount = reader.nextInt()
                "bis" -> hasBismillah = reader.nextBoolean()
                "ay" -> {
                    reader.beginArray()
                    while (reader.hasNext()) {
                        ayahs.add(readAyah(reader))
                    }
                    reader.endArray()
                }
                else -> reader.skipValue()
            }
        }
        reader.endObject()

        return Surah(
            number = number,
            arabicName = arabicName,
            englishName = englishName,
            englishMeaning = englishMeaning,
            bengaliName = bengaliName,
            revelationType = revelationType,
            ayahCount = ayahCount,
            hasBismillahHeader = hasBismillah,
            ayahs = ayahs
        )
    }

    private fun readAyah(reader: JsonReader): Ayah {
        var number = 0
        var globalIndex = 0
        var uthmani = ""
        var indopak = ""
        var tajweed = ""
        var enTl = ""
        var bnTl = ""
        var enTr = ""
        var bnTr = ""

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "a" -> number = reader.nextInt()
                "g" -> globalIndex = reader.nextInt()
                "u" -> uthmani = reader.nextString()
                "p" -> indopak = reader.nextString()
                "t" -> tajweed = reader.nextString()
                "el" -> enTl = reader.nextString()
                "bl" -> bnTl = reader.nextString()
                "et" -> enTr = reader.nextString()
                "bt" -> bnTr = reader.nextString()
                else -> reader.skipValue()
            }
        }
        reader.endObject()

        return Ayah(
            number = number,
            globalIndex = globalIndex,
            uthmaniText = uthmani,
            indopakText = indopak,
            tajweedText = tajweed,
            englishTransliteration = enTl,
            bengaliTransliteration = bnTl,
            englishTranslation = enTr,
            bengaliTranslation = bnTr
        )
    }

    suspend fun searchQuran(
        query: String,
        surahs: List<Surah>,
        maxResults: Int = 100
    ): List<AyahSearchResult> = withContext(Dispatchers.Default) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()

        // Support direct reference lookup like "2:255" or "112:1"
        val refMatch = Regex("""^(\d{1,3})\s*[:\-]\s*(\d{1,3})$""").matchEntire(trimmed)
        if (refMatch != null) {
            val sNum = refMatch.groupValues[1].toIntOrNull()
            val aNum = refMatch.groupValues[2].toIntOrNull()
            if (sNum != null && aNum != null) {
                val s = surahs.firstOrNull { it.number == sNum }
                val a = s?.ayahs?.firstOrNull { it.number == aNum }
                if (s != null && a != null) {
                    return@withContext listOf(AyahSearchResult(s, a, "Reference"))
                }
            }
        }

        val lower = trimmed.lowercase()
        val normalizedArabicQuery = stripArabicDiacritics(trimmed)
        val hasArabicQuery = trimmed.any { it in '\u0600'..'\u06FF' }
        val results = ArrayList<AyahSearchResult>(32)

        outer@ for (surah in surahs) {
            for (ayah in surah.ayahs) {
                val matchedField = when {
                    hasArabicQuery && (
                        ayah.uthmaniText.contains(trimmed) ||
                            stripArabicDiacritics(ayah.uthmaniText).contains(normalizedArabicQuery) ||
                            stripArabicDiacritics(ayah.indopakText).contains(normalizedArabicQuery)
                        ) -> "Arabic"

                    ayah.bengaliTranslation.contains(trimmed, ignoreCase = true) -> "বাংলা অনুবাদ"
                    ayah.bengaliTransliteration.contains(trimmed, ignoreCase = true) -> "বাংলা উচ্চারণ"
                    ayah.englishTranslation.lowercase().contains(lower) -> "English"
                    ayah.englishTransliteration.lowercase().contains(lower) -> "Transliteration"
                    else -> null
                }

                if (matchedField != null) {
                    results.add(AyahSearchResult(surah, ayah, matchedField))
                    if (results.size >= maxResults) break@outer
                }
            }
        }
        results
    }

    suspend fun toggleAyahMemorized(surahNumber: Int, ayah: Ayah, currentlyMemorized: Boolean) {
        if (currentlyMemorized) {
            hifzDao.unmarkMemorized(ayah.globalIndex)
        } else {
            hifzDao.markMemorized(
                HifzAyahEntity(
                    globalIndex = ayah.globalIndex,
                    surahNumber = surahNumber,
                    ayahNumber = ayah.number
                )
            )
        }
    }

    suspend fun markSurahMemorized(surah: Surah, memorize: Boolean) {
        if (memorize) {
            val entities = surah.ayahs.map { ayah ->
                HifzAyahEntity(
                    globalIndex = ayah.globalIndex,
                    surahNumber = surah.number,
                    ayahNumber = ayah.number
                )
            }
            hifzDao.markAllMemorized(entities)
        } else {
            hifzDao.clearSurah(surah.number)
        }
    }

    suspend fun clearAllMemorized() {
        hifzDao.clearAll()
    }

    companion object {
        private val ARABIC_DIACRITICS_REGEX = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")

        fun stripArabicDiacritics(input: String): String {
            return ARABIC_DIACRITICS_REGEX.replace(input, "")
                .replace('ٱ', 'ا')
                .replace('أ', 'ا')
                .replace('إ', 'ا')
                .replace('آ', 'ا')
                .replace('ى', 'ي')
                .replace('ة', 'ه')
        }
    }
}
