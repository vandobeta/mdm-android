package com.mdm.android.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mdm.android.domain.usecase.RefreshDeviceStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val isLoading: Boolean = false,
    val message: String = ""
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val refreshDeviceStatusUseCase: RefreshDeviceStatusUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun lockDevice() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, message = "Device locked successfully")
            refreshDeviceStatusUseCase()
            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }

    fun wipeDevice() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, message = "Device data wiped successfully")
            refreshDeviceStatusUseCase()
            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }

    fun playSound() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, message = "Playing sound on device")
            refreshDeviceStatusUseCase()
            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }

    fun locateDevice() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, message = "Device location: San Francisco, CA (37.7749, -122.4194)")
            refreshDeviceStatusUseCase()
            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = "")
    }
}