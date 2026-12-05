package com.sahabatmuslim.app.presentation.quran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sahabatmuslim.app.di.AppContainer
import com.sahabatmuslim.app.domain.model.Surah
import com.sahabatmuslim.app.domain.usecase.InitializeQuranUseCase
import com.sahabatmuslim.app.domain.usecase.ObserveBookmarkedAyahsUseCase
import com.sahabatmuslim.app.domain.usecase.ObserveSurahAyahsUseCase
import com.sahabatmuslim.app.domain.usecase.ObserveSurahsUseCase
import com.sahabatmuslim.app.domain.usecase.ToggleAyahBookmarkUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class QuranViewModel(
    private val initializeQuranUseCase: InitializeQuranUseCase,
    private val observeSurahsUseCase: ObserveSurahsUseCase,
    private val observeSurahAyahsUseCase: ObserveSurahAyahsUseCase,
    private val observeBookmarkedAyahsUseCase: ObserveBookmarkedAyahsUseCase,
    private val toggleAyahBookmarkUseCase: ToggleAyahBookmarkUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuranUiState())
    val uiState: StateFlow<QuranUiState> = _uiState.asStateFlow()

    private val searchQueryFlow = MutableStateFlow("")
    private val selectedSurahNumberFlow = MutableStateFlow<Int?>(null)

    init {
        viewModelScope.launch {
            initializeQuranUseCase()
            _uiState.update { it.copy(isInitializing = false) }
        }

        searchQueryFlow
            .flatMapLatest { query -> observeSurahsUseCase(query) }
            .onEach { surahs ->
                _uiState.update { it.copy(surahs = surahs) }
            }
            .launchIn(viewModelScope)

        selectedSurahNumberFlow
            .flatMapLatest { surahNumber ->
                if (surahNumber == null) {
                    flowOf(emptyList())
                } else {
                    observeSurahAyahsUseCase(surahNumber)
                }
            }
            .onEach { ayahs ->
                _uiState.update { it.copy(selectedSurahAyahs = ayahs) }
            }
            .launchIn(viewModelScope)

        observeBookmarkedAyahsUseCase()
            .onEach { bookmarked ->
                _uiState.update { it.copy(bookmarkedAyahs = bookmarked) }
            }
            .launchIn(viewModelScope)
    }

    fun onSearchQueryChanged(query: String) {
        searchQueryFlow.value = query
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun openSurah(surah: Surah) {
        selectedSurahNumberFlow.value = surah.number
        _uiState.update { it.copy(selectedSurah = surah) }
    }

    fun closeSurah() {
        selectedSurahNumberFlow.value = null
        _uiState.update { it.copy(selectedSurah = null, selectedSurahAyahs = emptyList()) }
    }

    fun setShowBookmarksOnly(showBookmarksOnly: Boolean) {
        _uiState.update { it.copy(showBookmarksOnly = showBookmarksOnly) }
    }

    fun toggleBookmark(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            toggleAyahBookmarkUseCase(surahNumber, ayahNumber)
        }
    }

    companion object {
        fun factory(appContainer: AppContainer): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return QuranViewModel(
                        initializeQuranUseCase = appContainer.initializeQuranUseCase,
                        observeSurahsUseCase = appContainer.observeSurahsUseCase,
                        observeSurahAyahsUseCase = appContainer.observeSurahAyahsUseCase,
                        observeBookmarkedAyahsUseCase = appContainer.observeBookmarkedAyahsUseCase,
                        toggleAyahBookmarkUseCase = appContainer.toggleAyahBookmarkUseCase
                    ) as T
                }
            }
        }
    }
}
