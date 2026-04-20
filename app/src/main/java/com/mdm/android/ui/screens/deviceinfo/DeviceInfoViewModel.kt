package com.mdm.android.ui.screens.deviceinfo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mdm.android.domain.model.DeviceStatus
import com.mdm.android.domain.usecase.GetDeviceStatusUseCase
import com.mdm.android.domain.usecase.RefreshDeviceStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DeviceInfoViewModel @Inject constructor(
    getDeviceStatusUseCase: GetDeviceStatusUseCase,
    private val refreshDeviceStatusUseCase: RefreshDeviceStatusUseCase
) : ViewModel() {

    val deviceStatus: StateFlow<DeviceStatus> = getDeviceStatusUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DeviceStatus()
        )

    fun refresh() {
        viewModelScope.launch {
            refreshDeviceStatusUseCase()
        }
    }
}