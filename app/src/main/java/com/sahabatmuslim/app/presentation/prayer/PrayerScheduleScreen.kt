package com.sahabatmuslim.app.presentation.prayer

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sahabatmuslim.app.domain.model.DailyPrayerSchedule
import com.sahabatmuslim.app.domain.model.PrayerTime
import com.sahabatmuslim.app.domain.model.PrayerType
import com.sahabatmuslim.app.ui.theme.EmeraldDark
import com.sahabatmuslim.app.ui.theme.EmeraldPrimary
import com.sahabatmuslim.app.ui.theme.GoldAccent
import kotlinx.coroutines.delay
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerScheduleScreen(
    uiState: PrayerScheduleUiState,
    hasLocationPermission: Boolean,
    onRequestLocationPermission: () -> Unit,
    onRefreshLocation: () -> Unit,
    onToggleAlarm: (PrayerType, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Column {
                        Text(
                            text = "Sahabat Muslim",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Jadwal Sholat & Adzan",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (hasLocationPermission) {
                                onRefreshLocation()
                            } else {
                                onRequestLocationPermission()
                            }
                        },
                        enabled = !uiState.isLoadingLocation
                    ) {
                        if (uiState.isLoadingLocation) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Perbarui Lokasi"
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
                uiState.schedule != null -> {
                    PrayerScheduleContent(
                        schedule = uiState.schedule,
                        alarmPreferences = uiState.alarmPreferences,
                        errorMessage = uiState.errorMessage,
                        onToggleAlarm = onToggleAlarm
                    )
                }

                uiState.isLoadingLocation -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Mendeteksi lokasi Anda...")
                    }
                }

                else -> {
                    LocationRequiredContent(
                        hasLocationPermission = hasLocationPermission,
                        errorMessage = uiState.errorMessage,
                        onActionClick = {
                            if (hasLocationPermission) {
                                onRefreshLocation()
                            } else {
                                onRequestLocationPermission()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PrayerScheduleContent(
    schedule: DailyPrayerSchedule,
    alarmPreferences: Map<PrayerType, Boolean>,
    errorMessage: String?,
    onToggleAlarm: (PrayerType, Boolean) -> Unit
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LocationHeaderCard(
                locationName = schedule.locationName,
                dateFormatted = schedule.dateFormatted,
                hijriDateFormatted = rememberHijriDateString(),
                nextPrayer = schedule.nextPrayer,
                nowMillis = nowMillis
            )
        }

        if (errorMessage != null) {
            item {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        item {
            Text(
                text = "Waktu Sholat Hari Ini",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
            )
        }

        items(schedule.prayers) { prayer ->
            val isNextPrayer = schedule.nextPrayer?.type == prayer.type
            val isAlarmEnabled = alarmPreferences[prayer.type] ?: (prayer.type != PrayerType.SUNRISE)
            PrayerTimeRow(
                prayer = prayer,
                isHighlighted = isNextPrayer,
                hasPassed = prayer.timeInMillis < nowMillis && !isNextPrayer,
                showAlarmSwitch = prayer.type != PrayerType.SUNRISE,
                isAlarmEnabled = isAlarmEnabled,
                onToggleAlarm = { enabled -> onToggleAlarm(prayer.type, enabled) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun LocationHeaderCard(
    locationName: String,
    dateFormatted: String,
    hijriDateFormatted: String?,
    nextPrayer: PrayerTime?,
    nowMillis: Long
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(EmeraldPrimary, EmeraldDark)
                )
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val archColor = Color.White.copy(alpha = 0.07f)
            drawCircle(
                color = archColor,
                radius = size.height * 0.65f,
                center = Offset(size.width * 0.92f, size.height * 0.25f)
            )
            val domePath = Path().apply {
                moveTo(size.width * 0.65f, size.height)
                quadraticTo(
                    size.width * 0.82f,
                    size.height * 0.2f,
                    size.width,
                    size.height
                )
                close()
            }
            drawPath(path = domePath, color = archColor)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.16f),
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = locationName,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = dateFormatted,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
            if (hijriDateFormatted != null) {
                Text(
                    text = hijriDateFormatted,
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldAccent.copy(alpha = 0.95f),
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (nextPrayer != null) {
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "Sholat Berikutnya",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                        Text(
                            text = nextPrayer.type.displayName,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = nextPrayer.formattedTime,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "- ${formatCountdown(nextPrayer.timeInMillis - nowMillis)}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFFCEFC7)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerTimeRow(
    prayer: PrayerTime,
    isHighlighted: Boolean,
    hasPassed: Boolean,
    showAlarmSwitch: Boolean,
    isAlarmEnabled: Boolean,
    onToggleAlarm: (Boolean) -> Unit
) {
    val containerColor = when {
        isHighlighted -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val textAlpha = if (hasPassed) 0.55f else 1f

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isHighlighted) 3.dp else 1.dp
        ),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isHighlighted -> GoldAccent
                                hasPassed -> MaterialTheme.colorScheme.outline
                                else -> MaterialTheme.colorScheme.primary
                            }
                        )
                )
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = prayer.type.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = textAlpha)
                        )
                        if (isHighlighted) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "Berikutnya",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = prayer.formattedTime,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = textAlpha)
                )
                if (showAlarmSwitch) {
                    Switch(
                        checked = isAlarmEnabled,
                        onCheckedChange = onToggleAlarm,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationRequiredContent(
    hasLocationPermission: Boolean,
    errorMessage: String?,
    onActionClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = if (hasLocationPermission) {
                "Lokasi belum terdeteksi"
            } else {
                "Izin lokasi diperlukan untuk jadwal sholat akurat"
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onActionClick) {
            Text(
                text = if (hasLocationPermission) "Deteksi Lokasi" else "Izinkan Lokasi"
            )
        }
    }
}

private fun formatCountdown(remainingMillis: Long): String {
    val safeSeconds = (remainingMillis / 1000L).coerceAtLeast(0L)
    val hours = safeSeconds / 3600L
    val minutes = (safeSeconds % 3600L) / 60L
    val seconds = safeSeconds % 60L
    return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
}

@Composable
private fun rememberHijriDateString(): String? {
    return remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val hijrah = HijrahDate.now()
            val day = hijrah.get(ChronoField.DAY_OF_MONTH)
            val month = hijrah.get(ChronoField.MONTH_OF_YEAR)
            val year = hijrah.get(ChronoField.YEAR)
            val monthNames = listOf(
                "Muharram", "Safar", "Rabiul Awal", "Rabiul Akhir",
                "Jumadil Awal", "Jumadil Akhir", "Rajab", "Sya'ban",
                "Ramadhan", "Syawal", "Dzulqa'dah", "Dzulhijjah"
            )
            val monthName = monthNames.getOrElse(month - 1) { "" }
            "$day $monthName $year H"
        } else {
            null
        }
    }
}
