package com.sahabatmuslim.app.presentation.quran

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sahabatmuslim.app.domain.model.Ayah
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
                        onToggleBookmark = onToggleBookmark
                    )
                }

                else -> {
                    SurahListContent(
                        uiState = uiState,
                        onSearchQueryChange = onSearchQueryChange,
                        onOpenSurah = onOpenSurah,
                        onSetShowBookmarksOnly = onSetShowBookmarksOnly,
                        onToggleBookmark = onToggleBookmark
                    )
                }
            }
        }
    }
}

@Composable
private fun SurahListContent(
    uiState: QuranUiState,
    onSearchQueryChange: (String) -> Unit,
    onOpenSurah: (Surah) -> Unit,
    onSetShowBookmarksOnly: (Boolean) -> Unit,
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
                        AyahCard(
                            ayah = ayah,
                            showSurahHeader = true,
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
    onToggleBookmark: (Int, Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                }
            }
        }

        items(ayahs, key = { it.id }) { ayah ->
            AyahCard(
                ayah = ayah,
                showSurahHeader = false,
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
    onToggleBookmark: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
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
