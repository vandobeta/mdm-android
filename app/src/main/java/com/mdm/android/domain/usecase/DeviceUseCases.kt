package com.mdm.android.domain.usecase

import com.mdm.android.data.repository.DeviceRepository
import com.mdm.android.domain.model.DeviceStatus
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetDeviceStatusUseCase @Inject constructor(
    private val repository: DeviceRepository
) {
    operator fun invoke(): Flow<DeviceStatus> = repository.getDeviceStatus()
}

class RefreshDeviceStatusUseCase @Inject constructor(
    private val repository: DeviceRepository
) {
    suspend operator fun invoke() = repository.refreshDeviceStatus()
}