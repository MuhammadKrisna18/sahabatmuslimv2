package com.sahabatmuslim.app.presentation.qibla

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sahabatmuslim.app.di.AppContainer
import com.sahabatmuslim.app.domain.repository.CompassRepository
import com.sahabatmuslim.app.domain.usecase.ObserveQiblaDirectionUseCase
import com.sahabatmuslim.app.domain.usecase.ObserveSavedLocationUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

class QiblaViewModel(
    private val observeSavedLocationUseCase: ObserveSavedLocationUseCase,
    private val observeQiblaDirectionUseCase: ObserveQiblaDirectionUseCase,
    compassRepository: CompassRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        QiblaUiState(hasCompassSensor = compassRepository.hasCompassSensor())
    )
    val uiState: StateFlow<QiblaUiState> = _uiState.asStateFlow()

    init {
        observeSavedLocationUseCase()
            .onEach { location ->
                val displayName = location?.let {
                    if (it.countryName.isNotBlank()) "${it.cityName}, ${it.countryName}" else it.cityName
                }
                _uiState.update { it.copy(locationName = displayName) }
            }
            .launchIn(viewModelScope)

        observeQiblaDirectionUseCase()
            .onEach { direction ->
                _uiState.update { it.copy(qiblaDirection = direction) }
            }
            .launchIn(viewModelScope)
    }

    companion object {
        fun factory(appContainer: AppContainer): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return QiblaViewModel(
                        observeSavedLocationUseCase = appContainer.observeSavedLocationUseCase,
                        observeQiblaDirectionUseCase = appContainer.observeQiblaDirectionUseCase,
                        compassRepository = appContainer.compassRepository
                    ) as T
                }
            }
        }
    }
}
