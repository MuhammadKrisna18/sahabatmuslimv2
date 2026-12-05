package com.sahabatmuslim.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sahabatmuslim.app.presentation.navigation.MainScreen
import com.sahabatmuslim.app.presentation.prayer.PrayerScheduleViewModel
import com.sahabatmuslim.app.presentation.qibla.QiblaViewModel
import com.sahabatmuslim.app.presentation.quran.QuranViewModel
import com.sahabatmuslim.app.presentation.splash.SplashScreen
import com.sahabatmuslim.app.ui.theme.SahabatMuslimTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as SahabatMuslimApp).appContainer

        setContent {
            SahabatMuslimTheme {
                var showSplash by rememberSaveable { mutableStateOf(true) }

                Crossfade(
                    targetState = showSplash,
                    label = "RootTransition"
                ) { isSplashVisible ->
                    if (isSplashVisible) {
                        SplashScreen(
                            onFinished = { showSplash = false }
                        )
                    } else {
                        val viewModel: PrayerScheduleViewModel = viewModel(
                            factory = PrayerScheduleViewModel.factory(appContainer)
                        )
                        val qiblaViewModel: QiblaViewModel = viewModel(
                            factory = QiblaViewModel.factory(appContainer)
                        )
                        val quranViewModel: QuranViewModel = viewModel(
                            factory = QuranViewModel.factory(appContainer)
                        )
                        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                        val qiblaUiState by qiblaViewModel.uiState.collectAsStateWithLifecycle()
                        val quranUiState by quranViewModel.uiState.collectAsStateWithLifecycle()
                        var hasPermission by remember { mutableStateOf(hasLocationPermission()) }

                        val permissionLauncher = rememberLauncherForActivityResult(
                            contract = ActivityResultContracts.RequestMultiplePermissions()
                        ) { permissions ->
                            val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                            hasPermission = granted
                            if (granted) {
                                viewModel.refreshLocation()
                            }
                        }

                        LaunchedEffect(Unit) {
                            val missingPermissions = buildRequiredPermissions()
                            if (missingPermissions.isNotEmpty()) {
                                permissionLauncher.launch(missingPermissions.toTypedArray())
                            } else if (uiState.location == null) {
                                viewModel.refreshLocation()
                            }
                        }

                        MainScreen(
                            prayerUiState = uiState,
                            qiblaUiState = qiblaUiState,
                            quranUiState = quranUiState,
                            hasLocationPermission = hasPermission,
                            onRequestLocationPermission = {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            },
                            onRefreshLocation = {
                                viewModel.refreshLocation()
                            },
                            onToggleAlarm = { prayerType, enabled ->
                                viewModel.toggleAlarm(prayerType, enabled)
                            },
                            onQuranSearchChange = { query ->
                                quranViewModel.onSearchQueryChanged(query)
                            },
                            onOpenSurah = { surah ->
                                quranViewModel.openSurah(surah)
                            },
                            onCloseSurah = {
                                quranViewModel.closeSurah()
                            },
                            onSetShowBookmarksOnly = { showBookmarksOnly ->
                                quranViewModel.setShowBookmarksOnly(showBookmarksOnly)
                            },
                            onToggleAyahBookmark = { surahNumber, ayahNumber ->
                                quranViewModel.toggleBookmark(surahNumber, ayahNumber)
                            },
                            onSelectQori = { qori ->
                                quranViewModel.selectQori(qori)
                            },
                            onPlayFullSurah = { surah ->
                                quranViewModel.playFullSurah(surah)
                            },
                            onPlayAyah = { surahNumber, surahName, ayahNumber, totalAyahs ->
                                quranViewModel.playAyah(surahNumber, surahName, ayahNumber, totalAyahs)
                            },
                            onTogglePlayPause = {
                                quranViewModel.togglePlayPause()
                            },
                            onStopAudio = {
                                quranViewModel.stopAudio()
                            }
                        )
                    }
                }
            }
        }
    }

    private fun buildRequiredPermissions(): List<String> {
        val permissions = mutableListOf<String>()
        if (!hasLocationPermission()) {
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
            permissions.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasNotification = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!hasNotification) {
                permissions.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        return permissions
    }

    private fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }
}
