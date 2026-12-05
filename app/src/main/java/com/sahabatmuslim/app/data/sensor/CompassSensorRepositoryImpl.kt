package com.sahabatmuslim.app.data.sensor

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.sahabatmuslim.app.domain.repository.CompassRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class CompassSensorRepositoryImpl(
    context: Context
) : CompassRepository {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    override fun hasCompassSensor(): Boolean {
        val hasRotationVector = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) != null
        val hasAccelAndMag = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null &&
            sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) != null
        return hasRotationVector || hasAccelAndMag
    }

    override fun observeAzimuthDegrees(latitude: Double?, longitude: Double?): Flow<Float> = callbackFlow {
        val rotationVectorSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelerometerSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetometerSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        val declination = if (latitude != null && longitude != null) {
            GeomagneticField(
                latitude.toFloat(),
                longitude.toFloat(),
                0f,
                System.currentTimeMillis()
            ).declination
        } else {
            0f
        }

        val rotationMatrix = FloatArray(9)
        val orientationAngles = FloatArray(3)
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasGeomagnetic = false
        var smoothedAzimuth: Float? = null

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val rawAzimuthDegrees: Float? = when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        SensorManager.getOrientation(rotationMatrix, orientationAngles)
                        Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                    }

                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                        if (hasGeomagnetic && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                            SensorManager.getOrientation(rotationMatrix, orientationAngles)
                            Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                        } else {
                            null
                        }
                    }

                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasGeomagnetic = true
                        if (hasGravity && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                            SensorManager.getOrientation(rotationMatrix, orientationAngles)
                            Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                        } else {
                            null
                        }
                    }

                    else -> null
                }

                if (rawAzimuthDegrees != null) {
                    val trueAzimuth = (rawAzimuthDegrees + declination + 360f) % 360f
                    val nextSmoothed = smoothAngle(smoothedAzimuth, trueAzimuth)
                    smoothedAzimuth = nextSmoothed
                    trySend(nextSmoothed)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (rotationVectorSensor != null) {
            sensorManager.registerListener(listener, rotationVectorSensor, SensorManager.SENSOR_DELAY_UI)
        } else if (accelerometerSensor != null && magnetometerSensor != null) {
            sensorManager.registerListener(listener, accelerometerSensor, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, magnetometerSensor, SensorManager.SENSOR_DELAY_UI)
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }

    private fun smoothAngle(previous: Float?, target: Float): Float {
        if (previous == null) return target
        var delta = target - previous
        while (delta > 180f) delta -= 360f
        while (delta < -180f) delta += 360f
        return (previous + SMOOTHING_ALPHA * delta + 360f) % 360f
    }

    companion object {
        private const val SMOOTHING_ALPHA = 0.18f
    }
}
