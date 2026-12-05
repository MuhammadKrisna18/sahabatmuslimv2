package com.sahabatmuslim.app.presentation.prayer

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sahabatmuslim.app.domain.model.DailyPrayerSchedule
import com.sahabatmuslim.app.domain.model.PrayerTime
import com.sahabatmuslim.app.domain.model.PrayerType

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
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Jadwal Adzan",
                        fontWeight = FontWeight.Bold
                    )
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
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LocationHeaderCard(
                locationName = schedule.locationName,
                dateFormatted = schedule.dateFormatted,
                nextPrayer = schedule.nextPrayer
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

        items(schedule.prayers) { prayer ->
            val isNextPrayer = schedule.nextPrayer?.type == prayer.type
            val isAlarmEnabled = alarmPreferences[prayer.type] ?: (prayer.type != PrayerType.SUNRISE)
            PrayerTimeRow(
                prayer = prayer,
                isHighlighted = isNextPrayer,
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
    nextPrayer: PrayerTime?
) {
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
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = locationName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = dateFormatted,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
            if (nextPrayer != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Sholat Berikutnya",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = nextPrayer.type.displayName,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = nextPrayer.formattedTime,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun PrayerTimeRow(
    prayer: PrayerTime,
    isHighlighted: Boolean,
    showAlarmSwitch: Boolean,
    isAlarmEnabled: Boolean,
    onToggleAlarm: (Boolean) -> Unit
) {
    val containerColor = if (isHighlighted) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = prayer.type.displayName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = prayer.formattedTime,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (showAlarmSwitch) {
                    Switch(
                        checked = isAlarmEnabled,
                        onCheckedChange = onToggleAlarm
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
            modifier = Modifier.size(48.dp),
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
