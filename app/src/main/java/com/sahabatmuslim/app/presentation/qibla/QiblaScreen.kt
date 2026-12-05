package com.sahabatmuslim.app.presentation.qibla

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaScreen(
    uiState: QiblaUiState,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Arah Kiblat",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when {
                !uiState.hasCompassSensor -> {
                    Text(
                        text = "Perangkat tidak memiliki sensor kompas",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                uiState.qiblaDirection == null -> {
                    Text(
                        text = "Deteksi lokasi terlebih dahulu di tab Adzan",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                else -> {
                    val direction = uiState.qiblaDirection
                    val needleTarget = rememberContinuousAngle(direction.needleRotationDegrees)
                    val dialTarget = rememberContinuousAngle(-direction.deviceAzimuthDegrees)

                    val animatedNeedle by animateFloatAsState(
                        targetValue = needleTarget,
                        animationSpec = tween(durationMillis = 120),
                        label = "NeedleRotation"
                    )
                    val animatedDial by animateFloatAsState(
                        targetValue = dialTarget,
                        animationSpec = tween(durationMillis = 120),
                        label = "DialRotation"
                    )

                    val primaryColor = MaterialTheme.colorScheme.primary
                    val facingColor = Color(0xFF00875A)
                    val outlineColor = MaterialTheme.colorScheme.outlineVariant
                    val activeNeedleColor = if (direction.isFacingQibla) facingColor else primaryColor

                    Box(
                        modifier = Modifier.size(260.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val radius = size.minDimension / 2f - 12.dp.toPx()

                            drawCircle(
                                color = if (direction.isFacingQibla) facingColor else outlineColor,
                                radius = radius,
                                style = Stroke(width = if (direction.isFacingQibla) 6.dp.toPx() else 3.dp.toPx())
                            )

                            rotate(degrees = animatedDial) {
                                for (i in 0 until 36) {
                                    val angleDeg = i * 10f
                                    val isCardinal = i % 9 == 0
                                    val tickLength = if (isCardinal) 16.dp.toPx() else 8.dp.toPx()
                                    rotate(degrees = angleDeg) {
                                        drawLine(
                                            color = if (i == 0) Color(0xFFD32F2F) else outlineColor,
                                            start = Offset(center.x, center.y - radius),
                                            end = Offset(center.x, center.y - radius + tickLength),
                                            strokeWidth = if (isCardinal) 4.dp.toPx() else 2.dp.toPx()
                                        )
                                    }
                                }
                            }

                            rotate(degrees = animatedNeedle) {
                                val pointerPath = Path().apply {
                                    moveTo(center.x, center.y - radius + 24.dp.toPx())
                                    lineTo(center.x - 14.dp.toPx(), center.y + 16.dp.toPx())
                                    lineTo(center.x, center.y + 4.dp.toPx())
                                    lineTo(center.x + 14.dp.toPx(), center.y + 16.dp.toPx())
                                    close()
                                }
                                drawPath(
                                    path = pointerPath,
                                    color = activeNeedleColor
                                )
                            }

                            drawCircle(
                                color = activeNeedleColor,
                                radius = 7.dp.toPx(),
                                center = center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    val containerColor = if (direction.isFacingQibla) {
                        Color(0xFFD1FADF)
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    }
                    val contentColor = if (direction.isFacingQibla) {
                        Color(0xFF054F31)
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = containerColor)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (direction.isFacingQibla) {
                                    "Menghadap Kiblat"
                                } else {
                                    "Arah Kiblat: ${direction.qiblaBearingDegrees.roundToInt()}°"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = contentColor
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = uiState.locationName ?: "Lokasi terdeteksi",
                                style = MaterialTheme.typography.bodyMedium,
                                color = contentColor.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (direction.isFacingQibla) {
                                    "Posisi HP sudah tepat mengarah ke Ka'bah"
                                } else {
                                    "Putar HP hingga panah sejajar ke atas"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = contentColor.copy(alpha = 0.75f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberContinuousAngle(targetDegrees: Float): Float {
    var currentAngle by remember { mutableFloatStateOf(targetDegrees) }
    var delta = (targetDegrees - currentAngle) % 360f
    if (delta > 180f) delta -= 360f
    if (delta < -180f) delta += 360f
    currentAngle += delta
    return currentAngle
}
