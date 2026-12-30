package com.halhaplus.radar.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.halhaplus.radar.data.local.entity.HuntLogEntity
import com.halhaplus.radar.data.preferences.AlertDisplayMode
import com.halhaplus.radar.data.repository.RadarRepository
import com.halhaplus.radar.service.RadarForegroundService
import com.halhaplus.radar.util.PermissionUtils
import com.halhaplus.radar.util.RadarPermissionsState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val isRadarEnabled: Boolean = false,
    val alertDisplayMode: AlertDisplayMode = AlertDisplayMode.SIDE_FLOATING,
    val scannedToday: Int = 0,
    val huntedToday: Int = 0,
    val repliedToday: Int = 0,
    val recentHunts: List<HuntLogEntity> = emptyList(),
    val permissions: RadarPermissionsState = RadarPermissionsState()
)

class DashboardViewModel(
    private val repository: RadarRepository
) : ViewModel() {

    private val permissionsState = MutableStateFlow(RadarPermissionsState())

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.settingsFlow,
        repository.observeTodayHuntsCount(),
        repository.observeTodayRepliedCount(),
        repository.observeRecentLogs(5),
        permissionsState
    ) { settings, huntedToday, repliedToday, recentHunts, perms ->
        DashboardUiState(
            isRadarEnabled = settings.isRadarEnabled,
            alertDisplayMode = settings.alertDisplayMode,
            scannedToday = settings.scannedTodayCount,
            huntedToday = huntedToday,
            repliedToday = repliedToday,
            recentHunts = recentHunts,
            permissions = perms
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = DashboardUiState()
    )

    fun refreshPermissions(context: Context) {
        permissionsState.value = PermissionUtils.checkPermissions(context)
    }

    fun toggleRadar(context: Context) {
        viewModelScope.launch {
            val newState = !uiState.value.isRadarEnabled
            repository.setRadarEnabled(newState)
            if (newState) {
                RadarForegroundService.start(context)
            } else {
                RadarForegroundService.stop(context)
            }
        }
    }

    companion object {
        fun factory(repository: RadarRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DashboardViewModel(repository) as T
                }
            }
    }
}
