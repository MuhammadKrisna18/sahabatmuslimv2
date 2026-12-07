package com.sahabatmuslim.app.di

import android.content.Context
import com.sahabatmuslim.app.data.alarm.AndroidPrayerAlarmScheduler
import com.sahabatmuslim.app.data.audio.AndroidQuranAudioPlayer
import com.sahabatmuslim.app.data.local.AppDatabase
import com.sahabatmuslim.app.data.location.FusedLocationDataSource
import com.sahabatmuslim.app.data.location.GeocoderAddressResolver
import com.sahabatmuslim.app.data.prayer.KemenagPrayerTimeCalculator
import com.sahabatmuslim.app.data.quran.QuranAssetParser
import com.sahabatmuslim.app.data.repository.LocationRepositoryImpl
import com.sahabatmuslim.app.data.repository.PrayerAlarmRepositoryImpl
import com.sahabatmuslim.app.data.repository.PrayerScheduleRepositoryImpl
import com.sahabatmuslim.app.data.repository.QuranRepositoryImpl
import com.sahabatmuslim.app.data.sensor.CompassSensorRepositoryImpl
import com.sahabatmuslim.app.domain.player.QuranAudioPlayer
import com.sahabatmuslim.app.domain.repository.CompassRepository
import com.sahabatmuslim.app.domain.repository.LocationRepository
import com.sahabatmuslim.app.domain.repository.PrayerAlarmRepository
import com.sahabatmuslim.app.domain.repository.PrayerScheduleRepository
import com.sahabatmuslim.app.domain.repository.QuranRepository
import com.sahabatmuslim.app.domain.scheduler.PrayerAlarmScheduler
import com.sahabatmuslim.app.domain.usecase.CalculateQiblaBearingUseCase
import com.sahabatmuslim.app.domain.usecase.DetectCurrentLocationUseCase
import com.sahabatmuslim.app.domain.usecase.GetDailyPrayerScheduleUseCase
import com.sahabatmuslim.app.domain.usecase.InitializeQuranUseCase
import com.sahabatmuslim.app.domain.usecase.ObserveAlarmPreferencesUseCase
import com.sahabatmuslim.app.domain.usecase.ObserveBookmarkedAyahsUseCase
import com.sahabatmuslim.app.domain.usecase.ObserveQiblaDirectionUseCase
import com.sahabatmuslim.app.domain.usecase.ObserveSavedLocationUseCase
import com.sahabatmuslim.app.domain.usecase.ObserveSurahAyahsUseCase
import com.sahabatmuslim.app.domain.usecase.ObserveSurahsUseCase
import com.sahabatmuslim.app.domain.usecase.ReschedulePrayerAlarmsUseCase
import com.sahabatmuslim.app.domain.usecase.ToggleAyahBookmarkUseCase
import com.sahabatmuslim.app.domain.usecase.TogglePrayerAlarmUseCase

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

    private val prayerAlarmScheduler: PrayerAlarmScheduler by lazy {
        AndroidPrayerAlarmScheduler(context)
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

    val prayerAlarmRepository: PrayerAlarmRepository by lazy {
        PrayerAlarmRepositoryImpl(
            prayerAlarmDao = database.prayerAlarmDao(),
            locationDao = database.locationDao(),
            calculator = prayerCalculator,
            alarmScheduler = prayerAlarmScheduler
        )
    }

    val compassRepository: CompassRepository by lazy {
        CompassSensorRepositoryImpl(context)
    }

    private val quranAssetParser: QuranAssetParser by lazy {
        QuranAssetParser(context)
    }

    val quranRepository: QuranRepository by lazy {
        QuranRepositoryImpl(
            quranDao = database.quranDao(),
            assetParser = quranAssetParser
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

    val observeAlarmPreferencesUseCase: ObserveAlarmPreferencesUseCase by lazy {
        ObserveAlarmPreferencesUseCase(prayerAlarmRepository)
    }

    val togglePrayerAlarmUseCase: TogglePrayerAlarmUseCase by lazy {
        TogglePrayerAlarmUseCase(prayerAlarmRepository)
    }

    val reschedulePrayerAlarmsUseCase: ReschedulePrayerAlarmsUseCase by lazy {
        ReschedulePrayerAlarmsUseCase(prayerAlarmRepository)
    }

    val calculateQiblaBearingUseCase: CalculateQiblaBearingUseCase by lazy {
        CalculateQiblaBearingUseCase()
    }

    val observeQiblaDirectionUseCase: ObserveQiblaDirectionUseCase by lazy {
        ObserveQiblaDirectionUseCase(
            observeSavedLocationUseCase = observeSavedLocationUseCase,
            compassRepository = compassRepository,
            calculateQiblaBearingUseCase = calculateQiblaBearingUseCase
        )
    }

    val initializeQuranUseCase: InitializeQuranUseCase by lazy {
        InitializeQuranUseCase(quranRepository)
    }

    val observeSurahsUseCase: ObserveSurahsUseCase by lazy {
        ObserveSurahsUseCase(quranRepository)
    }

    val observeSurahAyahsUseCase: ObserveSurahAyahsUseCase by lazy {
        ObserveSurahAyahsUseCase(quranRepository)
    }

    val observeBookmarkedAyahsUseCase: ObserveBookmarkedAyahsUseCase by lazy {
        ObserveBookmarkedAyahsUseCase(quranRepository)
    }

    val toggleAyahBookmarkUseCase: ToggleAyahBookmarkUseCase by lazy {
        ToggleAyahBookmarkUseCase(quranRepository)
    }

    val quranAudioPlayer: QuranAudioPlayer by lazy {
        AndroidQuranAudioPlayer(context)
    }
}
