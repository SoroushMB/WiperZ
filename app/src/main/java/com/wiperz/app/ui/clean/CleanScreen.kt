package com.wiperz.app.ui.clean

import com.wiperz.app.ui.components.WiperZIcons
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wiperz.app.ui.components.ExpressiveOledCard
import com.wiperz.app.ui.components.IconAction
import com.wiperz.app.ui.components.InfoToggleIcon
import com.wiperz.app.ui.components.RiskBadge
import uniffi.wiperz_core.AccessMode
import uniffi.wiperz_core.CleanupCandidate
import uniffi.wiperz_core.CleanupPlan
import uniffi.wiperz_core.ExecutionReport
import uniffi.wiperz_core.formatBytes

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CleanScreen(
    candidates: List<CleanupCandidate>,
    selectedPaths: Set<String>,
    dryRun: Boolean,
    mode: AccessMode,
    isBusy: Boolean,
    lastPlan: CleanupPlan?,
    lastReport: ExecutionReport?,
    onScan: () -> Unit,
    onToggleItem: (String) -> Unit,
    onToggleDryRun: (Boolean) -> Unit,
    onWhitelistPath: (String) -> Unit,
    onExecute: (executeReal: Boolean) -> Unit,
    onRequestBiometric: (title: String, subtitle: String, onConfirmed: () -> Unit) -> Unit,
) {
    var showConfirm by remember { mutableStateOf(false) }
    var showDryRunInfo by remember { mutableStateOf(false) }
    val selectedBytes = candidates
        .filter { selectedPaths.contains(it.path) }
        .fold(0uL) { acc, item -> acc + item.sizeBytes }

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
                        Text("Clean", style = MaterialTheme.typography.headlineLarge)
                        Text(
                            if (dryRun) "Dry-run ON · Preview only, zero deletions" else "Live mode · Deletes selected items",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (dryRun) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                        )
                    }
                    IconAction(
                        icon = WiperZIcons.Refresh,
                        label = "Scan",
                        onClick = onScan,
                        enabled = !isBusy,
                        tonal = true,
                    )
                }
            }

            item {
                ExpressiveOledCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Dry-run preview", style = MaterialTheme.typography.titleMedium)
                                InfoToggleIcon(
                                    expanded = showDryRunInfo,
                                    onToggle = { showDryRunInfo = !showDryRunInfo },
                                )
                            }
                            Switch(checked = dryRun, onCheckedChange = onToggleDryRun)
                        }
                        AnimatedVisibility(visible = showDryRunInfo) {
                            Text(
                                "Inspect exact paths and guardrail skips before deleting anything. Dry-runs never modify files or History totals.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            if (lastReport != null) {
                item {
                    ExpressiveOledCard(borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)) {
                        Text(
                            "Last cleanup: removed ${lastReport.deletedCount} item(s) · reclaimed ${formatBytes(lastReport.reclaimedBytes)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            if (lastPlan != null && lastPlan.dryRun) {
                item {
                    ExpressiveOledCard(borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)) {
                        Text(
                            "Dry-run summary: ${lastPlan.items.size} ready (${formatBytes(lastPlan.totalBytes)}) · ${lastPlan.skipped.size} skipped",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        lastPlan.skipped.take(3).forEach { s ->
                            Text(
                                "Skipped: ${s.path.substringAfterLast('/')} (${s.reason})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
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
                        Text("Scanning storage with Rust core…")
                    }
                }
            } else if (candidates.isEmpty()) {
                item {
                    ExpressiveOledCard {
                        Text("Nothing scanned yet", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Tap Scan to discover temp files, thumbnails, empty directories, and orphaned app folders.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            items(candidates, key = { it.path }) { item ->
                val lockedByMode = item.requiresShizuku && mode != AccessMode.FULL_SHIZUKU
                ExpressiveOledCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = selectedPaths.contains(item.path),
                            onCheckedChange = { onToggleItem(item.path) },
                            enabled = !lockedByMode,
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    item.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                RiskBadge(item.risk)
                            }
                            Text(
                                item.reason,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                item.path,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(formatBytes(item.sizeBytes), style = MaterialTheme.typography.labelMedium)
                            if (lockedByMode) {
                                Icon(
                                    WiperZIcons.Lock,
                                    contentDescription = "Requires Shizuku",
                                    tint = MaterialTheme.colorScheme.tertiary,
                                )
                            } else {
                                IconAction(
                                    icon = WiperZIcons.Shield,
                                    label = "Protect (whitelist)",
                                    onClick = { onWhitelistPath(item.path) },
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(96.dp)) }
        }

        // Expressive floating action dock positioned directly above bottom navigation bar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(formatBytes(selectedBytes), style = MaterialTheme.typography.titleLarge)
                    Text(
                        "${selectedPaths.size} selected",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconAction(
                    icon = WiperZIcons.CleaningServices,
                    label = if (dryRun) "Run Preview" else "Clean Selected",
                    onClick = {
                        if (dryRun) {
                            onExecute(false)
                        } else {
                            showConfirm = true
                        }
                    },
                    enabled = !isBusy && selectedPaths.isNotEmpty(),
                    filled = true,
                )
            }
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("Delete ${selectedPaths.size} selected item(s)?") },
            text = {
                Text("This will permanently remove ${formatBytes(selectedBytes)} from your device. Protected/whitelisted items are still skipped.")
            },
            confirmButton = {
                Button(onClick = {
                    showConfirm = false
                    onRequestBiometric(
                        "Confirm WiperZ Cleanup",
                        "Delete ${selectedPaths.size} item(s) (${formatBytes(selectedBytes)})",
                    ) {
                        onExecute(true)
                    }
                }) { Text("Delete") }
            },
            dismissButton = {
                OutlinedButton(onClick = { showConfirm = false }) { Text("Cancel") }
            },
        )
    }
}
