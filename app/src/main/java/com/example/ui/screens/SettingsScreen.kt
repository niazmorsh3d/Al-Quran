package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.ArabicScript
import com.example.data.model.Ayah
import com.example.data.model.ReadingViewMode
import com.example.data.model.ThemeMode
import com.example.ui.components.ArabicAyahText
import com.example.ui.components.isAppInDarkTheme
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.ui.util.TajweedParser
import kotlin.math.roundToInt

private val PREVIEW_AYAH = Ayah(
    number = 1,
    globalIndex = 1,
    uthmaniText = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
    indopakText = "بِسۡمِ اللّٰهِ الرَّحۡمٰنِ الرَّحِيۡمِ",
    tajweedText = "بِسْمِ [h:1[ٱ]للَّهِ [h:2[ٱ][l[ل]رَّحْمَ[n[ـٰ]نِ [h:3[ٱ][l[ل]رَّح[p[ِي]مِ",
    englishTransliteration = "Bismillaahir Rahmaanir Raheem",
    bengaliTransliteration = "বিসমিল্লাহির রাহমানির রাহীম",
    englishTranslation = "In the name of Allah, the Entirely Merciful, the Especially Merciful.",
    bengaliTranslation = "(আরম্ভ করছি) পরম করুণাময় অসীম দয়াময় আল্লাহর নামে।"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    strings: AppStrings,
    onBack: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectScript: (ArabicScript) -> Unit,
    onToggleTajweed: (Boolean) -> Unit,
    onToggleEnglishTranslation: (Boolean) -> Unit,
    onToggleBengaliTranslation: (Boolean) -> Unit,
    onToggleEnglishTransliteration: (Boolean) -> Unit,
    onToggleBengaliTransliteration: (Boolean) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onChangeFontSize: (Float) -> Unit,
    onSelectViewMode: (ReadingViewMode) -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onToggleShowLastRead: (Boolean) -> Unit,
    onShowWelcomeAgain: () -> Unit
) {
    BackHandler(onBack = onBack)
    var showLegend by remember { mutableStateOf(false) }
    val isDark = isAppInDarkTheme(settings.themeMode)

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
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button")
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
                            text = strings.settingsTitle,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = strings.settingsSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .testTag("settings_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // App Language selector (English default + Bengali, Arabic, Urdu, Indonesian)
                item(key = "app_language") {
                    SettingsSectionCard(title = strings.languageSectionTitle) {
                        Text(
                            text = strings.languageSectionSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = settings.appLanguage == lang,
                                    onClick = { onSelectLanguage(lang) },
                                    label = {
                                        Text(
                                            text = lang.nativeLabel,
                                            fontFamily = if (lang == AppLanguage.BENGALI) NotoSansBengaliFontFamily else null
                                        )
                                    },
                                    modifier = Modifier.testTag("lang_${lang.code}")
                                )
                            }
                        }
                    }
                }

                // Reading Experience: View Mode (Verse List / Page View), Keep Screen On, Last Read
                item(key = "reading_experience") {
                    SettingsSectionCard(title = strings.readingOptionsTitle) {
                        Text(
                            text = strings.viewModeLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            ReadingViewMode.entries.forEachIndexed { index, mode ->
                                SegmentedButton(
                                    selected = settings.viewMode == mode,
                                    onClick = { onSelectViewMode(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = ReadingViewMode.entries.size
                                    ),
                                    modifier = Modifier.testTag("view_mode_${mode.name.lowercase()}")
                                ) {
                                    Text(
                                        if (mode == ReadingViewMode.VERSE_LIST) strings.viewModeVerseList
                                        else strings.viewModePageView
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.viewModeHelper,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(10.dp))

                        SettingsToggleRow(
                            title = strings.keepScreenOnTitle,
                            subtitle = strings.keepScreenOnSubtitle,
                            checked = settings.keepScreenOn,
                            onCheckedChange = onToggleKeepScreenOn,
                            testTag = "toggle_keep_screen_on"
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        SettingsToggleRow(
                            title = strings.showLastReadTitle,
                            subtitle = strings.showLastReadSubtitle,
                            checked = settings.showLastRead,
                            onCheckedChange = onToggleShowLastRead,
                            testTag = "toggle_show_last_read"
                        )
                    }
                }

                // Live Preview Card
                item(key = "live_preview") {
                    SettingsSectionCard(title = strings.previewSectionTitle) {
                        ArabicAyahText(ayah = PREVIEW_AYAH, settings = settings)
                        if (settings.showEnglishTransliteration) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = PREVIEW_AYAH.englishTransliteration,
                                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        if (settings.showBengaliTransliteration) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = PREVIEW_AYAH.bengaliTransliteration,
                                fontFamily = NotoSansBengaliFontFamily,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        if (settings.showEnglishTranslation) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = PREVIEW_AYAH.englishTranslation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                            )
                        }
                        if (settings.showBengaliTranslation) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = PREVIEW_AYAH.bengaliTranslation,
                                fontFamily = NotoSansBengaliFontFamily,
                                fontSize = 14.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Arabic Script & Tajweed
                item(key = "script_tajweed") {
                    SettingsSectionCard(title = strings.scriptSectionTitle) {
                        Text(
                            text = strings.scriptStyleLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            ArabicScript.entries.forEachIndexed { index, script ->
                                SegmentedButton(
                                    selected = settings.arabicScript == script,
                                    onClick = { onSelectScript(script) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = ArabicScript.entries.size
                                    ),
                                    modifier = Modifier.testTag("script_${script.name.lowercase()}")
                                ) {
                                    Text(strings.scriptLabel(script))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(12.dp))

                        SettingsToggleRow(
                            title = strings.tajweedTitle,
                            subtitle = strings.tajweedSubtitle,
                            checked = settings.tajweedEnabled,
                            onCheckedChange = onToggleTajweed,
                            testTag = "toggle_tajweed"
                        )

                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showLegend = !showLegend }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = strings.tajweedGuide,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(
                                imageVector = if (showLegend) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = strings.tajweedGuide,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        AnimatedVisibility(visible = showLegend) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 6.dp)
                            ) {
                                TajweedParser.legendItems.forEach { item ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(if (isDark) item.darkColor else item.lightColor)
                                        )
                                        Column {
                                            Text(
                                                text = if (settings.appLanguage == AppLanguage.BENGALI) item.titleBn else item.titleEn,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.fontSizeLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${settings.arabicFontSizeSp.roundToInt()} sp",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = settings.arabicFontSizeSp,
                            onValueChange = onChangeFontSize,
                            valueRange = 22f..42f,
                            modifier = Modifier.testTag("arabic_font_size_slider")
                        )
                    }
                }

                // Translations
                item(key = "translations") {
                    SettingsSectionCard(title = strings.translationsSectionTitle) {
                        SettingsToggleRow(
                            title = strings.enTranslationTitle,
                            subtitle = strings.enTranslationSubtitle,
                            checked = settings.showEnglishTranslation,
                            onCheckedChange = onToggleEnglishTranslation,
                            testTag = "toggle_en_translation"
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        SettingsToggleRow(
                            title = strings.bnTranslationTitle,
                            subtitle = strings.bnTranslationSubtitle,
                            checked = settings.showBengaliTranslation,
                            onCheckedChange = onToggleBengaliTranslation,
                            testTag = "toggle_bn_translation"
                        )
                    }
                }

                // Transliteration
                item(key = "transliteration") {
                    SettingsSectionCard(title = strings.transliterationSectionTitle) {
                        SettingsToggleRow(
                            title = strings.enTranslitTitle,
                            subtitle = strings.enTranslitSubtitle,
                            checked = settings.showEnglishTransliteration,
                            onCheckedChange = onToggleEnglishTransliteration,
                            testTag = "toggle_en_transliteration"
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        SettingsToggleRow(
                            title = strings.bnTranslitTitle,
                            subtitle = strings.bnTranslitSubtitle,
                            checked = settings.showBengaliTransliteration,
                            onCheckedChange = onToggleBengaliTransliteration,
                            testTag = "toggle_bn_transliteration"
                        )
                    }
                }

                // Theme / Appearance
                item(key = "theme") {
                    SettingsSectionCard(title = strings.themeSectionTitle) {
                        Text(
                            text = strings.themeHelper,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            ThemeMode.entries.forEachIndexed { index, mode ->
                                SegmentedButton(
                                    selected = settings.themeMode == mode,
                                    onClick = { onSelectThemeMode(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = ThemeMode.entries.size
                                    ),
                                    modifier = Modifier.testTag("theme_${mode.name.lowercase()}")
                                ) {
                                    Text(strings.themeLabel(mode))
                                }
                            }
                        }
                    }
                }

                // About, Version & Open-Source GPLv3 License
                item(key = "about_version") {
                    SettingsSectionCard(title = strings.aboutSectionTitle) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.versionLabel(BuildConfig.VERSION_NAME),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.testTag("app_version_text")
                                )
                                Text(
                                    text = strings.buildAndDataLabel(BuildConfig.VERSION_CODE),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = strings.sourcesLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(14.dp))

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gpl3_license_card")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.VerifiedUser,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = strings.licenseBadge,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = strings.licenseSummary,
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.7f)
                                ) {
                                    Text(
                                        text = strings.offlineAdFreeBadge,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        if (settings.welcomeBannerDismissed) {
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(
                                onClick = {
                                    onShowWelcomeAgain()
                                    onBack()
                                },
                                modifier = Modifier.testTag("restore_welcome_banner_button")
                            ) {
                                Text(strings.showWelcomeAgain)
                            }
                        }
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
