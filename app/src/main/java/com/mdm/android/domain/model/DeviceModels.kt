package com.mdm.android.domain.model

data class DeviceInfo(
    val deviceName: String = "Unknown Device",
    val model: String = "",
    val manufacturer: String = "",
    val androidVersion: String = "",
    val sdkLevel: Int = 0,
    val serialNumber: String = "",
    val imei: String = "",
    val storageTotal: Long = 0L,
    val storageAvailable: Long = 0L,
    val memoryTotal: Long = 0L,
    val memoryAvailable: Long = 0L,
    val batteryLevel: Int = 0,
    val batteryStatus: String = "",
    val isCharging: Boolean = false
)

data class DeviceSecurity(
    val isEncrypted: Boolean = false,
    val screenLockEnabled: Boolean = false,
    val playProtectEnabled: Boolean = false,
    val unknownSourcesAllowed: Boolean = false,
    val lastSecurityUpdate: String = ""
)

data class NetworkInfo(
    val wifiEnabled: Boolean = false,
    val wifiSsid: String = "",
    val wifiIpAddress: String = "",
    val networkType: String = "",
    val carrierName: String = "",
    val isConnected: Boolean = false
)

data class DeviceStatus(
    val deviceInfo: DeviceInfo = DeviceInfo(),
    val security: DeviceSecurity = DeviceSecurity(),
    val network: NetworkInfo = NetworkInfo(),
    val isCompliant: Boolean = true,
    val lastSyncTime: String = ""
)