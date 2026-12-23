package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.ArabicScript
import com.example.data.model.Ayah
import com.example.data.model.ReadingViewMode
import com.example.data.model.Surah
import com.example.ui.components.ArabicAyahText
import com.example.ui.components.ArabicSurahTitle
import com.example.ui.components.BismillahBanner
import com.example.ui.components.isAppInDarkTheme
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.ui.theme.ScheherazadeNewFontFamily
import com.example.ui.util.TajweedParser
import com.example.ui.util.copyAyahToClipboard
import com.example.ui.util.toArabicIndicDigits
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahDetailScreen(
    surah: Surah,
    initialAyahNumber: Int,
    settings: AppSettings,
    strings: AppStrings,
    memorizedIndices: Set<Int>,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleMemorized: (Ayah) -> Unit,
    onLastReadChanged: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onNavigateSurah: (surahNumber: Int) -> Unit
) {
    BackHandler(onBack = onBack)

    // Keep screen awake while reading Quran ayahs (ON by default, toggleable in Settings)
    val view = LocalView.current
    DisposableEffect(view, settings.keepScreenOn) {
        view.keepScreenOn = settings.keepScreenOn
        onDispose {
            view.keepScreenOn = false
        }
    }

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val meaning = if (settings.appLanguage == AppLanguage.BENGALI) surah.bengaliName else surah.englishMeaning

    // Record opening position immediately as Last Read
    LaunchedEffect(surah.number, initialAyahNumber) {
        onLastReadChanged(surah.number, initialAyahNumber.coerceIn(1, surah.ayahCount))
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("surah_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.back
                        )
                    }
                },
                title = {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = surah.englishName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "• ${surah.number}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        val modeLabel = if (settings.viewMode == ReadingViewMode.PAGE_VIEW) {
                            strings.viewModePageView
                        } else {
                            strings.viewModeVerseList
                        }
                        Text(
                            text = "$meaning • ${surah.ayahCount} ${strings.ayahsWord} • $modeLabel",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = if (settings.appLanguage == AppLanguage.BENGALI) NotoSansBengaliFontFamily else MaterialTheme.typography.labelSmall.fontFamily
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    ArabicSurahTitle(
                        arabicName = surah.arabicName,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("surah_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = strings.settingsTitle
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (settings.viewMode == ReadingViewMode.PAGE_VIEW) {
                MushafPageView(
                    surah = surah,
                    initialAyahNumber = initialAyahNumber,
                    settings = settings,
                    strings = strings,
                    onLastReadChanged = onLastReadChanged,
                    onNavigateSurah = onNavigateSurah
                )
            } else {
                val listState = rememberLazyListState()
                val headerOffset = if (surah.hasBismillahHeader) 1 else 0

                LaunchedEffect(surah.number, initialAyahNumber) {
                    if (initialAyahNumber > 1) {
                        val targetIndex = (initialAyahNumber - 1 + headerOffset).coerceAtLeast(0)
                        listState.scrollToItem(targetIndex)
                    }
                }

                // Update Last Read ayah as the user scrolls
                val firstVisibleAyah by remember(surah.number, headerOffset) {
                    derivedStateOf {
                        val idx = (listState.firstVisibleItemIndex - headerOffset).coerceAtLeast(0)
                        surah.ayahs.getOrNull(idx)?.number ?: 1
                    }
                }
                LaunchedEffect(firstVisibleAyah) {
                    onLastReadChanged(surah.number, firstVisibleAyah)
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .testTag("ayah_list"),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    if (surah.hasBismillahHeader) {
                        item(key = "bismillah_header") {
                            BismillahBanner(arabicScript = settings.arabicScript)
                        }
                    }

                    items(
                        items = surah.ayahs,
                        key = { it.globalIndex }
                    ) { ayah ->
                        val isMemorized = memorizedIndices.contains(ayah.globalIndex)
                        val isHighlighted = initialAyahNumber > 1 && ayah.number == initialAyahNumber

                        AyahCard(
                            surahNumber = surah.number,
                            ayah = ayah,
                            settings = settings,
                            strings = strings,
                            isMemorized = isMemorized,
                            isHighlighted = isHighlighted,
                            onToggleMemorized = { onToggleMemorized(ayah) },
                            onCopy = {
                                copyAyahToClipboard(context, surah, ayah, settings)
                                scope.launch {
                                    snackbarHostState.showSnackbar("${strings.copiedSnackbar} (${surah.number}:${ayah.number})")
                                }
                            }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Full-page Arabic-only Mushaf Page View with RTL swipe navigation.
 * No translations or transliterations are rendered in this mode.
 */
@Composable
private fun MushafPageView(
    surah: Surah,
    initialAyahNumber: Int,
    settings: AppSettings,
    strings: AppStrings,
    onLastReadChanged: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onNavigateSurah: (surahNumber: Int) -> Unit
) {
    // Paginate ayahs smoothly based on Arabic character count and font size
    val pages = remember(surah.number, settings.arabicScript, settings.arabicFontSizeSp) {
        val targetChars = ((28f / settings.arabicFontSizeSp.coerceIn(22f, 42f)) * 540f).toInt().coerceIn(260, 720)
        val result = ArrayList<List<Ayah>>()
        var current = ArrayList<Ayah>()
        var charSum = 0
        for (ayah in surah.ayahs) {
            val len = (if (settings.arabicScript == ArabicScript.INDOPAK) ayah.indopakText else ayah.uthmaniText).length
            val pageBudget = if (result.isEmpty() && surah.hasBismillahHeader) (targetChars * 0.82f).toInt() else targetChars
            if (current.isNotEmpty() && charSum + len > pageBudget) {
                result.add(current)
                current = ArrayList()
                charSum = 0
            }
            current.add(ayah)
            charSum += len + 6
        }
        if (current.isNotEmpty()) result.add(current)
        if (result.isEmpty()) result.add(surah.ayahs)
        result
    }

    val initialPage = remember(pages, initialAyahNumber) {
        val found = pages.indexOfFirst { p -> p.any { it.number == initialAyahNumber } }
        if (found >= 0) found else 0
    }

    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { pages.size })
    val isDark = isAppInDarkTheme(settings.themeMode)
    val defaultTextColor = MaterialTheme.colorScheme.onSurface
    val goldColor = MaterialTheme.colorScheme.secondary

    LaunchedEffect(pagerState.currentPage, pages) {
        val firstAyahOnPage = pages.getOrNull(pagerState.currentPage)?.firstOrNull()?.number ?: 1
        onLastReadChanged(surah.number, firstAyahOnPage)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp)
            .testTag("mushaf_page_view")
    ) {
        // RTL HorizontalPager so swiping mimics turning pages of a real Arabic Mushaf
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIdx ->
                val pageAyahs = pages[pageIdx]
                val fontFamily = when {
                    settings.arabicScript == ArabicScript.INDOPAK -> ScheherazadeNewFontFamily
                    settings.tajweedEnabled -> AmiriFontFamily
                    else -> AmiriQuranFontFamily
                }
                val fontSize = settings.arabicFontSizeSp.sp
                val lineHeight = fontSize * (if (settings.arabicScript == ArabicScript.UTHMANI) 2.05f else 1.95f)

                val pageText = remember(pageAyahs, settings.arabicScript, settings.tajweedEnabled, isDark, defaultTextColor, goldColor) {
                    buildAnnotatedString {
                        pageAyahs.forEachIndexed { idx, ayah ->
                            if (settings.tajweedEnabled) {
                                append(TajweedParser.parseTajweed(ayah.tajweedText, isDark, defaultTextColor))
                            } else {
                                append(if (settings.arabicScript == ArabicScript.INDOPAK) ayah.indopakText else ayah.uthmaniText)
                            }
                            append(" ")
                            withStyle(
                                SpanStyle(
                                    color = goldColor,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = (settings.arabicFontSizeSp * 0.78f).sp
                                )
                            ) {
                                append("﴿${ayah.number.toArabicIndicDigits()}﴾")
                            }
                            if (idx < pageAyahs.lastIndex) append(" ")
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, goldColor.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (pageIdx == 0 && surah.hasBismillahHeader) {
                                BismillahBanner(arabicScript = settings.arabicScript)
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                            Text(
                                text = pageText,
                                fontFamily = fontFamily,
                                fontSize = fontSize,
                                lineHeight = lineHeight,
                                color = defaultTextColor,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // Bottom page indicator & quick Previous/Next Surah navigation
        Surface(
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { onNavigateSurah(surah.number - 1) },
                    enabled = surah.number > 1,
                    modifier = Modifier.testTag("page_prev_surah")
                ) {
                    Text(strings.prevSurah, fontSize = 12.sp)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = strings.pageLabel(pagerState.currentPage + 1, pages.size),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("page_indicator_text")
                    )
                    Text(
                        text = strings.swipePagesHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = { onNavigateSurah(surah.number + 1) },
                    enabled = surah.number < 114,
                    modifier = Modifier.testTag("page_next_surah")
                ) {
                    Text(strings.nextSurah, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun AyahCard(
    surahNumber: Int,
    ayah: Ayah,
    settings: AppSettings,
    strings: AppStrings,
    isMemorized: Boolean,
    isHighlighted: Boolean,
    onToggleMemorized: () -> Unit,
    onCopy: () -> Unit
) {
    Surface(
        color = if (isHighlighted) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
        } else {
            MaterialTheme.colorScheme.background
        },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ayah_item_${surahNumber}_${ayah.number}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isMemorized) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    border = BorderStroke(
                        1.dp,
                        if (isMemorized) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Text(
                        text = "$surahNumber:${ayah.number}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isMemorized) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleMemorized,
                        modifier = Modifier.testTag("memorize_ayah_${ayah.globalIndex}")
                    ) {
                        Icon(
                            imageVector = if (isMemorized) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                            contentDescription = if (isMemorized) strings.unmarkMemorized else strings.markMemorized,
                            tint = if (isMemorized) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.testTag("copy_ayah_${ayah.globalIndex}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = strings.copyAyah,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            ArabicAyahText(
                ayah = ayah,
                settings = settings
            )

            if (settings.showEnglishTransliteration && ayah.englishTransliteration.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = ayah.englishTransliteration,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontStyle = FontStyle.Italic,
                        lineHeight = 22.sp
                    ),
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            if (settings.showBengaliTransliteration && ayah.bengaliTransliteration.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = ayah.bengaliTransliteration,
                    fontFamily = NotoSansBengaliFontFamily,
                    fontSize = 14.5.sp,
                    lineHeight = 24.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            if (settings.showEnglishTranslation && ayah.englishTranslation.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = ayah.englishTranslation,
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f)
                )
            }

            if (settings.showBengaliTranslation && ayah.bengaliTranslation.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                if (settings.showEnglishTranslation) {
                    Text(
                        text = strings.taisirulLabel,
                        fontFamily = NotoSansBengaliFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
                Text(
                    text = ayah.bengaliTranslation,
                    fontFamily = NotoSansBengaliFontFamily,
                    fontSize = 15.5.sp,
                    lineHeight = 26.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
