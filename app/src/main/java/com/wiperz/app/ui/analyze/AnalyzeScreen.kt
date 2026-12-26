package com.wiperz.app.ui.analyze

import com.wiperz.app.ui.components.WiperZIcons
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wiperz.app.ui.components.ExpressiveOledCard
import java.io.File
import uniffi.wiperz_core.DirSummary
import uniffi.wiperz_core.DuplicateGroup
import uniffi.wiperz_core.LargeFileEntry
import uniffi.wiperz_core.formatBytes

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AnalyzeScreen(
    currentPath: String,
    dirSummary: DirSummary?,
    largeFiles: List<LargeFileEntry>,
    duplicates: List<DuplicateGroup>,
    isBusy: Boolean,
    onAnalyzePath: (String) -> Unit,
    onScanLargeFiles: () -> Unit,
    onScanDuplicates: () -> Unit,
    onDeletePath: (String, ULong) -> Unit,
) {
    var tab by remember { mutableIntStateOf(0) }
    var pendingDelete by remember { mutableStateOf<Pair<String, ULong>?>(null) }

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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Analyze", style = MaterialTheme.typography.headlineLarge)
                FilledTonalButton(
                    onClick = {
                        when (tab) {
                            0 -> onAnalyzePath(currentPath)
                            1 -> onScanLargeFiles()
                            else -> onScanDuplicates()
                        }
                    },
                    enabled = !isBusy,
                ) {
                    Icon(WiperZIcons.Refresh, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Scan")
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = tab == 0,
                    onClick = { tab = 0; onAnalyzePath(currentPath) },
                    label = { Text("Folders", maxLines = 1) },
                )
                FilterChip(
                    selected = tab == 1,
                    onClick = { tab = 1; onScanLargeFiles() },
                    label = { Text("Large", maxLines = 1) },
                )
                FilterChip(
                    selected = tab == 2,
                    onClick = { tab = 2; onScanDuplicates() },
                    label = { Text("Duplicates", maxLines = 1) },
                )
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
                    Text(if (tab == 2) "BLAKE3 hashing files…" else "Analyzing storage…")
                }
            }
        }

        when (tab) {
            0 -> {
                item {
                    ExpressiveOledCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(currentPath, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                dirSummary?.let {
                                    Text(
                                        "${formatBytes(it.totalBytes)} · ${it.totalFiles} files · ${it.totalDirs} dirs",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            IconButton(onClick = {
                                val parent = File(currentPath).parent ?: return@IconButton
                                onAnalyzePath(parent)
                            }) {
                                Icon(WiperZIcons.ArrowUpward, contentDescription = "Up")
                            }
                        }
                    }
                }
                val children = dirSummary?.topChildren.orEmpty()
                val total = dirSummary?.totalBytes?.coerceAtLeast(1uL) ?: 1uL
                items(children, key = { it.path }) { entry ->
                    ExpressiveOledCard(
                        onClick = if (entry.isDir) ({ onAnalyzePath(entry.path) }) else null,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                if (entry.isDir) WiperZIcons.Folder else WiperZIcons.Description,
                                contentDescription = null,
                                tint = if (entry.isDir) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        entry.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(formatBytes(entry.sizeBytes), style = MaterialTheme.typography.labelMedium)
                                }
                                LinearWavyProgressIndicator(
                                    progress = { (entry.sizeBytes.toFloat() / total.toFloat()).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            IconButton(onClick = { pendingDelete = entry.path to entry.sizeBytes }) {
                                Icon(WiperZIcons.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            1 -> {
                items(largeFiles, key = { it.path }) { file ->
                    ExpressiveOledCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(file.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(file.path, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Text(formatBytes(file.sizeBytes), style = MaterialTheme.typography.labelMedium)
                            IconButton(onClick = { pendingDelete = file.path to file.sizeBytes }) {
                                Icon(WiperZIcons.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            else -> {
                if (duplicates.isEmpty() && !isBusy) {
                    item {
                        ExpressiveOledCard {
                            Text("No duplicate groups loaded", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Tap Scan to run two-stage BLAKE3 duplicate detection.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                items(duplicates, key = { it.hashHex }) { group ->
                    ExpressiveOledCard {
                        Text(
                            "Reclaimable: ${formatBytes(group.reclaimableBytes)} (${group.paths.size} copies)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(6.dp))
                        group.paths.forEachIndexed { idx, p ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    p,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (idx == 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                if (idx > 0) {
                                    IconButton(onClick = { pendingDelete = p to group.sizeBytes }) {
                                        Icon(WiperZIcons.Delete, contentDescription = "Delete duplicate", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(96.dp)) }
    }

    pendingDelete?.let { (path, size) ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete permanently?") },
            text = { Text("$path\n\nSize: ${formatBytes(size)}") },
            confirmButton = {
                Button(onClick = {
                    pendingDelete = null
                    onDeletePath(path, size)
                }) { Text("Delete") }
            },
            dismissButton = {
                OutlinedButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            },
        )
    }
}
