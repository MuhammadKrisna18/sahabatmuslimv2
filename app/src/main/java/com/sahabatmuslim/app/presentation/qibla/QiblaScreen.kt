package com.sahabatmuslim.app.presentation.qibla

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sahabatmuslim.app.ui.theme.GoldAccent
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaScreen(
    uiState: QiblaUiState,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val isFacingQibla = uiState.qiblaDirection?.isFacingQibla == true
    var wasFacingQibla by remember { mutableStateOf(false) }

    LaunchedEffect(isFacingQibla) {
        if (isFacingQibla && !wasFacingQibla) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasFacingQibla = isFacingQibla
    }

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
                            text = "Arah Kiblat",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = uiState.locationName ?: "Menunggu lokasi GPS",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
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
                    val facingColor = Color(0xFF0B875B)
                    val outlineColor = MaterialTheme.colorScheme.outlineVariant
                    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
                    val surfaceColor = MaterialTheme.colorScheme.surface
                    val activeNeedleColor by animateColorAsState(
                        targetValue = if (direction.isFacingQibla) facingColor else primaryColor,
                        animationSpec = tween(durationMillis = 250),
                        label = "NeedleColor"
                    )

                    Box(
                        modifier = Modifier.size(290.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val outerRadius = size.minDimension / 2f - 10.dp.toPx()

                            drawCircle(
                                color = surfaceColor,
                                radius = outerRadius
                            )
                            drawCircle(
                                color = if (direction.isFacingQibla) facingColor else outlineColor,
                                radius = outerRadius,
                                style = Stroke(width = if (direction.isFacingQibla) 5.dp.toPx() else 2.5.dp.toPx())
                            )

                            rotate(degrees = animatedDial) {
                                for (i in 0 until 72) {
                                    val angleDeg = i * 5f
                                    val isMajor = i % 18 == 0
                                    val isMedium = i % 6 == 0
                                    val tickLength = when {
                                        isMajor -> 14.dp.toPx()
                                        isMedium -> 9.dp.toPx()
                                        else -> 5.dp.toPx()
                                    }
                                    rotate(degrees = angleDeg) {
                                        drawLine(
                                            color = if (i == 0) Color(0xFFD32F2F) else outlineColor,
                                            start = Offset(center.x, center.y - outerRadius),
                                            end = Offset(center.x, center.y - outerRadius + tickLength),
                                            strokeWidth = if (isMajor) 3.dp.toPx() else 1.5.dp.toPx()
                                        )
                                    }
                                }

                                val labelRadius = outerRadius - 28.dp.toPx()
                                val cardinals = listOf(
                                    "U" to 0f,
                                    "T" to 90f,
                                    "S" to 180f,
                                    "B" to 270f
                                )
                                cardinals.forEach { (label, deg) ->
                                    val rad = Math.toRadians((deg - 90.0))
                                    val x = center.x + labelRadius * cos(rad).toFloat()
                                    val y = center.y + labelRadius * sin(rad).toFloat() + 6.dp.toPx()
                                    val paint = Paint().apply {
                                        isAntiAlias = true
                                        textAlign = Paint.Align.CENTER
                                        textSize = 15.dp.toPx()
                                        typeface = Typeface.DEFAULT_BOLD
                                        color = if (label == "U") Color(0xFFD32F2F).toArgb() else onSurfaceColor.toArgb()
                                    }
                                    drawContext.canvas.nativeCanvas.drawText(label, x, y, paint)
                                }
                            }

                            rotate(degrees = animatedNeedle) {
                                val tipY = center.y - outerRadius + 46.dp.toPx()
                                val pointerPath = Path().apply {
                                    moveTo(center.x, tipY)
                                    lineTo(center.x - 13.dp.toPx(), center.y + 16.dp.toPx())
                                    lineTo(center.x, center.y + 4.dp.toPx())
                                    lineTo(center.x + 13.dp.toPx(), center.y + 16.dp.toPx())
                                    close()
                                }
                                drawPath(
                                    path = pointerPath,
                                    color = activeNeedleColor
                                )

                                val kaabaSize = 20.dp.toPx()
                                val kaabaTopLeft = Offset(
                                    x = center.x - kaabaSize / 2f,
                                    y = tipY - kaabaSize - 6.dp.toPx()
                                )
                                drawRect(
                                    color = Color(0xFF1A1A1A),
                                    topLeft = kaabaTopLeft,
                                    size = Size(kaabaSize, kaabaSize)
                                )
                                drawRect(
                                    color = GoldAccent,
                                    topLeft = Offset(kaabaTopLeft.x, kaabaTopLeft.y + kaabaSize * 0.28f),
                                    size = Size(kaabaSize, kaabaSize * 0.16f)
                                )
                            }

                            drawCircle(
                                color = GoldAccent,
                                radius = 7.dp.toPx(),
                                center = center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    val cardContainer = if (direction.isFacingQibla) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                    val cardContent = if (direction.isFacingQibla) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        colors = CardDefaults.cardColors(containerColor = cardContainer)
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
                                    "Arah Kiblat ${direction.qiblaBearingDegrees.roundToInt()}°"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = cardContent
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (direction.isFacingQibla) {
                                    "Posisi HP sudah tepat mengarah ke Ka'bah"
                                } else {
                                    "Putar HP hingga ikon Ka'bah sejajar ke atas"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = cardContent.copy(alpha = 0.8f)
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
