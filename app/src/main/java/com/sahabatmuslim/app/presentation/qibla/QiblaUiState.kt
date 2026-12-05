package com.sahabatmuslim.app.presentation.qibla

import com.sahabatmuslim.app.domain.model.QiblaDirection

data class QiblaUiState(
    val locationName: String? = null,
    val qiblaDirection: QiblaDirection? = null,
    val hasCompassSensor: Boolean = true
)
