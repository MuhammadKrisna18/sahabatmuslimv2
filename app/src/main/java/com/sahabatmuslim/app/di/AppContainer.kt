package com.sahabatmuslim.app.di

import android.content.Context
import com.sahabatmuslim.app.data.local.AppDatabase
import com.sahabatmuslim.app.data.location.FusedLocationDataSource
import com.sahabatmuslim.app.data.location.GeocoderAddressResolver
import com.sahabatmuslim.app.data.prayer.KemenagPrayerTimeCalculator
import com.sahabatmuslim.app.data.repository.LocationRepositoryImpl
import com.sahabatmuslim.app.data.repository.PrayerScheduleRepositoryImpl
import com.sahabatmuslim.app.domain.repository.LocationRepository
import com.sahabatmuslim.app.domain.repository.PrayerScheduleRepository
import com.sahabatmuslim.app.domain.usecase.DetectCurrentLocationUseCase
import com.sahabatmuslim.app.domain.usecase.GetDailyPrayerScheduleUseCase
import com.sahabatmuslim.app.domain.usecase.ObserveSavedLocationUseCase

class AppContainer(context: Context) {
    private val database: AppDatabase by lazy {
        AppDatabase.getInstance(context)
    }

    private val fusedLocationDataSource: FusedLocationDataSource by lazy {
        FusedLocationDataSource(context)
    }

    private val geocoderAddressResolver: GeocoderAddressResolver by lazy {
        GeocoderAddressResolver(context)
    }

    private val prayerCalculator: KemenagPrayerTimeCalculator by lazy {
        KemenagPrayerTimeCalculator()
    }

    val locationRepository: LocationRepository by lazy {
        LocationRepositoryImpl(
            locationDao = database.locationDao(),
            fusedLocationDataSource = fusedLocationDataSource,
            geocoderAddressResolver = geocoderAddressResolver
        )
    }

    val prayerScheduleRepository: PrayerScheduleRepository by lazy {
        PrayerScheduleRepositoryImpl(
            calculator = prayerCalculator
        )
    }

    val observeSavedLocationUseCase: ObserveSavedLocationUseCase by lazy {
        ObserveSavedLocationUseCase(locationRepository)
    }

    val detectCurrentLocationUseCase: DetectCurrentLocationUseCase by lazy {
        DetectCurrentLocationUseCase(locationRepository)
    }

    val getDailyPrayerScheduleUseCase: GetDailyPrayerScheduleUseCase by lazy {
        GetDailyPrayerScheduleUseCase(prayerScheduleRepository)
    }
}
