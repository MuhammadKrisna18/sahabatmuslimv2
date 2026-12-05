package com.sahabatmuslim.app.presentation.quran

import com.sahabatmuslim.app.domain.model.AudioPlaybackState
import com.sahabatmuslim.app.domain.model.Ayah
import com.sahabatmuslim.app.domain.model.Surah

data class QuranUiState(
    val isInitializing: Boolean = true,
    val searchQuery: String = "",
    val surahs: List<Surah> = emptyList(),
    val selectedSurah: Surah? = null,
    val selectedSurahAyahs: List<Ayah> = emptyList(),
    val showBookmarksOnly: Boolean = false,
    val bookmarkedAyahs: List<Ayah> = emptyList(),
    val audioState: AudioPlaybackState = AudioPlaybackState()
)
