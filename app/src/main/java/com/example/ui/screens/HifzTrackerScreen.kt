package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Ayah
import com.example.data.model.Surah
import com.example.data.model.TOTAL_QURAN_AYAHS
import com.example.data.model.TOTAL_QURAN_SURAHS
import com.example.ui.components.ArabicSurahTitle
import com.example.ui.components.SurahNumberEmblem
import com.example.ui.i18n.AppStrings
import com.example.ui.util.formatPercentage

private enum class HifzFilter {
    ALL, IN_PROGRESS, COMPLETED, NOT_STARTED;

    fun label(strings: AppStrings): String = when (this) {
        ALL -> strings.filterAll
        IN_PROGRESS -> strings.filterInProgress
        COMPLETED -> strings.filterCompleted
        NOT_STARTED -> strings.filterNotStarted
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HifzTrackerScreen(
    surahs: List<Surah>,
    strings: AppStrings,
    memorizedIndices: Set<Int>,
    onBack: () -> Unit,
    onToggleAyah: (surahNumber: Int, ayah: Ayah) -> Unit,
    onSetSurahMemorized: (Surah, Boolean) -> Unit,
    onClearAll: () -> Unit
) {
    var selectedSurahNumber by remember { mutableStateOf<Int?>(null) }
    var searchText by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(HifzFilter.ALL) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val selectedSurah = remember(selectedSurahNumber, surahs) {
        selectedSurahNumber?.let { n -> surahs.firstOrNull { it.number == n } }
    }

    BackHandler {
        if (selectedSurah != null) {
            selectedSurahNumber = null
        } else {
            onBack()
        }
    }

    val totalMemorized = memorizedIndices.size
    val totalPercent = (totalMemorized.toDouble() / TOTAL_QURAN_AYAHS) * 100.0
    val completedSurahsCount = remember(surahs, memorizedIndices) {
        surahs.count { s -> s.ayahs.all { memorizedIndices.contains(it.globalIndex) } }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = {
                Text(
                    text = strings.resetDialogTitle,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Text(
                    text = strings.resetDialogBody(totalMemorized),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAll()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(strings.reset)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (selectedSurah != null) selectedSurahNumber = null else onBack()
                        },
                        modifier = Modifier.testTag("hifz_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.back
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = selectedSurah?.englishName ?: strings.hifzTitle,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (selectedSurah != null) {
                                val c = selectedSurah.ayahs.count { memorizedIndices.contains(it.globalIndex) }
                                "$c / ${selectedSurah.ayahCount} ${strings.ayahsWord}"
                            } else {
                                strings.hifzSubtitle
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    if (selectedSurah == null && totalMemorized > 0) {
                        IconButton(
                            onClick = { showResetConfirm = true },
                            modifier = Modifier.testTag("hifz_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = strings.resetProgress,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else if (selectedSurah != null) {
                        ArabicSurahTitle(
                            arabicName = selectedSurah.arabicName,
                            modifier = Modifier.padding(end = 12.dp)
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
            if (selectedSurah == null) {
                val filtered = remember(surahs, memorizedIndices, searchText, selectedFilter) {
                    val q = searchText.trim().lowercase()
                    surahs.filter { s ->
                        val memCount = s.ayahs.count { memorizedIndices.contains(it.globalIndex) }
                        val passesFilter = when (selectedFilter) {
                            HifzFilter.ALL -> true
                            HifzFilter.IN_PROGRESS -> memCount in 1 until s.ayahCount
                            HifzFilter.COMPLETED -> memCount == s.ayahCount
                            HifzFilter.NOT_STARTED -> memCount == 0
                        }
                        val passesQuery = q.isEmpty() ||
                            s.number.toString() == q ||
                            s.englishName.lowercase().contains(q) ||
                            s.bengaliName.contains(searchText.trim())
                        passesFilter && passesQuery
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                        .testTag("hifz_surah_list"),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    item(key = "summary_card") {
                        HifzSummaryCard(
                            totalMemorized = totalMemorized,
                            totalPercent = totalPercent,
                            completedSurahs = completedSurahsCount,
                            strings = strings,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }

                    item(key = "search_and_filters") {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                            OutlinedTextField(
                                value = searchText,
                                onValueChange = { searchText = it },
                                placeholder = { Text(strings.filterSurahPlaceholder) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Search, contentDescription = null)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("hifz_search_input")
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(HifzFilter.entries) { filter ->
                                    FilterChip(
                                        selected = selectedFilter == filter,
                                        onClick = { selectedFilter = filter },
                                        label = { Text(filter.label(strings)) },
                                        modifier = Modifier.testTag("hifz_filter_${filter.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }

                    items(items = filtered, key = { it.number }) { surah ->
                        val memCount = surah.ayahs.count { memorizedIndices.contains(it.globalIndex) }
                        val ratio = if (surah.ayahCount > 0) memCount.toFloat() / surah.ayahCount else 0f
                        val allDone = memCount == surah.ayahCount

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedSurahNumber = surah.number }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag("hifz_surah_${surah.number}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SurahNumberEmblem(
                                number = surah.number,
                                size = 40.dp,
                                tint = if (allDone) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = surah.englishName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "$memCount / ${surah.ayahCount}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (allDone) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = if (allDone) MaterialTheme.colorScheme.secondary
                                    else MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = { onSetSurahMemorized(surah, !allDone) },
                                modifier = Modifier.testTag("hifz_toggle_surah_${surah.number}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DoneAll,
                                    contentDescription = if (allDone) strings.clearAll else strings.selectAll,
                                    tint = if (allDone) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 70.dp, end = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    }
                }
            } else {
                val surahMemCount = selectedSurah.ayahs.count { memorizedIndices.contains(it.globalIndex) }
                val surahPercent = if (selectedSurah.ayahCount > 0) {
                    (surahMemCount.toDouble() / selectedSurah.ayahCount) * 100.0
                } else 0.0
                val allDone = surahMemCount == selectedSurah.ayahCount

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                        .padding(horizontal = 16.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${selectedSurah.englishName} • ${formatPercentage(surahPercent)}",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = strings.tapAyahsHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                OutlinedButton(
                                    onClick = { onSetSurahMemorized(selectedSurah, !allDone) },
                                    modifier = Modifier.testTag("hifz_select_all_button")
                                ) {
                                    Text(if (allDone) strings.clearAll else strings.selectAll)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = {
                                    if (selectedSurah.ayahCount > 0) surahMemCount.toFloat() / selectedSurah.ayahCount else 0f
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 56.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("hifz_ayah_grid")
                    ) {
                        items(items = selectedSurah.ayahs, key = { it.globalIndex }) { ayah ->
                            val isMem = memorizedIndices.contains(ayah.globalIndex)
                            Surface(
                                onClick = { onToggleAyah(selectedSurah.number, ayah) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isMem) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(
                                    1.dp,
                                    if (isMem) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("hifz_ayah_chip_${selectedSurah.number}_${ayah.number}")
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                ) {
                                    if (isMem) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = strings.memorizedWord,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                    }
                                    Text(
                                        text = ayah.number.toString(),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = if (isMem) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HifzSummaryCard(
    totalMemorized: Int,
    totalPercent: Double,
    completedSurahs: Int,
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (totalPercent / 100.0).toFloat().coerceIn(0f, 1f),
        label = "hifz_ring_progress"
    )
    val primaryColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hifz_summary_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(
                modifier = Modifier.size(92.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val stroke = 9.dp.toPx()
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = primaryColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formatPercentage(totalPercent),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = strings.memorizedWord,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$totalMemorized / $TOTAL_QURAN_AYAHS",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = strings.ayahsMemorizedLabel,
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = "$completedSurahs / $TOTAL_QURAN_SURAHS ${strings.surahsCompleteLabel}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
