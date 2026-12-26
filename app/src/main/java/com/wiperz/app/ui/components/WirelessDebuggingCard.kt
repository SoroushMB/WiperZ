package com.wiperz.app.ui.components

import android.content.Intent
import android.provider.Settings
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

    LaunchedEffect(adbState.pairingPort) {
        adbState.pairingPort?.let { if (pairingPortText.isBlank()) pairingPortText = it.toString() }
    }
    LaunchedEffect(adbState.connectPort) {
        adbState.connectPort?.let { if (connectPortText.isBlank()) connectPortText = it.toString() }
    }
    DisposableEffect(Unit) {
        onStartDiscovery()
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
                    "No extra Shizuku app needed. Enable Developer options → Wireless debugging, then enter the pairing code once (or tap Connect if already paired).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        runCatching { context.startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)) }
                    }) {
                        Text("Developer Options")
                    }
                    TextButton(onClick = onStartDiscovery) { Text("Rescan Ports") }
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
