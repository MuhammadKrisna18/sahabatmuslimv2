package com.sahabatmuslim.app.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.sahabatmuslim.app.domain.model.PrayerType
import com.sahabatmuslim.app.domain.model.Qori
import com.sahabatmuslim.app.domain.model.Surah
import com.sahabatmuslim.app.presentation.prayer.PrayerScheduleScreen
import com.sahabatmuslim.app.presentation.prayer.PrayerScheduleUiState
import com.sahabatmuslim.app.presentation.qibla.QiblaScreen
import com.sahabatmuslim.app.presentation.qibla.QiblaUiState
import com.sahabatmuslim.app.presentation.quran.QuranScreen
import com.sahabatmuslim.app.presentation.quran.QuranUiState

@Composable
fun MainScreen(
    prayerUiState: PrayerScheduleUiState,
    qiblaUiState: QiblaUiState,
    quranUiState: QuranUiState,
    hasLocationPermission: Boolean,
    onRequestLocationPermission: () -> Unit,
    onRefreshLocation: () -> Unit,
    onToggleAlarm: (PrayerType, Boolean) -> Unit,
    onQuranSearchChange: (String) -> Unit,
    onOpenSurah: (Surah) -> Unit,
    onCloseSurah: () -> Unit,
    onSetShowBookmarksOnly: (Boolean) -> Unit,
    onToggleAyahBookmark: (Int, Int) -> Unit,
    onSelectQori: (Qori) -> Unit,
    onPlayFullSurah: (Surah) -> Unit,
    onPlayAyah: (Int, String, Int, Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onStopAudio: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.ADZAN) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                MainTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {
                            Icon(
                                painter = painterResource(id = tab.iconRes),
                                contentDescription = tab.label
                            )
                        },
                        label = { Text(text = tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())

        when (selectedTab) {
            MainTab.ADZAN -> PrayerScheduleScreen(
                uiState = prayerUiState,
                hasLocationPermission = hasLocationPermission,
                onRequestLocationPermission = onRequestLocationPermission,
                onRefreshLocation = onRefreshLocation,
                onToggleAlarm = onToggleAlarm,
                modifier = contentModifier
            )

            MainTab.KIBLAT -> QiblaScreen(
                uiState = qiblaUiState,
                modifier = contentModifier
            )

            MainTab.QURAN -> QuranScreen(
                uiState = quranUiState,
                onSearchQueryChange = onQuranSearchChange,
                onOpenSurah = onOpenSurah,
                onCloseSurah = onCloseSurah,
                onSetShowBookmarksOnly = onSetShowBookmarksOnly,
                onToggleBookmark = onToggleAyahBookmark,
                onSelectQori = onSelectQori,
                onPlayFullSurah = onPlayFullSurah,
                onPlayAyah = onPlayAyah,
                onTogglePlayPause = onTogglePlayPause,
                onStopAudio = onStopAudio,
                modifier = contentModifier
            )
        }
    }
}
