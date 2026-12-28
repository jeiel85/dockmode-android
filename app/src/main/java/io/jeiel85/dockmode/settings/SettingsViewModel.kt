package io.jeiel85.dockmode.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import io.jeiel85.dockmode.AppContainer
import io.jeiel85.dockmode.data.settings.SettingsRepository
import io.jeiel85.dockmode.domain.model.DockModeSettings
import io.jeiel85.dockmode.domain.model.NightMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: SettingsRepository,
    val hasLightSensor: Boolean,
) : ViewModel() {

    val settings: StateFlow<DockModeSettings> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), DockModeSettings())

    fun setNightMode(mode: NightMode) = save { setNightMode(mode) }

    fun setNightLux(lux: Int) = save { setNightLux(lux) }

    fun setBurnInGuard(enabled: Boolean) = save { setBurnInGuard(enabled) }

    fun setKeepScreenOn(enabled: Boolean) = save { setKeepScreenOn(enabled) }

    fun setPhotos(uris: List<String>) = save { setPhotos(uris) }

    private fun save(change: suspend SettingsRepository.() -> Unit) {
        viewModelScope.launch { repository.change() }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
                "Unknown ViewModel class: $modelClass"
            }
            return SettingsViewModel(container.settingsRepository, container.lightSensorRepository.isAvailable) as T
        }
    }
}
