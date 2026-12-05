package com.sahabatmuslim.app.domain.usecase

import com.sahabatmuslim.app.domain.model.QiblaDirection
import com.sahabatmuslim.app.domain.repository.CompassRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlin.math.abs

class ObserveQiblaDirectionUseCase(
    private val observeSavedLocationUseCase: ObserveSavedLocationUseCase,
    private val compassRepository: CompassRepository,
    private val calculateQiblaBearingUseCase: CalculateQiblaBearingUseCase
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<QiblaDirection?> {
        return observeSavedLocationUseCase().flatMapLatest { location ->
            if (location == null) {
                flowOf(null)
            } else {
                val qiblaBearing = calculateQiblaBearingUseCase(
                    latitude = location.latitude,
                    longitude = location.longitude
                )
                compassRepository.observeAzimuthDegrees(
                    latitude = location.latitude,
                    longitude = location.longitude
                ).map { azimuth ->
                    val needleRotation = (qiblaBearing - azimuth + 360f) % 360f
                    val angularDiff = minOf(needleRotation, 360f - needleRotation)
                    QiblaDirection(
                        qiblaBearingDegrees = qiblaBearing,
                        deviceAzimuthDegrees = azimuth,
                        needleRotationDegrees = needleRotation,
                        isFacingQibla = abs(angularDiff) <= FACING_THRESHOLD_DEGREES
                    )
                }
            }
        }
    }

    companion object {
        private const val FACING_THRESHOLD_DEGREES = 5f
    }
}
