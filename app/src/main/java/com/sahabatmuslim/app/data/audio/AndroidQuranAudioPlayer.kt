package com.sahabatmuslim.app.data.audio

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.sahabatmuslim.app.domain.model.AudioPlaybackState
import com.sahabatmuslim.app.domain.model.Qori
import com.sahabatmuslim.app.domain.player.QuranAudioPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

class AndroidQuranAudioPlayer(
    private val context: Context
) : QuranAudioPlayer {

    private val _playbackState = MutableStateFlow(AudioPlaybackState())
    override val playbackState: StateFlow<AudioPlaybackState> = _playbackState.asStateFlow()

    private var exoPlayer: ExoPlayer? = null
    private var currentTotalAyahs: Int = 0
    private var currentPlaylistQori: Qori? = null

    override fun selectQori(qori: Qori) {
        val current = _playbackState.value
        _playbackState.update { it.copy(selectedQori = qori, errorMessage = null) }

        val surahNumber = current.playingSurahNumber
        val surahName = current.playingSurahName
        if (surahNumber != null && surahName != null && (current.isPlaying || current.isLoading)) {
            val ayahNumber = current.playingAyahNumber ?: 1
            playAyah(
                surahNumber = surahNumber,
                surahName = surahName,
                ayahNumber = ayahNumber,
                totalAyahs = currentTotalAyahs.coerceAtLeast(ayahNumber)
            )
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
        val current = _playbackState.value
        val qori = current.selectedQori
        val player = getOrCreatePlayer()
        val isSamePlaylist = current.playingSurahNumber == surahNumber &&
            currentTotalAyahs == totalAyahs &&
            currentPlaylistQori == qori &&
            player.mediaItemCount == totalAyahs

        currentTotalAyahs = totalAyahs
        currentPlaylistQori = qori

        _playbackState.update {
            it.copy(
                isLoading = true,
                playingSurahNumber = surahNumber,
                playingSurahName = surahName,
                playingAyahNumber = ayahNumber,
                errorMessage = null
            )
        }

        if (isSamePlaylist) {
            player.seekTo((ayahNumber - 1).coerceAtLeast(0), 0L)
            player.playWhenReady = true
            return
        }

        val surahPadded = String.format(Locale.US, "%03d", surahNumber)
        val mediaItems = (1..totalAyahs).map { ayah ->
            val ayahPadded = String.format(Locale.US, "%03d", ayah)
            val url = "https://cdn.equran.id/audio-partial/${qori.slug}/$surahPadded$ayahPadded.mp3"
            MediaItem.Builder()
                .setMediaId(ayah.toString())
                .setUri(url)
                .build()
        }

        player.setMediaItems(mediaItems, (ayahNumber - 1).coerceAtLeast(0), 0L)
        player.prepare()
        player.playWhenReady = true
    }

    override fun togglePlayPause() {
        val player = exoPlayer ?: return
        if (player.isPlaying) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_ENDED) {
                player.seekTo(0, 0L)
            }
            player.play()
        }
    }

    override fun stop() {
        currentTotalAyahs = 0
        currentPlaylistQori = null
        exoPlayer?.run {
            stop()
            clearMediaItems()
            release()
        }
        exoPlayer = null
        _playbackState.update {
            AudioPlaybackState(selectedQori = it.selectedQori)
        }
    }

    private fun getOrCreatePlayer(): ExoPlayer {
        val existing = exoPlayer
        if (existing != null) return existing

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val created = ExoPlayer.Builder(context)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()

        created.addListener(object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val ayahNumber = mediaItem?.mediaId?.toIntOrNull() ?: return
                _playbackState.update {
                    it.copy(playingAyahNumber = ayahNumber, errorMessage = null)
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_BUFFERING -> {
                        _playbackState.update { it.copy(isLoading = true) }
                    }
                    Player.STATE_READY -> {
                        _playbackState.update { it.copy(isLoading = false) }
                    }
                    Player.STATE_ENDED -> {
                        _playbackState.update { it.copy(isLoading = false, isPlaying = false) }
                    }
                    Player.STATE_IDLE -> Unit
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _playbackState.update { it.copy(isPlaying = isPlaying) }
            }

            override fun onPlayerError(error: PlaybackException) {
                _playbackState.update {
                    it.copy(
                        isLoading = false,
                        isPlaying = false,
                        errorMessage = "Gagal memutar audio. Periksa koneksi internet."
                    )
                }
            }
        })

        exoPlayer = created
        return created
    }
}
