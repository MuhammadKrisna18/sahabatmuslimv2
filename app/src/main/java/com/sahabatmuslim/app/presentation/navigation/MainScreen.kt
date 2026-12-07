package com.sahabatmuslim.app.presentation.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sahabatmuslim.app.domain.model.PrayerType
import com.sahabatmuslim.app.domain.model.Qori
import com.sahabatmuslim.app.domain.model.Surah
import com.sahabatmuslim.app.presentation.prayer.PrayerScheduleScreen
import com.sahabatmuslim.app.presentation.prayer.PrayerScheduleUiState
import com.sahabatmuslim.app.presentation.qibla.QiblaScreen
import com.sahabatmuslim.app.presentation.qibla.QiblaUiState
import com.sahabatmuslim.app.presentation.quran.QuranScreen
import com.sahabatmuslim.app.presentation.quran.QuranUiState
import com.sahabatmuslim.app.presentation.quran.SurahDetailScreen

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
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = MainTab.entries.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    MainTab.entries.forEach { tab ->
                        val isSelected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    painter = painterResource(id = tab.iconRes),
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())

        NavHost(
            navController = navController,
            startDestination = AppRoute.ADZAN,
            enterTransition = { fadeIn(animationSpec = tween(220)) },
            exitTransition = { fadeOut(animationSpec = tween(180)) }
        ) {
            composable(AppRoute.ADZAN) {
                PrayerScheduleScreen(
                    uiState = prayerUiState,
                    hasLocationPermission = hasLocationPermission,
                    onRequestLocationPermission = onRequestLocationPermission,
                    onRefreshLocation = onRefreshLocation,
                    onToggleAlarm = onToggleAlarm,
                    modifier = contentModifier
                )
            }

            composable(AppRoute.KIBLAT) {
                QiblaScreen(
                    uiState = qiblaUiState,
                    modifier = contentModifier
                )
            }

            composable(AppRoute.QURAN) {
                QuranScreen(
                    uiState = quranUiState,
                    onSearchQueryChange = onQuranSearchChange,
                    onOpenSurah = { surah ->
                        onOpenSurah(surah)
                        navController.navigate(AppRoute.surahDetail(surah.number))
                    },
                    onSetShowBookmarksOnly = onSetShowBookmarksOnly,
                    onToggleBookmark = onToggleAyahBookmark,
                    onSelectQori = onSelectQori,
                    onPlayAyah = onPlayAyah,
                    onTogglePlayPause = onTogglePlayPause,
                    onStopAudio = onStopAudio,
                    modifier = contentModifier
                )
            }

            composable(
                route = AppRoute.SURAH_DETAIL,
                arguments = listOf(navArgument("surahNumber") { type = NavType.IntType })
            ) { backStackEntry ->
                val surahNumber = backStackEntry.arguments?.getInt("surahNumber") ?: 1
                val surah = quranUiState.surahs.firstOrNull { it.number == surahNumber }
                    ?: quranUiState.selectedSurah

                LaunchedEffect(surahNumber, surah) {
                    if (surah != null && quranUiState.selectedSurah?.number != surahNumber) {
                        onOpenSurah(surah)
                    }
                }

                if (surah != null) {
                    SurahDetailScreen(
                        surah = surah,
                        ayahs = quranUiState.selectedSurahAyahs,
                        audioState = quranUiState.audioState,
                        onBack = {
                            onCloseSurah()
                            navController.popBackStack()
                        },
                        onSelectQori = onSelectQori,
                        onPlayFullSurah = { onPlayFullSurah(surah) },
                        onPlayAyah = { ayahNumber ->
                            onPlayAyah(surah.number, surah.name, ayahNumber, surah.ayahCount)
                        },
                        onToggleBookmark = onToggleAyahBookmark,
                        onTogglePlayPause = onTogglePlayPause,
                        onStopAudio = onStopAudio
                    )
                }
            }
        }
    }
}
