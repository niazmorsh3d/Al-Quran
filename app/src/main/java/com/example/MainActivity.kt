package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.QuranLoadState
import com.example.ui.i18n.getAppStrings
import com.example.ui.screens.HifzTrackerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SurahDetailScreen
import com.example.ui.theme.AlQuranTheme
import com.example.ui.viewmodel.QuranViewModel

sealed interface AppScreen {
    data object Home : AppScreen
    data class SurahDetail(val surahNumber: Int, val initialAyah: Int = 1) : AppScreen
    data object HifzTracker : AppScreen
    data object Settings : AppScreen
}

class MainActivity : ComponentActivity() {
    private val viewModel: QuranViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val strings = remember(settings.appLanguage) { getAppStrings(settings.appLanguage) }
            val layoutDirection = if (strings.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            AlQuranTheme(themeMode = settings.themeMode) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                    AlQuranApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun AlQuranApp(viewModel: QuranViewModel) {
    val loadState by viewModel.loadState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val strings = remember(settings.appLanguage) { getAppStrings(settings.appLanguage) }
    val memorizedIndices by viewModel.memorizedIndices.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filteredSurahs by viewModel.filteredSurahs.collectAsStateWithLifecycle()
    val ayahSearchResults by viewModel.ayahSearchResults.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()

    val backStack = remember { mutableStateListOf<AppScreen>(AppScreen.Home) }
    val currentScreen = backStack.lastOrNull() ?: AppScreen.Home

    fun navigate(screen: AppScreen) {
        if (backStack.lastOrNull() != screen) {
            backStack.add(screen)
        }
    }

    fun popBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    Crossfade(targetState = currentScreen, label = "screen_transition") { screen ->
        when (screen) {
            is AppScreen.Home -> {
                HomeScreen(
                    loadState = loadState,
                    settings = settings,
                    strings = strings,
                    searchQuery = searchQuery,
                    filteredSurahs = filteredSurahs,
                    ayahSearchResults = ayahSearchResults,
                    isSearching = isSearching,
                    memorizedCount = memorizedIndices.size,
                    onSearchQueryChange = viewModel::onSearchQueryChange,
                    onClearSearch = viewModel::clearSearch,
                    onSurahClick = { surahNum, ayahNum ->
                        navigate(AppScreen.SurahDetail(surahNum, ayahNum))
                    },
                    onOpenHifzTracker = { navigate(AppScreen.HifzTracker) },
                    onOpenSettings = { navigate(AppScreen.Settings) },
                    onDismissWelcome = viewModel::dismissWelcomeBanner,
                    onRetryLoad = viewModel::retryLoad
                )
            }

            is AppScreen.SurahDetail -> {
                val surah = viewModel.getSurah(screen.surahNumber)
                if (surah != null) {
                    SurahDetailScreen(
                        surah = surah,
                        initialAyahNumber = screen.initialAyah,
                        settings = settings,
                        strings = strings,
                        memorizedIndices = memorizedIndices,
                        onBack = { popBack() },
                        onOpenSettings = { navigate(AppScreen.Settings) },
                        onToggleMemorized = { ayah ->
                            viewModel.toggleAyahMemorized(surah.number, ayah)
                        },
                        onLastReadChanged = viewModel::setLastRead,
                        onNavigateSurah = { targetSurah ->
                            if (targetSurah in 1..114) {
                                backStack[backStack.lastIndex] = AppScreen.SurahDetail(targetSurah, 1)
                            }
                        }
                    )
                } else {
                    popBack()
                }
            }

            is AppScreen.HifzTracker -> {
                val allSurahs = (loadState as? QuranLoadState.Ready)?.surahs.orEmpty()
                HifzTrackerScreen(
                    surahs = allSurahs,
                    strings = strings,
                    memorizedIndices = memorizedIndices,
                    onBack = { popBack() },
                    onToggleAyah = viewModel::toggleAyahMemorized,
                    onSetSurahMemorized = viewModel::setSurahMemorized,
                    onClearAll = viewModel::clearAllMemorized
                )
            }

            is AppScreen.Settings -> {
                SettingsScreen(
                    settings = settings,
                    strings = strings,
                    onBack = { popBack() },
                    onSelectLanguage = viewModel::setAppLanguage,
                    onSelectScript = viewModel::setArabicScript,
                    onToggleTajweed = viewModel::setTajweedEnabled,
                    onToggleEnglishTranslation = viewModel::setShowEnglishTranslation,
                    onToggleBengaliTranslation = viewModel::setShowBengaliTranslation,
                    onToggleEnglishTransliteration = viewModel::setShowEnglishTransliteration,
                    onToggleBengaliTransliteration = viewModel::setShowBengaliTransliteration,
                    onSelectThemeMode = viewModel::setThemeMode,
                    onChangeFontSize = viewModel::setArabicFontSize,
                    onSelectViewMode = viewModel::setViewMode,
                    onToggleKeepScreenOn = viewModel::setKeepScreenOn,
                    onToggleShowLastRead = viewModel::setShowLastRead,
                    onShowWelcomeAgain = viewModel::showWelcomeBannerAgain
                )
            }
        }
    }
}
