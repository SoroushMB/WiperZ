package com.wiperz.app.ui.secondary

import com.wiperz.app.ui.components.WiperZIcons
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wiperz.app.core.InstallerMeta
import com.wiperz.app.data.AppSettings
import com.wiperz.app.shizuku.BuiltInAdbState
import com.wiperz.app.shizuku.ShizukuStatus
import com.wiperz.app.ui.components.ExpressiveOledCard
import com.wiperz.app.ui.components.WirelessDebuggingCard
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.launch
import uniffi.wiperz_core.AccessMode
import uniffi.wiperz_core.CleanupCandidate
import uniffi.wiperz_core.HistorySummary
import uniffi.wiperz_core.WhitelistRule
import uniffi.wiperz_core.formatBytes

@Composable
private fun SecondaryHeader(title: String, onBack: () -> Unit, trailing: @Composable () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(WiperZIcons.ArrowBack, contentDescription = "Back") }
            Text(title, style = MaterialTheme.typography.headlineMedium)
        }
        trailing()
    }
}

@Composable
fun PurgeScreen(
    items: List<CleanupCandidate>,
    maxAgeDays: Int,
    includeArtifacts: Boolean,
    onBack: () -> Unit,
    onScan: (Int, Boolean) -> Unit,
    onDeleteItem: (CleanupCandidate) -> Unit,
) {
    var age by remember { mutableFloatStateOf(maxAgeDays.toFloat()) }
    var artifacts by remember { mutableStateOf(includeArtifacts) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SecondaryHeader("Purge", onBack) {
                FilledTonalButton(onClick = { onScan(age.toInt(), artifacts) }) {
                    Icon(WiperZIcons.Refresh, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Scan")
                }
            }
        }
        item {
            ExpressiveOledCard {
                Text("Stale threshold: ${age.toInt()} days", style = MaterialTheme.typography.titleSmall)
                Slider(value = age, onValueChange = { age = it }, valueRange = 0f..180f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Include dev/build artifacts", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = artifacts, onCheckedChange = { artifacts = it })
                }
            }
        }
        items(items, key = { it.path }) { item ->
            ExpressiveOledCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.label, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(item.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(formatBytes(item.sizeBytes), style = MaterialTheme.typography.labelMedium)
                    IconButton(onClick = { onDeleteItem(item) }) {
                        Icon(WiperZIcons.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(48.dp)) }
    }
}

@Composable
fun InstallersScreen(
    items: List<CleanupCandidate>,
    metaMap: Map<String, InstallerMeta>,
    onBack: () -> Unit,
    onScan: () -> Unit,
    onDeleteItem: (CleanupCandidate) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SecondaryHeader("Installers", onBack) {
                FilledTonalButton(onClick = onScan) { Text("Scan") }
            }
        }
        items(items, key = { it.path }) { item ->
            val meta = metaMap[item.path]
            ExpressiveOledCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.label, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            meta?.statusLabel ?: item.reason,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(formatBytes(item.sizeBytes), style = MaterialTheme.typography.labelMedium)
                    IconButton(onClick = { onDeleteItem(item) }) {
                        Icon(WiperZIcons.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(48.dp)) }
    }
}

@Composable
fun OptimizeScreen(
    mode: AccessMode,
    shizukuReady: Boolean,
    isBusy: Boolean,
    onBack: () -> Unit,
    onTrimCaches: () -> Unit,
    onBgDexopt: () -> Unit,
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SecondaryHeader("Optimize", onBack)
        ExpressiveOledCard {
            Text("Cache Trim", style = MaterialTheme.typography.titleMedium)
            Text(
                if (mode == AccessMode.FULL_SHIZUKU && shizukuReady) {
                    "Runs `pm trim-caches` via Shizuku to ask Android to release regenerable app caches."
                } else {
                    "Requires Full (Shizuku) mode. In Normal mode, open system Storage settings."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            if (mode == AccessMode.FULL_SHIZUKU && shizukuReady) {
                Button(onClick = onTrimCaches, enabled = !isBusy) { Text("Trim Caches") }
            } else {
                OutlinedButton(onClick = {
                    runCatching { context.startActivity(Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)) }
                }) { Text("Open Storage Settings") }
            }
        }
        ExpressiveOledCard {
            Text("ART Background Dexopt", style = MaterialTheme.typography.titleMedium)
            Text(
                "Triggers `cmd package bg-dexopt-job` via Shizuku to optimize compiled app profiles.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onBgDexopt,
                enabled = !isBusy && mode == AccessMode.FULL_SHIZUKU && shizukuReady,
            ) { Text("Run bg-dexopt-job") }
        }
    }
}

@Composable
fun HistoryScreen(
    history: HistorySummary,
    shizukuReady: Boolean,
    onBack: () -> Unit,
    onRestorePackage: (String) -> Unit,
    getExportJson: suspend () -> String,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = getExportJson()
                context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SecondaryHeader("History", onBack) {
                FilledTonalButton(onClick = { exportLauncher.launch("wiperz-history.json") }) {
                    Icon(WiperZIcons.Download, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Export")
                }
            }
        }
        item {
            ExpressiveOledCard {
                Text("Total Reclaimed", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(formatBytes(history.totalReclaimedBytes), style = MaterialTheme.typography.displaySmall)
                Text(
                    "${history.totalActions} actions · ${history.totalItemsRemoved} items",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(history.entries, key = { it.id }) { entry ->
            ExpressiveOledCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(entry.action, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${DateFormat.getDateTimeInstance().format(Date(entry.timestampEpochSecs.toLong() * 1000L))} · ${entry.notes}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(formatBytes(entry.reclaimedBytes), style = MaterialTheme.typography.labelMedium)
                }
                entry.restore?.let { rec ->
                    if (rec.wasSystemApp) {
                        Spacer(Modifier.height(8.dp))
                        if (rec.restored) {
                            Text("Restored", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        } else {
                            OutlinedButton(
                                onClick = { onRestorePackage(rec.packageName) },
                                enabled = shizukuReady,
                            ) {
                                Icon(WiperZIcons.Restore, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Restore ${rec.appLabel}")
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(48.dp)) }
    }
}

@Composable
fun SettingsScreen(
    settings: AppSettings,
    shizukuStatus: ShizukuStatus,
    adbState: BuiltInAdbState,
    whitelist: List<WhitelistRule>,
    onBack: () -> Unit,
    onSetMode: (AccessMode) -> Unit,
    onRequestShizuku: () -> Unit,
    onRefreshShizuku: () -> Unit,
    onStartAdbDiscovery: () -> Unit,
    onStopAdbDiscovery: () -> Unit,
    onPairAdb: (Int, String) -> Unit,
    onConnectAdb: (Int) -> Unit,
    onDisconnectAdb: () -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetBiometric: (Boolean) -> Unit,
    onAddWhitelist: (String, Boolean) -> Unit,
    onRemoveWhitelist: (String) -> Unit,
) {
    val context = LocalContext.current
    var newRule by remember { mutableStateOf("") }
    var showLicenses by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { SecondaryHeader("Settings", onBack) }
        item {
            ExpressiveOledCard {
                Text("Access Mode", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (settings.accessMode == AccessMode.NORMAL) {
                        Button(onClick = { onSetMode(AccessMode.NORMAL) }) { Text("Normal") }
                        OutlinedButton(onClick = { onSetMode(AccessMode.FULL_SHIZUKU) }) { Text("Full (Shizuku)") }
                    } else {
                        OutlinedButton(onClick = { onSetMode(AccessMode.NORMAL) }) { Text("Normal") }
                        Button(onClick = { onSetMode(AccessMode.FULL_SHIZUKU) }) { Text("Full (Shizuku)") }
                    }
                }
                if (settings.accessMode == AccessMode.FULL_SHIZUKU) {
                    Spacer(Modifier.height(8.dp))
                    Text("Shizuku status: ${shizukuStatus.name}", style = MaterialTheme.typography.bodySmall)
                    if (shizukuStatus != ShizukuStatus.Ready) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = onRefreshShizuku) { Text("Refresh") }
                            TextButton(onClick = onRequestShizuku) { Text("Authorize") }
                        }
                    }
                }
            }
        }
        if (settings.accessMode == AccessMode.FULL_SHIZUKU) {
            item {
                WirelessDebuggingCard(
                    adbState = adbState,
                    onStartDiscovery = onStartAdbDiscovery,
                    onStopDiscovery = onStopAdbDiscovery,
                    onPair = onPairAdb,
                    onConnect = onConnectAdb,
                    onDisconnect = onDisconnectAdb,
                )
            }
        }
        item {
            ExpressiveOledCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Dynamic accent color", style = MaterialTheme.typography.titleSmall)
                        Text("Uses wallpaper accents on pure #000000 OLED black", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = settings.useDynamicColor, onCheckedChange = onSetDynamicColor)
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Biometric lock", style = MaterialTheme.typography.titleSmall)
                        Text("Require fingerprint/PIN before destructive actions", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = settings.biometricLockEnabled, onCheckedChange = onSetBiometric)
                }
            }
        }
        item {
            ExpressiveOledCard {
                Text("Whitelist", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newRule,
                        onValueChange = { newRule = it },
                        placeholder = { Text("/storage/emulated/0/Keep") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    FilledTonalButton(onClick = {
                        onAddWhitelist(newRule, newRule.contains('*'))
                        newRule = ""
                    }) { Text("Add") }
                }
                whitelist.forEach { r ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(r.pattern, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        TextButton(onClick = { onRemoveWhitelist(r.pattern) }) { Text("Remove") }
                    }
                }
            }
        }
        item {
            ExpressiveOledCard(onClick = { showLicenses = !showLicenses }) {
                Text("Open Source & Font", style = MaterialTheme.typography.titleMedium)
                Text(
                    "WiperZ: GPL-3.0-or-later · Embedded Google Sans Flex: SIL OFL 1.1",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (showLicenses) {
                    Spacer(Modifier.height(8.dp))
                    val ofl = remember {
                        runCatching {
                            context.assets.open("licenses/OFL-GoogleSansFlex.txt").bufferedReader().readText()
                        }.getOrDefault("SIL Open Font License 1.1")
                    }
                    Text(ofl.take(600) + "…", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                }
            }
        }
        item { Spacer(Modifier.height(48.dp)) }
    }
}
