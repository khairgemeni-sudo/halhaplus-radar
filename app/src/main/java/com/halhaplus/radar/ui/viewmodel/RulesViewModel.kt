package com.halhaplus.radar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.halhaplus.radar.data.local.entity.RuleEntity
import com.halhaplus.radar.data.repository.RadarRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RulesViewModel(
    private val repository: RadarRepository
) : ViewModel() {

    val rules: StateFlow<List<RuleEntity>> = repository.allRulesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList()
    )

    fun saveRule(rule: RuleEntity) {
        viewModelScope.launch {
            repository.saveRule(rule)
        }
    }

    fun toggleRuleEnabled(rule: RuleEntity, enabled: Boolean) {
        viewModelScope.launch {
            repository.setRuleEnabled(rule.id, enabled)
        }
    }

    fun deleteRule(rule: RuleEntity) {
        viewModelScope.launch {
            repository.deleteRule(rule)
        }
    }

    companion object {
        fun factory(repository: RadarRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RulesViewModel(repository) as T
                }
            }
    }
}
