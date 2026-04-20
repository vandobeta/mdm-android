package com.mdm.android.data.repository

import com.mdm.android.domain.model.DeviceSecurity
import com.mdm.android.domain.model.DeviceStatus
import com.mdm.android.domain.model.ManagedApp
import com.mdm.android.domain.model.NetworkInfo
import com.mdm.android.domain.model.DeviceInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceRepositoryImpl @Inject constructor() : DeviceRepository {

    private val _deviceStatus = MutableStateFlow(
        DeviceStatus(
            deviceInfo = DeviceInfo(
                deviceName = "Pixel 7 Pro",
                model = "Pixel 7 Pro",
                manufacturer = "Google",
                androidVersion = "14",
                sdkLevel = 34,
                serialNumber = "ABC123456",
                storageTotal = 128_000_000_000L,
                storageAvailable = 64_000_000_000L,
                memoryTotal = 12_000_000_000L,
                memoryAvailable = 6_500_000_000L,
                batteryLevel = 78,
                batteryStatus = "Discharging",
                isCharging = false
            ),
            security = DeviceSecurity(
                isEncrypted = true,
                screenLockEnabled = true,
                playProtectEnabled = true,
                unknownSourcesAllowed = false,
                lastSecurityUpdate = "2024-04-15"
            ),
            network = NetworkInfo(
                wifiEnabled = true,
                wifiSsid = "Office-WiFi",
                wifiIpAddress = "192.168.1.100",
                networkType = "WiFi",
                carrierName = "T-Mobile",
                isConnected = true
            ),
            isCompliant = true,
            lastSyncTime = getCurrentTime()
        )
    )

    private val _managedApps = MutableStateFlow(
        listOf(
            ManagedApp(
                packageName = "com.android.chrome",
                appName = "Chrome",
                versionName = "120.0.6099.144",
                versionCode = 609914400,
                isSystemApp = true,
                isBlocked = false,
                installTime = System.currentTimeMillis() - 86400000 * 30,
                appSize = 150_000_000L
            ),
            ManagedApp(
                packageName = "com.google.android.gm",
                appName = "Gmail",
                versionName = "2024.01.07",
                versionCode = 512345678,
                isSystemApp = true,
                isBlocked = false,
                installTime = System.currentTimeMillis() - 86400000 * 60,
                appSize = 45_000_000L
            ),
            ManagedApp(
                packageName = "com.whatsapp",
                appName = "WhatsApp",
                versionName = "2.23.20.76",
                versionCode = 232076500,
                isSystemApp = false,
                isBlocked = false,
                installTime = System.currentTimeMillis() - 86400000 * 90,
                appSize = 75_000_000L
            ),
            ManagedApp(
                packageName = "com.facebook.katana",
                appName = "Facebook",
                versionName = "430.0.0.32.108",
                versionCode = 430001,
                isSystemApp = false,
                isBlocked = true,
                installTime = System.currentTimeMillis() - 86400000 * 120,
                appSize = 120_000_000L
            ),
            ManagedApp(
                packageName = "com.netflix.mediaclient",
                appName = "Netflix",
                versionName = "5.74.2.45",
                versionCode = 574240,
                isSystemApp = false,
                isBlocked = false,
                installTime = System.currentTimeMillis() - 86400000 * 45,
                appSize = 35_000_000L
            ),
            ManagedApp(
                packageName = "com.spotify.music",
                appName = "Spotify",
                versionName = "8.8.96.364",
                versionCode = 88896364,
                isSystemApp = false,
                isBlocked = false,
                installTime = System.currentTimeMillis() - 86400000 * 20,
                appSize = 65_000_000L
            ),
            ManagedApp(
                packageName = "com.instagram.android",
                appName = "Instagram",
                versionName = "302.0.0.41.116",
                versionCode = 3020041,
                isSystemApp = false,
                isBlocked = true,
                installTime = System.currentTimeMillis() - 86400000 * 100,
                appSize = 95_000_000L
            )
        )
    )

    private fun getCurrentTime(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return sdf.format(Date())
    }

    override fun getDeviceStatus(): Flow<DeviceStatus> = _deviceStatus.asStateFlow()

    override fun getManagedApps(): Flow<List<ManagedApp>> = _managedApps.asStateFlow()

    override suspend fun blockApp(packageName: String) {
        _managedApps.update { apps ->
            apps.map { app ->
                if (app.packageName == packageName) app.copy(isBlocked = true) else app
            }
        }
    }

    override suspend fun unblockApp(packageName: String) {
        _managedApps.update { apps ->
            apps.map { app ->
                if (app.packageName == packageName) app.copy(isBlocked = false) else app
            }
        }
    }

    override suspend fun lockDevice() {
        // Simulate device lock
        _deviceStatus.update { status ->
            status.copy(
                lastSyncTime = getCurrentTime()
            )
        }
    }

    override suspend fun wipeDevice() {
        // Simulate device wipe - reset storage
        _deviceStatus.update { status ->
            status.copy(
                deviceInfo = status.deviceInfo.copy(
                    storageAvailable = status.deviceInfo.storageTotal
                ),
                lastSyncTime = getCurrentTime()
            )
        }
    }

    override suspend fun playSound() {
        // Simulate play sound
        _deviceStatus.update { status ->
            status.copy(
                lastSyncTime = getCurrentTime()
            )
        }
    }

    override suspend fun locateDevice(): Pair<Double, Double>? {
        // Return mock GPS coordinates
        return Pair(37.7749, -122.4194)
    }

    override suspend fun refreshDeviceStatus() {
        // Simulate refresh
        _deviceStatus.update { status ->
            status.copy(
                lastSyncTime = getCurrentTime()
            )
        }
    }
}