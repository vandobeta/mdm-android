package com.mdm.android.data.repository

import com.mdm.android.domain.model.DeviceStatus
import com.mdm.android.domain.model.ManagedApp
import kotlinx.coroutines.flow.Flow

interface DeviceRepository {
    fun getDeviceStatus(): Flow<DeviceStatus>
    fun getManagedApps(): Flow<List<ManagedApp>>
    suspend fun blockApp(packageName: String)
    suspend fun unblockApp(packageName: String)
    suspend fun lockDevice()
    suspend fun wipeDevice()
    suspend fun playSound()
    suspend fun locateDevice(): Pair<Double, Double>?
    suspend fun refreshDeviceStatus()
}