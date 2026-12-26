package com.wiperz.app.ui.status

import com.wiperz.app.ui.components.WiperZIcons
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.wiperz.app.core.DeviceHealthSnapshot
import com.wiperz.app.core.DeviceStatsProvider
import com.wiperz.app.ui.components.AccessModeBadge
import com.wiperz.app.ui.components.ExpressiveOledCard
import com.wiperz.app.ui.components.MetricPill
import uniffi.wiperz_core.AccessMode
import uniffi.wiperz_core.HistorySummary
import uniffi.wiperz_core.formatBytes

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StatusScreen(
    health: DeviceHealthSnapshot,
    mode: AccessMode,
    shizukuReady: Boolean,
    history: HistorySummary,
    onQuickScan: () -> Unit,
    onOpenClean: () -> Unit,
    onOpenPurge: () -> Unit,
    onOpenInstallers: () -> Unit,
    onOpenOptimize: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val storageFraction = if (health.totalStorageBytes > 0) {
        (health.usedStorageBytes.toFloat() / health.totalStorageBytes.toFloat()).coerceIn(0f, 1f)
    } else 0f
    var splitExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("WiperZ", style = MaterialTheme.typography.headlineLarge)
                Text(
                    "Android ${health.androidVersion} · API ${health.sdkInt}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                AccessModeBadge(mode = mode, shizukuReady = shizukuReady, onClick = onOpenSettings)
                IconButton(onClick = onOpenSettings) {
                    Icon(WiperZIcons.Settings, contentDescription = "Settings")
                }
            }
        }

        ExpressiveOledCard {
            Text("Storage", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = formatBytes(health.freeStorageBytes.toULong()),
                    style = MaterialTheme.typography.displayMedium,
                )
                Text(
                    text = "free of ${formatBytes(health.totalStorageBytes.toULong())}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(14.dp))
            LinearWavyProgressIndicator(
                progress = { storageFraction },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    "Used: ${formatBytes(health.usedStorageBytes.toULong())}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "Reclaimed: ${formatBytes(history.totalReclaimedBytes)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.height(16.dp))
            Row {
                SplitButtonLayout(
                    leadingButton = {
                        SplitButtonDefaults.LeadingButton(onClick = onQuickScan) {
                            Icon(
                                WiperZIcons.CleaningServices,
                                contentDescription = null,
                                modifier = Modifier.size(SplitButtonDefaults.LeadingIconSize),
                            )
                            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                            Text("Quick Scan")
                        }
                    },
                    trailingButton = {
                        SplitButtonDefaults.TrailingButton(
                            checked = splitExpanded,
                            onCheckedChange = { splitExpanded = it },
                        ) {
                            Icon(
                                WiperZIcons.KeyboardArrowDown,
                                contentDescription = "More actions",
                                modifier = Modifier
                                    .size(SplitButtonDefaults.TrailingIconSize)
                                    .graphicsLayer { rotationZ = if (splitExpanded) 180f else 0f },
                            )
                        }
                    },
                )
                DropdownMenu(
                    expanded = splitExpanded,
                    onDismissRequest = { splitExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("Preview Clean (Dry-Run)") },
                        onClick = {
                            splitExpanded = false
                            onOpenClean()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Optimize System") },
                        onClick = {
                            splitExpanded = false
                            onOpenOptimize()
                        },
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricPill(
                label = "RAM Used",
                value = formatBytes(health.usedRamBytes.toULong()),
                icon = WiperZIcons.Memory,
                modifier = Modifier.weight(1f),
            )
            MetricPill(
                label = if (health.isCharging) "Battery · Charging" else "Battery",
                value = "${health.batteryPercent}%",
                icon = WiperZIcons.BatteryChargingFull,
                modifier = Modifier.weight(1f),
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricPill(
                label = "Thermal · ${"%.1f".format(health.batteryTempC)}°C",
                value = health.thermalStatus,
                icon = WiperZIcons.Thermostat,
                modifier = Modifier.weight(1f),
            )
            MetricPill(
                label = "Uptime",
                value = DeviceStatsProvider.formatUptime(health.uptimeMillis),
                icon = WiperZIcons.Schedule,
                modifier = Modifier.weight(1f),
            )
        }

        Text("Tools", style = MaterialTheme.typography.titleLarge)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ToolTile("Purge", "Artifacts & old files", WiperZIcons.DeleteSweep, Modifier.weight(1f), onOpenPurge)
            ToolTile("Installers", "APKs & bundles", WiperZIcons.InstallMobile, Modifier.weight(1f), onOpenInstallers)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ToolTile("Optimize", "Trim & dexopt", WiperZIcons.AutoFixHigh, Modifier.weight(1f), onOpenOptimize)
            ToolTile("History", "${history.totalActions} actions", WiperZIcons.History, Modifier.weight(1f), onOpenHistory)
        }

        Spacer(Modifier.height(80.dp))
    }
}

@Composable
private fun ToolTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    ExpressiveOledCard(modifier = modifier, onClick = onClick) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
