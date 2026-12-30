package com.halhaplus.radar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.halhaplus.radar.data.preferences.AlertDisplayMode
import com.halhaplus.radar.data.preferences.FloatingSide
import com.halhaplus.radar.data.preferences.RadarSettings
import com.halhaplus.radar.data.repository.RadarRepository
import com.halhaplus.radar.engine.HuntAlertDispatcher
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: RadarRepository,
    private val alertDispatcher: HuntAlertDispatcher
) : ViewModel() {

    val settings: StateFlow<RadarSettings> = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = RadarSettings()
    )

    fun setMasterAutoReply(enabled: Boolean) {
        viewModelScope.launch {
            repository.setMasterAutoReplyEnabled(enabled)
        }
    }

    fun updateDelayRange(minSec: Int, maxSec: Int) {
        viewModelScope.launch {
            repository.setDelayRange(minSec, maxSec)
        }
    }

    fun updateCooldownMinutes(minutes: Int) {
        viewModelScope.launch {
            repository.setCooldownMinutes(minutes)
        }
    }

    fun updateDailyLimit(limit: Int) {
        viewModelScope.launch {
            repository.setDailyLimit(limit)
        }
    }

    fun setAlertDisplayMode(mode: AlertDisplayMode) {
        viewModelScope.launch {
            repository.setAlertDisplayMode(mode)
        }
    }

    fun setFloatingSide(side: FloatingSide) {
        viewModelScope.launch {
            repository.setFloatingSide(side)
        }
    }

    fun setOverlayAutoDismissSec(seconds: Int) {
        viewModelScope.launch {
            repository.setOverlayAutoDismissSec(seconds)
        }
    }

    fun setShowAlertOnAllHunts(enabled: Boolean) {
        viewModelScope.launch {
            repository.setShowAlertOnAllHunts(enabled)
        }
    }

    fun setAlertSoundAndVibrate(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAlertSoundAndVibrate(enabled)
        }
    }

    fun setThemeStyle(style: com.halhaplus.radar.ui.theme.AppThemeStyle) {
        viewModelScope.launch {
            repository.setThemeStyle(style)
        }
    }

    fun triggerPreviewAlert() {
        alertDispatcher.showPreviewAlert(settings.value)
    }

    companion object {
        fun factory(
            repository: RadarRepository,
            alertDispatcher: HuntAlertDispatcher
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SettingsViewModel(repository, alertDispatcher) as T
                }
            }
    }
}
