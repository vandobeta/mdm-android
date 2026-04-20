package com.mdm.android.ui.screens.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Battery6Bar
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mdm.android.domain.model.DeviceInfo
import com.mdm.android.domain.model.DeviceSecurity
import com.mdm.android.domain.model.NetworkInfo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel
) {
    val deviceStatus by viewModel.deviceStatus.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        TopAppBar(
            title = { Text("Dashboard") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Device Overview Card
            DeviceOverviewCard(deviceStatus.deviceInfo)
            
            // Security Status Card
            SecurityStatusCard(deviceStatus.security)
            
            // Network Status Card
            NetworkStatusCard(deviceStatus.network)
            
            // Storage & Memory Card
            StorageMemoryCard(deviceStatus.deviceInfo)
            
            // Compliance Card
            ComplianceCard(
                isCompliant = deviceStatus.isCompliant,
                lastSyncTime = deviceStatus.lastSyncTime
            )
        }
    }
}

@Composable
fun DeviceOverviewCard(deviceInfo: DeviceInfo) {
    StatCard(
        title = "Device Overview",
        icon = Icons.Default.PhoneAndroid,
        iconTint = MaterialTheme.colorScheme.primary
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoRow("Device", deviceInfo.deviceName)
            InfoRow("Model", deviceInfo.model)
            InfoRow("Manufacturer", deviceInfo.manufacturer)
            InfoRow("Android", "Android ${deviceInfo.androidVersion} (API ${deviceInfo.sdkLevel})")
            InfoRow("Battery", "${deviceInfo.batteryLevel}%")
        }
    }
}

@Composable
fun SecurityStatusCard(security: DeviceSecurity) {
    StatCard(
        title = "Security Status",
        icon = Icons.Default.Security,
        iconTint = if (security.isEncrypted && security.screenLockEnabled) 
            Color(0xFF4CAF50) else Color(0xFFF44336)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SecurityItem(
                "Encryption",
                security.isEncrypted,
                Icons.Default.Lock
            )
            SecurityItem(
                "Screen Lock",
                security.screenLockEnabled,
                Icons.Default.Lock
            )
            SecurityItem(
                "Play Protect",
                security.playProtectEnabled,
                Icons.Default.Security
            )
            SecurityItem(
                "Unknown Sources",
                !security.unknownSourcesAllowed,
                Icons.Default.Security,
                inverted = true
            )
        }
    }
}

@Composable
fun NetworkStatusCard(network: NetworkInfo) {
    StatCard(
        title = "Network",
        icon = Icons.Default.Wifi,
        iconTint = MaterialTheme.colorScheme.secondary
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoRow("Status", if (network.isConnected) "Connected" else "Disconnected")
            if (network.wifiEnabled) {
                InfoRow("WiFi", network.wifiSsid)
                InfoRow("IP Address", network.wifiIpAddress)
                InfoRow("Network Type", network.networkType)
            }
            if (network.carrierName.isNotEmpty()) {
                InfoRow("Carrier", network.carrierName)
            }
        }
    }
}

@Composable
fun StorageMemoryCard(deviceInfo: DeviceInfo) {
    StatCard(
        title = "Storage & Memory",
        icon = Icons.Default.Storage,
        iconTint = MaterialTheme.colorScheme.tertiary
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            StorageBar(
                label = "Storage",
                used = deviceInfo.storageTotal - deviceInfo.storageAvailable,
                total = deviceInfo.storageTotal
            )
            StorageBar(
                label = "Memory",
                used = deviceInfo.memoryTotal - deviceInfo.memoryAvailable,
                total = deviceInfo.memoryTotal
            )
        }
    }
}

@Composable
fun ComplianceCard(isCompliant: Boolean, lastSyncTime: String) {
    StatCard(
        title = "Compliance",
        icon = if (isCompliant) Icons.Default.CheckCircle else Icons.Default.Warning,
        iconTint = if (isCompliant) Color(0xFF4CAF50) else Color(0xFFFFC107)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoRow(
                "Status",
                if (isCompliant) "Compliant" else "Non-Compliant"
            )
            InfoRow("Last Sync", lastSyncTime)
        }
    }
}

@Composable
fun StatCard(
    title: String,
    icon: ImageVector,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            content()
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun SecurityItem(
    label: String,
    isEnabled: Boolean,
    icon: ImageVector,
    inverted: Boolean = false
) {
    val isOk = if (inverted) !isEnabled else isEnabled
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isOk) Color(0xFF4CAF50) else Color(0xFFF44336),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Text(
            text = if (isOk) "Enabled" else "Disabled",
            style = MaterialTheme.typography.bodyMedium,
            color = if (isOk) Color(0xFF4CAF50) else Color(0xFFF44336),
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun StorageBar(
    label: String,
    used: Long,
    total: Long
) {
    val progress = if (total > 0) (total - used).toFloat() / total else 0f
    val usedGB = used / 1_000_000_000.0
    val totalGB = total / 1_000_000_000.0
    
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "%.1f / %.1f GB".format(usedGB, totalGB),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = when {
                progress > 0.7f -> Color(0xFF4CAF50)
                progress > 0.3f -> Color(0xFFFFC107)
                else -> Color(0xFFF44336)
            }
        )
    }
}