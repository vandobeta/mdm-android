package com.mdm.android.domain.usecase

import com.mdm.android.data.repository.DeviceRepository
import com.mdm.android.domain.model.ManagedApp
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetManagedAppsUseCase @Inject constructor(
    private val repository: DeviceRepository
) {
    operator fun invoke(): Flow<List<ManagedApp>> = repository.getManagedApps()
}

class BlockAppUseCase @Inject constructor(
    private val repository: DeviceRepository
) {
    suspend operator fun invoke(packageName: String) = repository.blockApp(packageName)
}

class UnblockAppUseCase @Inject constructor(
    private val repository: DeviceRepository
) {
    suspend operator fun invoke(packageName: String) = repository.unblockApp(packageName)
}