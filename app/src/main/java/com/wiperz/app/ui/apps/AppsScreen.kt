package com.wiperz.app.ui.apps

import com.wiperz.app.ui.components.WiperZIcons
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wiperz.app.core.InstalledAppInfo
import com.wiperz.app.theme.WiperZAmber
import com.wiperz.app.theme.WiperZDanger
import com.wiperz.app.ui.components.ExpressiveOledCard
import com.wiperz.app.ui.components.IconAction
import com.wiperz.app.ui.components.RiskBadge
import uniffi.wiperz_core.AccessMode
import uniffi.wiperz_core.RiskTier
import uniffi.wiperz_core.formatBytes

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppsScreen(
    apps: List<InstalledAppInfo>,
    mode: AccessMode,
    isBusy: Boolean,
    onRefresh: () -> Unit,
    onUninstallBatchShizuku: (List<InstalledAppInfo>) -> Unit,
    onClearCacheShizuku: (String) -> Unit,
    onForceStopShizuku: (String) -> Unit,
    onCompileShizuku: (String) -> Unit,
    onRequestBiometric: (title: String, subtitle: String, onConfirmed: () -> Unit) -> Unit,
) {
    val context = LocalContext.current
    var filter by remember { mutableIntStateOf(0) } // 0=User, 1=System, 2=All
    var query by remember { mutableStateOf("") }
    var selectedPkgs by remember { mutableStateOf<Set<String>>(emptySet()) }
    var confirmTargets by remember { mutableStateOf<List<InstalledAppInfo>?>(null) }
    var criticalAck by remember { mutableStateOf(false) }

    val filtered = remember(apps, filter, query) {
        apps.filter { app ->
            val matchesFilter = when (filter) {
                0 -> !app.isSystemApp
                1 -> app.isSystemApp
                else -> true
            }
            val matchesQuery = query.isBlank() ||
                app.label.contains(query, ignoreCase = true) ||
                app.packageName.contains(query, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Apps", style = MaterialTheme.typography.headlineLarge)
                        Text(
                            if (mode == AccessMode.FULL_SHIZUKU) {
                                "Full control · User & System apps + restore from History"
                            } else {
                                "Normal mode · Tap uninstall for system dialog"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    FilledTonalIconButton(onClick = onRefresh, enabled = !isBusy) {
                        Icon(WiperZIcons.Refresh, contentDescription = "Refresh apps")
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search apps or packages") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = filter == 0, onClick = { filter = 0 }, label = { Text("User") })
                    FilterChip(selected = filter == 1, onClick = { filter = 1 }, label = { Text("System") })
                    FilterChip(selected = filter == 2, onClick = { filter = 2 }, label = { Text("All (${apps.size})") })
                }
            }

            if (isBusy) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LoadingIndicator()
                        Spacer(Modifier.width(12.dp))
                        Text("Inspecting installed apps…")
                    }
                }
            }

            items(filtered, key = { it.packageName }) { app ->
                val isSelected = selectedPkgs.contains(app.packageName)
                ExpressiveOledCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (mode == AccessMode.FULL_SHIZUKU) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = {
                                        val next = selectedPkgs.toMutableSet()
                                        if (!next.add(app.packageName)) next.remove(app.packageName)
                                        selectedPkgs = next
                                    },
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        app.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    RiskBadge(app.risk.risk)
                                }
                                Text(
                                    app.packageName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.outline,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    buildString {
                                        append("Total ${formatBytes(app.totalBytes.toULong())}")
                                        if (app.cacheBytes > 0) append(" · Cache ${formatBytes(app.cacheBytes.toULong())}")
                                        if (app.hasMultiAbiBloat) append(" · ${app.abiCount} ABIs")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (mode == AccessMode.FULL_SHIZUKU) {
                                IconAction(
                                    icon = WiperZIcons.CleaningServices,
                                    label = "Clear Cache",
                                    onClick = { onClearCacheShizuku(app.packageName) },
                                )
                                IconAction(
                                    icon = WiperZIcons.StopCircle,
                                    label = "Force Stop",
                                    onClick = { onForceStopShizuku(app.packageName) },
                                )
                                IconAction(
                                    icon = WiperZIcons.Speed,
                                    label = "Compile (speed-profile)",
                                    onClick = { onCompileShizuku(app.packageName) },
                                )
                                IconAction(
                                    icon = WiperZIcons.DeleteForever,
                                    label = "Uninstall",
                                    onClick = {
                                        criticalAck = false
                                        confirmTargets = listOf(app)
                                    },
                                    tint = WiperZDanger,
                                )
                            } else {
                                IconAction(
                                    icon = WiperZIcons.Info,
                                    label = "App Info",
                                    onClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${app.packageName}")),
                                            )
                                        }
                                    },
                                )
                                if (!app.isSystemApp) {
                                    IconAction(
                                        icon = WiperZIcons.DeleteForever,
                                        label = "Uninstall",
                                        onClick = {
                                            runCatching {
                                                context.startActivity(
                                                    Intent(Intent.ACTION_DELETE, Uri.parse("package:${app.packageName}")),
                                                )
                                            }
                                        },
                                        tint = WiperZDanger,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(96.dp)) }
        }

        if (mode == AccessMode.FULL_SHIZUKU && selectedPkgs.isNotEmpty()) {
            val targets = apps.filter { selectedPkgs.contains(it.packageName) }
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("${targets.size} selected", style = MaterialTheme.typography.titleMedium)
                    IconAction(
                        icon = WiperZIcons.DeleteForever,
                        label = "Batch Uninstall",
                        onClick = {
                            criticalAck = false
                            confirmTargets = targets
                        },
                        tint = WiperZDanger,
                        tonal = true,
                    )
                }
            }
        }
    }

    confirmTargets?.let { targets ->
        val hasCritical = targets.any { it.risk.risk == RiskTier.CRITICAL }
        val hasSystem = targets.any { it.isSystemApp }
        AlertDialog(
            onDismissRequest = { confirmTargets = null },
            icon = {
                Icon(
                    WiperZIcons.WarningAmber,
                    contentDescription = null,
                    tint = if (hasCritical) WiperZDanger else WiperZAmber,
                )
            },
            title = {
                Text(
                    if (hasCritical) "Critical OS Package Warning"
                    else if (hasSystem) "Uninstall System App(s)?"
                    else "Uninstall ${targets.size} App(s)?",
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    targets.forEach { t ->
                        Text("• ${t.label} (${t.packageName}) — ${t.risk.reason}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (hasSystem) {
                        Text(
                            "System apps are removed via pm uninstall --user 0. You can restore them anytime from History.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    if (hasCritical) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = criticalAck, onCheckedChange = { criticalAck = it })
                            Text(
                                "I understand this may break boot or core Android features.",
                                style = MaterialTheme.typography.labelSmall,
                                color = WiperZDanger,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !hasCritical || criticalAck,
                    colors = ButtonDefaults.buttonColors(containerColor = WiperZDanger),
                    onClick = {
                        confirmTargets = null
                        selectedPkgs = emptySet()
                        onRequestBiometric(
                            "Confirm Uninstall",
                            "Remove ${targets.size} package(s) via Shizuku",
                        ) {
                            onUninstallBatchShizuku(targets)
                        }
                    },
                ) { Text("Uninstall") }
            },
            dismissButton = {
                OutlinedButton(onClick = { confirmTargets = null }) { Text("Cancel") }
            },
        )
    }
}
