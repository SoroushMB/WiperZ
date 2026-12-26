package com.wiperz.app.ui.components

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.wiperz.app.shizuku.BuiltInAdbState
import com.wiperz.app.theme.WiperZAmber
import com.wiperz.app.theme.WiperZEmerald

/**
 * Embedded Wireless Debugging pairing & connection panel — zero external Shizuku app required.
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

    val localNetPermission = "android.permission.ACCESS_LOCAL_NETWORK"
    val needsLocalNetPrompt = Build.VERSION.SDK_INT >= 37 &&
        ContextCompat.checkSelfPermission(context, localNetPermission) != PackageManager.PERMISSION_GRANTED
    val localNetLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) onStartDiscovery()
    }
    val triggerDiscovery = {
        if (Build.VERSION.SDK_INT >= 37 &&
            ContextCompat.checkSelfPermission(context, localNetPermission) != PackageManager.PERMISSION_GRANTED
        ) {
            localNetLauncher.launch(localNetPermission)
        } else {
            onStartDiscovery()
        }
    }

    LaunchedEffect(adbState.pairingPort) {
        adbState.pairingPort?.let { if (pairingPortText.isBlank()) pairingPortText = it.toString() }
    }
    LaunchedEffect(adbState.connectPort) {
        adbState.connectPort?.let { if (connectPortText.isBlank()) connectPortText = it.toString() }
    }
    DisposableEffect(Unit) {
        // Avoid firing Android 17's stacked local-network device pickers before the user asks for auto-detection.
        if (!needsLocalNetPrompt) {
            onStartDiscovery()
        }
        onDispose { onStopDiscovery() }
    }

    ExpressiveOledCard(
        borderColor = if (adbState.connected) WiperZEmerald.copy(alpha = 0.55f) else WiperZAmber.copy(alpha = 0.4f),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        if (adbState.connected) WiperZIcons.CheckCircle else WiperZIcons.Wifi,
                        contentDescription = null,
                        tint = if (adbState.connected) WiperZEmerald else MaterialTheme.colorScheme.primary,
                    )
                    Column {
                        Text("Built-in Wireless Debugging", style = MaterialTheme.typography.titleMedium)
                        Text(
                            adbState.statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (adbState.connected) {
                    TextButton(onClick = onDisconnect) { Text("Disconnect") }
                }
            }

            if (!adbState.connected) {
                Text(
                    "Built right into WiperZ — no separate Shizuku app needed. Follow these steps once:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "1. Turn on Wi-Fi (Wireless debugging won't start on mobile data).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        "2. Unlock Developer options (only if hidden): Settings → About phone → tap Build number 7 times.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        "3. Tap Developer Options below → toggle Wireless debugging ON (allow this network).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        "4. Tap the words \"Wireless debugging\" (not just the switch) to open its settings screen.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        "5. Put Settings and WiperZ in Split Screen so the pairing popup stays open (closing it cancels the code and changes the port).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        "6. Tap \"Pair device with pairing code\", enter its 5-digit Pair port + 6-digit code below, and tap Pair This Device. (Ports auto-fill when mDNS works; tap Rescan Ports if needed.)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        "7. Enter the separate 5-digit Connect port shown under \"IP address & Port\" on the Wireless debugging screen, then tap Connect. After a reboot, just re-enable Wireless debugging and tap Connect.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            runCatching { context.startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)) }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Open Developer Options", maxLines = 1)
                    }
                    FilledTonalButton(
                        onClick = triggerDiscovery,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (needsLocalNetPrompt) "Auto-Detect Ports" else "Rescan Ports", maxLines = 1)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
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
                        label = { Text("6-digit code") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                FilledTonalButton(
                    onClick = {
                        val port = pairingPortText.toIntOrNull() ?: 0
                        onPair(port, pairingCodeText)
                    },
                    enabled = !adbState.busy && pairingPortText.isNotBlank() && pairingCodeText.length == 6,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Pair This Device")
                }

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
                    Spacer(Modifier.width(4.dp))
                    Button(
                        onClick = {
                            val port = connectPortText.toIntOrNull() ?: 0
                            onConnect(port)
                        },
                        enabled = !adbState.busy && connectPortText.isNotBlank(),
                    ) {
                        Text("Connect")
                    }
                }
            }
        }
    }
}
