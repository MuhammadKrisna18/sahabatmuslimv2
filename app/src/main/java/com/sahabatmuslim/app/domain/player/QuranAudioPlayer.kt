package com.sahabatmuslim.app.domain.player

import com.sahabatmuslim.app.domain.model.AudioPlaybackState
import com.sahabatmuslim.app.domain.model.Qori
import kotlinx.coroutines.flow.StateFlow

interface QuranAudioPlayer {
    val playbackState: StateFlow<AudioPlaybackState>
    fun selectQori(qori: Qori)
    fun playSurah(surahNumber: Int, surahName: String, totalAyahs: Int)
    fun playAyah(surahNumber: Int, surahName: String, ayahNumber: Int, totalAyahs: Int)
    fun togglePlayPause()
    fun stop()
}
