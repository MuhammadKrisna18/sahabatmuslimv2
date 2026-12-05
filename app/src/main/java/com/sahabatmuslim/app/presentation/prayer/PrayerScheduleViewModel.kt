package com.sahabatmuslim.app.presentation.prayer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sahabatmuslim.app.di.AppContainer
import com.sahabatmuslim.app.domain.model.PrayerType
import com.sahabatmuslim.app.domain.usecase.DetectCurrentLocationUseCase
import com.sahabatmuslim.app.domain.usecase.GetDailyPrayerScheduleUseCase
import com.sahabatmuslim.app.domain.usecase.ObserveAlarmPreferencesUseCase
import com.sahabatmuslim.app.domain.usecase.ObserveSavedLocationUseCase
import com.sahabatmuslim.app.domain.usecase.ReschedulePrayerAlarmsUseCase
import com.sahabatmuslim.app.domain.usecase.TogglePrayerAlarmUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PrayerScheduleViewModel(
    private val observeSavedLocationUseCase: ObserveSavedLocationUseCase,
    private val detectCurrentLocationUseCase: DetectCurrentLocationUseCase,
    private val getDailyPrayerScheduleUseCase: GetDailyPrayerScheduleUseCase,
    private val observeAlarmPreferencesUseCase: ObserveAlarmPreferencesUseCase,
    private val togglePrayerAlarmUseCase: TogglePrayerAlarmUseCase,
    private val reschedulePrayerAlarmsUseCase: ReschedulePrayerAlarmsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PrayerScheduleUiState())
    val uiState: StateFlow<PrayerScheduleUiState> = _uiState.asStateFlow()

    init {
        observeLocation()
        observeAlarmPreferences()
    }

    private fun observeLocation() {
        observeSavedLocationUseCase()
            .onEach { savedLocation ->
                if (savedLocation != null) {
                    val schedule = getDailyPrayerScheduleUseCase(savedLocation)
                    _uiState.update {
                        it.copy(
                            location = savedLocation,
                            schedule = schedule,
                            errorMessage = null
                        )
                    }
                    reschedulePrayerAlarmsUseCase(savedLocation)
                }
            }
            .launchIn(viewModelScope)
    }

    private fun observeAlarmPreferences() {
        observeAlarmPreferencesUseCase()
            .onEach { preferences ->
                _uiState.update { it.copy(alarmPreferences = preferences) }
            }
            .launchIn(viewModelScope)
    }

    fun refreshLocation() {
        if (_uiState.value.isLoadingLocation) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingLocation = true, errorMessage = null) }
            detectCurrentLocationUseCase()
                .onSuccess {
                    _uiState.update { it.copy(isLoadingLocation = false) }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoadingLocation = false,
                            errorMessage = throwable.message ?: "Gagal mendeteksi lokasi"
                        )
                    }
                }
        }
    }

    fun toggleAlarm(prayerType: PrayerType, enabled: Boolean) {
        viewModelScope.launch {
            togglePrayerAlarmUseCase(prayerType, enabled)
        }
    }

    companion object {
        fun factory(appContainer: AppContainer): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PrayerScheduleViewModel(
                        observeSavedLocationUseCase = appContainer.observeSavedLocationUseCase,
                        detectCurrentLocationUseCase = appContainer.detectCurrentLocationUseCase,
                        getDailyPrayerScheduleUseCase = appContainer.getDailyPrayerScheduleUseCase,
                        observeAlarmPreferencesUseCase = appContainer.observeAlarmPreferencesUseCase,
                        togglePrayerAlarmUseCase = appContainer.togglePrayerAlarmUseCase,
                        reschedulePrayerAlarmsUseCase = appContainer.reschedulePrayerAlarmsUseCase
                    ) as T
                }
            }
        }
    }
}
