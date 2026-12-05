package com.sahabatmuslim.app.data.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import com.sahabatmuslim.app.domain.model.AudioPlaybackState
import com.sahabatmuslim.app.domain.model.Qori
import com.sahabatmuslim.app.domain.player.QuranAudioPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

class AndroidQuranAudioPlayer : QuranAudioPlayer {

    private val _playbackState = MutableStateFlow(AudioPlaybackState())
    override val playbackState: StateFlow<AudioPlaybackState> = _playbackState.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var currentTotalAyahs: Int = 0

    override fun selectQori(qori: Qori) {
        val current = _playbackState.value
        _playbackState.update { it.copy(selectedQori = qori, errorMessage = null) }

        val surahNumber = current.playingSurahNumber
        val surahName = current.playingSurahName
        if (surahNumber != null && surahName != null && (current.isPlaying || current.isLoading)) {
            val ayahNumber = current.playingAyahNumber ?: 1
            playAyah(surahNumber, surahName, ayahNumber, currentTotalAyahs.coerceAtLeast(ayahNumber))
        }
    }

    override fun playSurah(surahNumber: Int, surahName: String, totalAyahs: Int) {
        playAyah(
            surahNumber = surahNumber,
            surahName = surahName,
            ayahNumber = 1,
            totalAyahs = totalAyahs
        )
    }

    override fun playAyah(surahNumber: Int, surahName: String, ayahNumber: Int, totalAyahs: Int) {
        currentTotalAyahs = totalAyahs
        val qori = _playbackState.value.selectedQori
        val surahPadded = String.format(Locale.US, "%03d", surahNumber)
        val ayahPadded = String.format(Locale.US, "%03d", ayahNumber)
        val url = "https://cdn.equran.id/audio-partial/${qori.slug}/$surahPadded$ayahPadded.mp3"
        startStreaming(
            url = url,
            surahNumber = surahNumber,
            surahName = surahName,
            ayahNumber = ayahNumber
        )
    }

    override fun togglePlayPause() {
        val player = mediaPlayer ?: return
        if (player.isPlaying) {
            player.pause()
            _playbackState.update { it.copy(isPlaying = false) }
        } else {
            player.start()
            _playbackState.update { it.copy(isPlaying = true) }
        }
    }

    override fun stop() {
        currentTotalAyahs = 0
        releasePlayer()
        _playbackState.update {
            AudioPlaybackState(selectedQori = it.selectedQori)
        }
    }

    private fun startStreaming(
        url: String,
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int
    ) {
        releasePlayer()
        _playbackState.update {
            it.copy(
                isPlaying = false,
                isLoading = true,
                playingSurahNumber = surahNumber,
                playingSurahName = surahName,
                playingAyahNumber = ayahNumber,
                errorMessage = null
            )
        }

        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            setOnPreparedListener { mp ->
                mp.start()
                _playbackState.update {
                    it.copy(isLoading = false, isPlaying = true, errorMessage = null)
                }
            }
            setOnCompletionListener {
                if (ayahNumber < currentTotalAyahs) {
                    playAyah(
                        surahNumber = surahNumber,
                        surahName = surahName,
                        ayahNumber = ayahNumber + 1,
                        totalAyahs = currentTotalAyahs
                    )
                } else {
                    _playbackState.update {
                        it.copy(isPlaying = false, isLoading = false)
                    }
                }
            }
            setOnErrorListener { _, _, _ ->
                releasePlayer()
                _playbackState.update {
                    it.copy(
                        isPlaying = false,
                        isLoading = false,
                        errorMessage = "Gagal memutar audio. Periksa koneksi internet."
                    )
                }
                true
            }
        }

        mediaPlayer = player
        runCatching {
            player.setDataSource(url)
            player.prepareAsync()
        }.onFailure {
            releasePlayer()
            _playbackState.update {
                it.copy(
                    isPlaying = false,
                    isLoading = false,
                    errorMessage = "Gagal memuat audio Qori."
                )
            }
        }
    }

    private fun releasePlayer() {
        mediaPlayer?.run {
            runCatching {
                if (isPlaying) {
                    stop()
                }
            }
            release()
        }
        mediaPlayer = null
    }
}
