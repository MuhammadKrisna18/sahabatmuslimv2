package com.sahabatmuslim.app.domain.model

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val selectedQori: Qori = Qori.ALAFASY,
    val playingSurahNumber: Int? = null,
    val playingSurahName: String? = null,
    val playingAyahNumber: Int? = null,
    val errorMessage: String? = null
)
