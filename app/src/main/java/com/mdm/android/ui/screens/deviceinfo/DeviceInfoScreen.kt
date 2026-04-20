package com.mdm.android.ui.screens.deviceinfo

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
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceInfoScreen(
    viewModel: DeviceInfoViewModel
) {
    val deviceStatus by viewModel.deviceStatus.collectAsStateWithLifecycle()
    val deviceInfo = deviceStatus.deviceInfo

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        TopAppBar(
            title = { Text("Device Information") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Device Card
            InfoCard(
                title = "Device",
                icon = Icons.Default.Phone
            ) {
                InfoItem("Device Name", deviceInfo.deviceName)
                InfoItem("Model", deviceInfo.model)
                InfoItem("Manufacturer", deviceInfo.manufacturer)
                InfoItem("Serial Number", deviceInfo.serialNumber)
            }

            // OS Info Card
            InfoCard(
                title = "Operating System",
                icon = Icons.Default.Android
            ) {
                InfoItem("Android Version", deviceInfo.androidVersion)
                InfoItem("API Level", deviceInfo.sdkLevel.toString())
            }

            // Battery Card
            InfoCard(
                title = "Battery",
                icon = Icons.Default.BatteryFull
            ) {
                InfoItem("Battery Level", "${deviceInfo.batteryLevel}%")
                InfoItem("Status", deviceInfo.batteryStatus)
                InfoItem("Charging", if (deviceInfo.isCharging) "Yes" else "No")
            }

            // Storage Card
            InfoCard(
                title = "Storage",
                icon = Icons.Default.Storage
            ) {
                val availableGB = deviceInfo.storageAvailable / 1_000_000_000.0
                val totalGB = deviceInfo.storageTotal / 1_000_000_000.0
                InfoItem("Total Storage", "%.1f GB".format(totalGB))
                InfoItem("Available Storage", "%.1f GB".format(availableGB))
                InfoItem("Used Storage", "%.1f GB".format(totalGB - availableGB))
            }

            // Memory Card
            InfoCard(
                title = "Memory (RAM)",
                icon = Icons.Default.Memory
            ) {
                val availableMB = deviceInfo.memoryAvailable / 1_000_000.0
                val totalMB = deviceInfo.memoryTotal / 1_000_000.0
                InfoItem("Total Memory", "%.1f MB".format(totalMB))
                InfoItem("Available Memory", "%.1f MB".format(availableMB))
                InfoItem("Used Memory", "%.1f MB".format(totalMB - availableMB))
            }

            // Build Info Card
            InfoCard(
                title = "Build Information",
                icon = Icons.Default.Build
            ) {
                InfoItem("IMEI", deviceInfo.imei.ifEmpty { "N/A" })
            }
        }
    }
}

@Composable
fun InfoCard(
    title: String,
    icon: ImageVector,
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
                    tint = MaterialTheme.colorScheme.primary,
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
fun InfoItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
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