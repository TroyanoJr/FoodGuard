package com.troyadev.foodguard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.troyadev.foodguard.data.model.HealthResponse
import com.troyadev.foodguard.data.repository.HealthRepository
import com.troyadev.foodguard.data.repository.HealthRepositoryImpl
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface HealthUiState {
    object Loading : HealthUiState
    data class Success(val healthResponse: HealthResponse, val baseUrl: String) : HealthUiState
    data class Error(val baseUrl: String) : HealthUiState
}

class MainViewModel(
    private val healthRepository: HealthRepository = HealthRepositoryImpl()
) : ViewModel() {
    private val _uiState = MutableStateFlow<HealthUiState>(HealthUiState.Loading)
    val uiState: StateFlow<HealthUiState> = _uiState.asStateFlow()
    private var checkJob: Job? = null

    init { checkHealth() }

    // Called on the main thread; ignore overlapping retries.
    fun checkHealth() {
        if (checkJob?.isActive == true) return
        checkJob = viewModelScope.launch {
            _uiState.value = HealthUiState.Loading
            val baseUrl = healthRepository.getBaseUrl()
            val result = healthRepository.getHealthStatus()
            _uiState.value = result.fold(
                onSuccess = { HealthUiState.Success(it, baseUrl) },
                onFailure = { HealthUiState.Error(baseUrl) }
            )
        }
    }
}
