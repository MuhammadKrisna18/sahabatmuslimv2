package com.sahabatmuslim.app.presentation.quran

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranScreen(
    uiState: QuranUiState,
    onSearchQueryChange: (String) -> Unit,
    onOpenSurah: (Surah) -> Unit,
    onCloseSurah: () -> Unit,
    onSetShowBookmarksOnly: (Boolean) -> Unit,
    onToggleBookmark: (Int, Int) -> Unit,
    onSelectQori: (Qori) -> Unit,
    onPlayFullSurah: (Surah) -> Unit,
    onPlayAyah: (Int, String, Int, Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onStopAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedSurah = uiState.selectedSurah
    BackHandler(enabled = selectedSurah != null) {
        onCloseSurah()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = selectedSurah?.name ?: "Al-Qur'an",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (selectedSurah != null) {
                        IconButton(onClick = onCloseSurah) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Kembali"
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            val audio = uiState.audioState
            if (audio.playingSurahNumber != null || audio.errorMessage != null) {
                MiniAudioPlayerBar(
                    audioState = audio,
                    onTogglePlayPause = onTogglePlayPause,
                    onStop = onStopAudio
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            when {
                uiState.isInitializing -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Menyiapkan Al-Qur'an offline...")
                    }
                }

                selectedSurah != null -> {
                    SurahDetailContent(
                        surah = selectedSurah,
                        ayahs = uiState.selectedSurahAyahs,
                        audioState = uiState.audioState,
                        onSelectQori = onSelectQori,
                        onPlayFullSurah = { onPlayFullSurah(selectedSurah) },
                        onPlayAyah = { ayahNumber ->
                            onPlayAyah(
                                selectedSurah.number,
                                selectedSurah.name,
                                ayahNumber,
                                selectedSurah.ayahCount
                            )
                        },
                        onToggleBookmark = onToggleBookmark
                    )
                }

                else -> {
                    SurahListContent(
                        uiState = uiState,
                        onSearchQueryChange = onSearchQueryChange,
                        onOpenSurah = onOpenSurah,
                        onSetShowBookmarksOnly = onSetShowBookmarksOnly,
                        onSelectQori = onSelectQori,
                        onPlayAyah = onPlayAyah,
                        onToggleBookmark = onToggleBookmark
                    )
                }
            }
        }
    }
}

@Composable
private fun QoriSelectorRow(
    selectedQori: Qori,
    onSelectQori: (Qori) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Qori.entries.forEach { qori ->
            FilterChip(
                selected = selectedQori == qori,
                onClick = { onSelectQori(qori) },
                label = { Text(text = qori.displayName) }
            )
        }
    }
}

@Composable
private fun SurahListContent(
    uiState: QuranUiState,
    onSearchQueryChange: (String) -> Unit,
    onOpenSurah: (Surah) -> Unit,
    onSetShowBookmarksOnly: (Boolean) -> Unit,
    onSelectQori: (Qori) -> Unit,
    onPlayAyah: (Int, String, Int, Int) -> Unit,
    onToggleBookmark: (Int, Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(text = "Cari surat...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        QoriSelectorRow(
            selectedQori = uiState.audioState.selectedQori,
            onSelectQori = onSelectQori
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !uiState.showBookmarksOnly,
                onClick = { onSetShowBookmarksOnly(false) },
                label = { Text(text = "114 Surat") }
            )
            FilterChip(
                selected = uiState.showBookmarksOnly,
                onClick = { onSetShowBookmarksOnly(true) },
                label = { Text(text = "Bookmark (${uiState.bookmarkedAyahs.size})") }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (uiState.showBookmarksOnly) {
            if (uiState.bookmarkedAyahs.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada ayat yang di-bookmark",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.bookmarkedAyahs, key = { it.id }) { ayah ->
                        val isPlayingAyah = uiState.audioState.playingSurahNumber == ayah.surahNumber &&
                            uiState.audioState.playingAyahNumber == ayah.ayahNumber &&
                            uiState.audioState.isPlaying
                        val isLoadingAyah = uiState.audioState.playingSurahNumber == ayah.surahNumber &&
                            uiState.audioState.playingAyahNumber == ayah.ayahNumber &&
                            uiState.audioState.isLoading
                        AyahCard(
                            ayah = ayah,
                            showSurahHeader = true,
                            isPlaying = isPlayingAyah,
                            isLoading = isLoadingAyah,
                            onPlayClick = {
                                onPlayAyah(
                                    ayah.surahNumber,
                                    "QS. ${ayah.surahNumber}",
                                    ayah.ayahNumber,
                                    ayah.ayahNumber
                                )
                            },
                            onToggleBookmark = {
                                onToggleBookmark(ayah.surahNumber, ayah.ayahNumber)
                            }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.surahs, key = { it.number }) { surah ->
                    SurahItemCard(
                        surah = surah,
                        onClick = { onOpenSurah(surah) }
                    )
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun SurahItemCard(
    surah: Surah,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${surah.number}. ${surah.name}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${surah.translationName} • ${surah.revelationType} • ${surah.ayahCount} Ayat",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = surah.arabicName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun SurahDetailContent(
    surah: Surah,
    ayahs: List<Ayah>,
    audioState: AudioPlaybackState,
    onSelectQori: (Qori) -> Unit,
    onPlayFullSurah: () -> Unit,
    onPlayAyah: (Int) -> Unit,
    onToggleBookmark: (Int, Int) -> Unit
) {
    val isFullSurahPlaying = audioState.playingSurahNumber == surah.number &&
        audioState.isPlaying
    val isFullSurahLoading = audioState.playingSurahNumber == surah.number &&
        audioState.isLoading
    val listState = rememberLazyListState()

    LaunchedEffect(audioState.playingSurahNumber, audioState.playingAyahNumber, ayahs.size) {
        if (audioState.playingSurahNumber == surah.number && audioState.playingAyahNumber != null) {
            val ayahIndex = ayahs.indexOfFirst { it.ayahNumber == audioState.playingAyahNumber }
            if (ayahIndex >= 0) {
                listState.animateScrollToItem(index = ayahIndex + 2)
            }
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            QoriSelectorRow(
                selectedQori = audioState.selectedQori,
                onSelectQori = onSelectQori
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = surah.arabicName,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "${surah.translationName} • ${surah.revelationType} • ${surah.ayahCount} Ayat",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onPlayFullSurah,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        if (isFullSurahLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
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
                            text = if (isFullSurahPlaying) "Jeda Full Surat" else "Putar Full Surat"
                        )
                    }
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

@Composable
private fun AyahCard(
    ayah: Ayah,
    showSurahHeader: Boolean,
    isPlaying: Boolean,
    isLoading: Boolean,
    onPlayClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val targetColor = if (isPlaying || isLoading) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    }
    val containerColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(durationMillis = 300),
        label = "AyahCardColor"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (showSurahHeader) {
                        "QS. ${ayah.surahNumber}:${ayah.ayahNumber}"
                    } else {
                        "Ayat ${ayah.ayahNumber}"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPlayClick) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else if (isPlaying) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_pause),
                                contentDescription = "Jeda Ayat",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Putar Ayat",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (ayah.isBookmarked) {
                                Icons.Default.Favorite
                            } else {
                                Icons.Default.FavoriteBorder
                            },
                            contentDescription = "Bookmark Ayat",
                            tint = if (ayah.isBookmarked) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = ayah.arabicText,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.headlineSmall.copy(
                    lineHeight = 38.sp
                ),
                textAlign = TextAlign.End
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = ayah.indonesianTranslation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MiniAudioPlayerBar(
    audioState: AudioPlaybackState,
    onTogglePlayPause: () -> Unit,
    onStop: () -> Unit
) {
    Surface(
        tonalElevation = 4.dp,
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (audioState.errorMessage != null) {
                    Text(
                        text = audioState.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    val targetLabel = if (audioState.playingAyahNumber != null) {
                        "${audioState.playingSurahName} • Ayat ${audioState.playingAyahNumber}"
                    } else {
                        "${audioState.playingSurahName} • Full Surat"
                    }
                    Text(
                        text = targetLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = audioState.selectedQori.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (audioState.playingSurahNumber != null) {
                    IconButton(onClick = onTogglePlayPause) {
                        if (audioState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else if (audioState.isPlaying) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_pause),
                                contentDescription = "Jeda",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Putar",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
                IconButton(onClick = onStop) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup Pemutar",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}
