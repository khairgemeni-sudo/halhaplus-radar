package com.halhaplus.radar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.halhaplus.radar.data.local.entity.HuntLogEntity
import com.halhaplus.radar.data.local.entity.HuntStatus
import com.halhaplus.radar.data.repository.RadarRepository
import com.halhaplus.radar.engine.TargetPackages
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HuntLogFilter(val label: String) {
    ALL("الكل"),
    WHATSAPP("واتساب"),
    TELEGRAM("تليجرام"),
    REPLIED("تم الرد"),
    ALERT_ONLY("تنبيه فقط")
}

data class HuntLogUiState(
    val selectedFilter: HuntLogFilter = HuntLogFilter.ALL,
    val logs: List<HuntLogEntity> = emptyList(),
    val totalCount: Int = 0
)

class HuntLogViewModel(
    private val repository: RadarRepository
) : ViewModel() {

    private val selectedFilter = MutableStateFlow(HuntLogFilter.ALL)

    val uiState: StateFlow<HuntLogUiState> = combine(
        repository.allLogsFlow,
        selectedFilter
    ) { allLogs, filter ->
        val filtered = when (filter) {
            HuntLogFilter.ALL -> allLogs
            HuntLogFilter.WHATSAPP -> allLogs.filter { TargetPackages.isWhatsApp(it.appPackage) }
            HuntLogFilter.TELEGRAM -> allLogs.filter { TargetPackages.isTelegram(it.appPackage) }
            HuntLogFilter.REPLIED -> allLogs.filter { it.status == HuntStatus.REPLIED }
            HuntLogFilter.ALERT_ONLY -> allLogs.filter { it.status == HuntStatus.ALERT_ONLY }
        }
        HuntLogUiState(
            selectedFilter = filter,
            logs = filtered,
            totalCount = allLogs.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HuntLogUiState()
    )

    fun selectFilter(filter: HuntLogFilter) {
        selectedFilter.value = filter
    }

    fun clearAllLogs() {
        viewModelScope.launch {
            repository.clearAllLogs()
        }
    }

    companion object {
        fun factory(repository: RadarRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HuntLogViewModel(repository) as T
                }
            }
    }
}
