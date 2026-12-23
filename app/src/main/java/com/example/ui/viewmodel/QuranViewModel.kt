package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.QuranDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.ArabicScript
import com.example.data.model.Ayah
import com.example.data.model.AyahSearchResult
import com.example.data.model.QuranLoadState
import com.example.data.model.ReadingViewMode
import com.example.data.model.Surah
import com.example.data.model.ThemeMode
import com.example.data.repository.QuranRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class QuranViewModel(application: Application) : AndroidViewModel(application) {

    private val database = QuranDatabase.getInstance(application)
    private val repository = QuranRepository(application, database.hifzDao())
    private val settingsStore = SettingsDataStore(application)

    private val _loadState = MutableStateFlow<QuranLoadState>(QuranLoadState.Loading)
    val loadState: StateFlow<QuranLoadState> = _loadState.asStateFlow()

    val settings: StateFlow<AppSettings> = settingsStore.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppSettings()
        )

    val memorizedIndices: StateFlow<Set<Int>> = repository.memorizedGlobalIndices
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _ayahSearchResults = MutableStateFlow<List<AyahSearchResult>>(emptyList())
    val ayahSearchResults: StateFlow<List<AyahSearchResult>> = _ayahSearchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    val filteredSurahs: StateFlow<List<Surah>> = combine(_loadState, _searchQuery) { state, query ->
        if (state !is QuranLoadState.Ready) return@combine emptyList()
        val q = query.trim().lowercase()
        if (q.isEmpty()) return@combine state.surahs
        state.surahs.filter { surah ->
            surah.number.toString() == q ||
                surah.englishName.lowercase().contains(q) ||
                surah.englishMeaning.lowercase().contains(q) ||
                surah.bengaliName.contains(query.trim()) ||
                surah.arabicName.contains(query.trim())
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        loadQuranData()
        observeSearch()
    }

    private fun loadQuranData() {
        viewModelScope.launch {
            _loadState.value = QuranLoadState.Loading
            runCatching { repository.loadAllSurahs() }
                .onSuccess { surahs -> _loadState.value = QuranLoadState.Ready(surahs) }
                .onFailure { err ->
                    _loadState.value = QuranLoadState.Error(
                        err.localizedMessage ?: "Failed to load Quran data."
                    )
                }
        }
    }

    private fun observeSearch() {
        viewModelScope.launch {
            combine(_searchQuery.debounce(180), _loadState) { q, state -> q to state }
                .collect { (query, state) ->
                    val trimmed = query.trim()
                    if (trimmed.isEmpty() || state !is QuranLoadState.Ready) {
                        _ayahSearchResults.value = emptyList()
                        _isSearching.value = false
                        return@collect
                    }
                    _isSearching.value = true
                    _ayahSearchResults.value = repository.searchQuran(trimmed, state.surahs)
                    _isSearching.value = false
                }
        }
    }

    fun retryLoad() {
        loadQuranData()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun clearSearch() {
        _searchQuery.value = ""
    }

    fun getSurah(number: Int): Surah? {
        val state = _loadState.value
        return if (state is QuranLoadState.Ready) {
            state.surahs.firstOrNull { it.number == number }
        } else null
    }

    fun toggleAyahMemorized(surahNumber: Int, ayah: Ayah) {
        val isMem = memorizedIndices.value.contains(ayah.globalIndex)
        viewModelScope.launch {
            repository.toggleAyahMemorized(surahNumber, ayah, isMem)
        }
    }

    fun setSurahMemorized(surah: Surah, memorize: Boolean) {
        viewModelScope.launch {
            repository.markSurahMemorized(surah, memorize)
        }
    }

    fun clearAllMemorized() {
        viewModelScope.launch {
            repository.clearAllMemorized()
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch { settingsStore.setAppLanguage(language) }
    }

    fun setArabicScript(script: ArabicScript) {
        viewModelScope.launch { settingsStore.setArabicScript(script) }
    }

    fun setTajweedEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setTajweedEnabled(enabled) }
    }

    fun setShowEnglishTranslation(show: Boolean) {
        viewModelScope.launch { settingsStore.setShowEnglishTranslation(show) }
    }

    fun setShowBengaliTranslation(show: Boolean) {
        viewModelScope.launch { settingsStore.setShowBengaliTranslation(show) }
    }

    fun setShowEnglishTransliteration(show: Boolean) {
        viewModelScope.launch { settingsStore.setShowEnglishTransliteration(show) }
    }

    fun setShowBengaliTransliteration(show: Boolean) {
        viewModelScope.launch { settingsStore.setShowBengaliTransliteration(show) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsStore.setThemeMode(mode) }
    }

    fun setArabicFontSize(sizeSp: Float) {
        viewModelScope.launch { settingsStore.setArabicFontSize(sizeSp) }
    }

    fun dismissWelcomeBanner() {
        viewModelScope.launch { settingsStore.setWelcomeBannerDismissed(true) }
    }

    fun showWelcomeBannerAgain() {
        viewModelScope.launch { settingsStore.setWelcomeBannerDismissed(false) }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setKeepScreenOn(enabled) }
    }

    fun setShowLastRead(show: Boolean) {
        viewModelScope.launch { settingsStore.setShowLastRead(show) }
    }

    fun setLastRead(surahNumber: Int, ayahNumber: Int) {
        if (surahNumber !in 1..114) return
        viewModelScope.launch { settingsStore.setLastRead(surahNumber, ayahNumber) }
    }

    fun setViewMode(mode: ReadingViewMode) {
        viewModelScope.launch { settingsStore.setViewMode(mode) }
    }
}
