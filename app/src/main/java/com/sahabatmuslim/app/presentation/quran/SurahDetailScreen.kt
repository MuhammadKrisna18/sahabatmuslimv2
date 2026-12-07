package com.sahabatmuslim.app.presentation.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sahabatmuslim.app.R
import com.sahabatmuslim.app.domain.model.AudioPlaybackState
import com.sahabatmuslim.app.domain.model.Ayah
import com.sahabatmuslim.app.domain.model.Qori
import com.sahabatmuslim.app.domain.model.Surah
import com.sahabatmuslim.app.ui.theme.EmeraldDark
import com.sahabatmuslim.app.ui.theme.EmeraldPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahDetailScreen(
    surah: Surah,
    ayahs: List<Ayah>,
    audioState: AudioPlaybackState,
    onBack: () -> Unit,
    onSelectQori: (Qori) -> Unit,
    onPlayFullSurah: () -> Unit,
    onPlayAyah: (Int) -> Unit,
    onToggleBookmark: (Int, Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onStopAudio: () -> Unit
) {
    val listState = rememberLazyListState()
    val hasBasmalahHeader = surah.number != 9
    val headerItemCount = if (hasBasmalahHeader) 3 else 2

    LaunchedEffect(audioState.playingSurahNumber, audioState.playingAyahNumber, ayahs.size) {
        if (audioState.playingSurahNumber == surah.number && audioState.playingAyahNumber != null) {
            val ayahIndex = ayahs.indexOfFirst { it.ayahNumber == audioState.playingAyahNumber }
            if (ayahIndex >= 0) {
                listState.animateScrollToItem(index = ayahIndex + headerItemCount)
            }
        }
    }

    val isFullSurahPlaying = audioState.playingSurahNumber == surah.number && audioState.isPlaying
    val isFullSurahLoading = audioState.playingSurahNumber == surah.number && audioState.isLoading

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Column {
                        Text(
                            text = surah.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${surah.translationName} • ${surah.ayahCount} Ayat",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (audioState.playingSurahNumber != null || audioState.errorMessage != null) {
                FloatingMiniAudioPlayerBar(
                    audioState = audioState,
                    onTogglePlayPause = onTogglePlayPause,
                    onStop = onStopAudio
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                QoriSelectorRow(
                    selectedQori = audioState.selectedQori,
                    onSelectQori = onSelectQori
                )
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(EmeraldPrimary, EmeraldDark)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = surah.arabicName,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${surah.translationName} • ${surah.revelationType} • ${surah.ayahCount} Ayat",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onPlayFullSurah,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = EmeraldDark
                            )
                        ) {
                            if (isFullSurahLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = EmeraldDark
                                )
                            } else if (isFullSurahPlaying) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_pause),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isFullSurahPlaying) "Jeda Full Surat" else "Putar Full Surat",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (hasBasmalahHeader) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Text(
                            text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 24.sp),
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            items(ayahs, key = { it.id }) { ayah ->
                val isPlayingAyah = audioState.playingSurahNumber == surah.number &&
                    audioState.playingAyahNumber == ayah.ayahNumber &&
                    audioState.isPlaying
                val isLoadingAyah = audioState.playingSurahNumber == surah.number &&
                    audioState.playingAyahNumber == ayah.ayahNumber &&
                    audioState.isLoading
                AyahCard(
                    ayah = ayah,
                    showSurahHeader = false,
                    isPlaying = isPlayingAyah,
                    isLoading = isLoadingAyah,
                    onPlayClick = { onPlayAyah(ayah.ayahNumber) },
                    onToggleBookmark = {
                        onToggleBookmark(ayah.surahNumber, ayah.ayahNumber)
                    }
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
