package com.sahabatmuslim.app.domain.model

data class QiblaDirection(
    val qiblaBearingDegrees: Float,
    val deviceAzimuthDegrees: Float,
    val needleRotationDegrees: Float,
    val isFacingQibla: Boolean
)
