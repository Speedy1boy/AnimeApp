package com.krivykh.animeapp.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krivykh.animeapp.domain.model.FilterSettings
import com.krivykh.animeapp.domain.repository.FilterRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val filterRepository: FilterRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FilterSettings())
    val uiState: StateFlow<FilterSettings> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.value = filterRepository.filterSettings.first()
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onStatusChanged(status: String) {
        _uiState.update { it.copy(status = status) }
    }

    fun saveSettings() {
        viewModelScope.launch {
            filterRepository.saveFilterSettings(_uiState.value)
        }
    }
}