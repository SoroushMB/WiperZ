package com.wiperz.app.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.wiperz.app.shizuku.BuiltInAdbState
import com.wiperz.app.shizuku.WirelessPairingService
import com.wiperz.app.theme.WiperZAmber
import com.wiperz.app.theme.WiperZEmerald

/**
 * Minimal, icon-driven Wireless Debugging control panel with all instructions
 * and VPN details available on demand via the Info icon.
 */
@Composable
fun WirelessDebuggingCard(
    adbState: BuiltInAdbState,
    onStartDiscovery: () -> Unit,
    onStopDiscovery: () -> Unit,
    onPair: (port: Int, code: String) -> Unit,
    onConnect: (port: Int) -> Unit,
    onDisconnect: () -> Unit,
) {
    val context = LocalContext.current
    var pairingPortText by remember { mutableStateOf("") }
    var pairingCodeText by remember { mutableStateOf("") }
    var connectPortText by remember { mutableStateOf("") }
    var showInfo by remember { mutableStateOf(false) }

    val localNetPermission = "android.permission.ACCESS_LOCAL_NETWORK"
    val needsLocalNetPrompt = Build.VERSION.SDK_INT >= 37 &&
        ContextCompat.checkSelfPermission(context, localNetPermission) != PackageManager.PERMISSION_GRANTED
    val localNetLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) onStartDiscovery()
    }
    val triggerDiscovery: () -> Unit = {
        if (Build.VERSION.SDK_INT >= 37 &&
            ContextCompat.checkSelfPermission(context, localNetPermission) != PackageManager.PERMISSION_GRANTED
        ) {
            localNetLauncher.launch(localNetPermission)
        } else {
            onStartDiscovery()
        }
    }

    val startPairingNotification: () -> Unit = {
        WirelessPairingService.start(context)
        runCatching { context.startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)) }
    }
    val localNetForPairingLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { _ ->
        startPairingNotification()
    }
    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            if (Build.VERSION.SDK_INT >= 37 &&
                ContextCompat.checkSelfPermission(context, localNetPermission) != PackageManager.PERMISSION_GRANTED
            ) {
                localNetForPairingLauncher.launch(localNetPermission)
            } else {
                startPairingNotification()
            }
        }
    }
    val launchNotificationPairing: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else if (Build.VERSION.SDK_INT >= 37 &&
            ContextCompat.checkSelfPermission(context, localNetPermission) != PackageManager.PERMISSION_GRANTED
        ) {
            localNetForPairingLauncher.launch(localNetPermission)
        } else {
            startPairingNotification()
        }
    }

    LaunchedEffect(adbState.pairingPort) {
        adbState.pairingPort?.let { if (pairingPortText.isBlank()) pairingPortText = it.toString() }
    }
    LaunchedEffect(adbState.connectPort) {
        adbState.connectPort?.let { if (connectPortText.isBlank()) connectPortText = it.toString() }
    }
    DisposableEffect(Unit) {
        if (!needsLocalNetPrompt) {
            onStartDiscovery()
        }
        onDispose {
            if (!WirelessPairingService.isRunning) {
                onStopDiscovery()
            }
        }
    }

    ExpressiveOledCard(
        borderColor = if (adbState.connected) WiperZEmerald.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        if (adbState.connected) WiperZIcons.CheckCircle else WiperZIcons.Wifi,
                        contentDescription = null,
                        tint = if (adbState.connected) WiperZEmerald else MaterialTheme.colorScheme.primary,
                    )
                    Column {
                        Text("Wireless Debugging", style = MaterialTheme.typography.titleMedium)
                        Text(
                            adbState.statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InfoToggleIcon(
                        expanded = showInfo,
                        onToggle = { showInfo = !showInfo },
                        label = "Setup & VPN info",
                    )
                    if (adbState.connected) {
                        IconAction(
                            icon = WiperZIcons.LinkOff,
                            label = "Disconnect",
                            onClick = onDisconnect,
                            tonal = true,
                        )
                    }
                }
            }

            AnimatedVisibility(visible = showInfo) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "No separate Shizuku app and no split screen required:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text("1. Turn on Wi-Fi (if Developer options is hidden: About phone → tap Build number 7 times).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("2. Tap the Bell icon (Pair via Notification) to keep WiperZ listening and open Developer options.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("3. Toggle Wireless debugging ON, tap the words \"Wireless debugging\", then tap \"Pair device with pairing code\".", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("4. Swipe down the notification shade, tap \"Enter code\", type the 6 digits (or \"<port> <code>\" if a strict VPN hides mDNS), and tap Send.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("5. After a reboot, just turn Wireless debugging ON and tap the Link icon to reconnect.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (adbState.vpnActive) {
                        Text(
                            "VPN active: mDNS binds directly to your Wi-Fi interface and pairing/connect use loopback (127.0.0.1).",
                            style = MaterialTheme.typography.bodySmall,
                            color = WiperZAmber,
                        )
                    }
                }
            }

            if (!adbState.connected) {
                // Minimal iconic action strip (long-press any icon for tooltip)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconAction(
                        icon = WiperZIcons.NotificationsActive,
                        label = "Pair via Notification",
                        onClick = launchNotificationPairing,
                        filled = true,
                    )
                    IconAction(
                        icon = WiperZIcons.Code,
                        label = "Open Developer Options",
                        onClick = {
                            runCatching { context.startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)) }
                        },
                        tonal = true,
                    )
                    IconAction(
                        icon = WiperZIcons.Refresh,
                        label = if (needsLocalNetPrompt) "Auto-Detect Ports" else "Rescan Ports",
                        onClick = triggerDiscovery,
                        tonal = true,
                    )
                    if (adbState.vpnActive) {
                        Text(
                            "VPN bypass on",
                            style = MaterialTheme.typography.labelSmall,
                            color = WiperZAmber,
                        )
                    }
                }

                // Compact Connect port + Link icon
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedTextField(
                        value = connectPortText,
                        onValueChange = { connectPortText = it.filter(Char::isDigit) },
                        label = { Text("Connect port") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    IconAction(
                        icon = WiperZIcons.Link,
                        label = "Connect",
                        onClick = { onConnect(connectPortText.toIntOrNull() ?: 0) },
                        enabled = !adbState.busy && connectPortText.isNotBlank(),
                        filled = true,
                    )
                }

                // Manual Pair port + code fallback shown cleanly inside info toggle OR when a pair port is detected
                AnimatedVisibility(visible = showInfo || adbState.pairingPort != null) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        OutlinedTextField(
                            value = pairingPortText,
                            onValueChange = { pairingPortText = it.filter(Char::isDigit) },
                            label = { Text("Pair port") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = pairingCodeText,
                            onValueChange = { pairingCodeText = it.filter(Char::isDigit).take(6) },
                            label = { Text("Code") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        IconAction(
                            icon = WiperZIcons.LockOpen,
                            label = "Pair",
                            onClick = { onPair(pairingPortText.toIntOrNull() ?: 0, pairingCodeText) },
                            enabled = !adbState.busy && pairingPortText.isNotBlank() && pairingCodeText.length == 6,
                            tonal = true,
                        )
                    }
                }
            }
        }
    }
}
