package com.wiperz.app.ui.onboarding

import com.wiperz.app.ui.components.WiperZIcons
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.res.painterResource
import com.wiperz.app.R
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.wiperz.app.core.AppInventoryProvider
import com.wiperz.app.shizuku.BuiltInAdbState
import com.wiperz.app.shizuku.ShizukuStatus
import com.wiperz.app.theme.WiperZAmber
import com.wiperz.app.theme.WiperZEmerald
import com.wiperz.app.ui.components.ExpressiveOledCard
import com.wiperz.app.ui.components.WirelessDebuggingCard
import uniffi.wiperz_core.AccessMode

@Composable
fun OnboardingScreen(
    shizukuStatus: ShizukuStatus,
    adbState: BuiltInAdbState,
    onRefreshShizuku: () -> Unit,
    onRequestShizuku: () -> Unit,
    onStartAdbDiscovery: () -> Unit,
    onStopAdbDiscovery: () -> Unit,
    onPairAdb: (Int, String) -> Unit,
    onConnectAdb: (Int) -> Unit,
    onDisconnectAdb: () -> Unit,
    onFinish: (AccessMode) -> Unit,
) {
    val context = LocalContext.current
    var step by remember { mutableIntStateOf(0) }
    var chosenMode by remember { mutableStateOf(AccessMode.NORMAL) }
    var resumeTick by remember { mutableIntStateOf(0) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        resumeTick += 1
    }

    val hasAllFiles = remember(resumeTick) {
        Build.VERSION.SDK_INT < Build.VERSION_CODES.R || Environment.isExternalStorageManager()
    }
    val hasUsage = remember(resumeTick) {
        AppInventoryProvider.hasUsageStatsPermission(context)
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
        color = MaterialTheme.colorScheme.background,
    ) {
        AnimatedContent(targetState = step, label = "onboarding_step") { current ->
            when (current) {
                0 -> WelcomeStep(onContinue = { step = 1 })
                1 -> AccessModePickerStep(
                    selected = chosenMode,
                    onSelect = { chosenMode = it },
                    onContinue = { step = 2 },
                )
                else -> PermissionSetupStep(
                    mode = chosenMode,
                    shizukuStatus = shizukuStatus,
                    adbState = adbState,
                    onOpenAllFiles = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            runCatching {
                                context.startActivity(
                                    Intent(
                                        Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                        Uri.parse("package:${context.packageName}"),
                                    ),
                                )
                            }.onFailure {
                                context.startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
                            }
                        }
                    },
                    onOpenUsageAccess = {
                        runCatching {
                            context.startActivity(
                                Intent(
                                    Settings.ACTION_USAGE_ACCESS_SETTINGS,
                                    Uri.parse("package:${context.packageName}"),
                                ),
                            )
                        }.onFailure {
                            runCatching {
                                context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                            }
                        }
                    },
                    onOpenAppInfo = {
                        runCatching {
                            context.startActivity(
                                Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.parse("package:${context.packageName}"),
                                ),
                            )
                        }
                    },
                    onRefreshShizuku = onRefreshShizuku,
                    onRequestShizuku = onRequestShizuku,
                    onStartAdbDiscovery = onStartAdbDiscovery,
                    onStopAdbDiscovery = onStopAdbDiscovery,
                    onPairAdb = onPairAdb,
                    onConnectAdb = onConnectAdb,
                    onDisconnectAdb = onDisconnectAdb,
                    onOpenShizukuRepo = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://shizuku.rikka.app/")),
                            )
                        }
                    },
                    hasAllFiles = hasAllFiles,
                    hasUsage = hasUsage,
                    onBack = { step = 1 },
                    onFinish = { onFinish(chosenMode) },
                )
            }
        }
    }
}

@Composable
private fun WelcomeStep(onContinue: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Spacer(Modifier.height(24.dp))
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.size(76.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = "WiperZ icon",
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Text(
                text = "WiperZ",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "Full control over your Android storage, caches, user apps, and system apps — powered by Rust.",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            ExpressiveOledCard {
                Text(
                    "Open source (GPL-3.0) · Zero ads · Zero telemetry · Preview-first cleaning · Built for Android 17.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Button(
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = MaterialTheme.shapes.large,
        ) {
            Text("Choose Access Level", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun AccessModePickerStep(
    selected: AccessMode,
    onSelect: (AccessMode) -> Unit,
    onContinue: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Text("Pick your access level", style = MaterialTheme.typography.headlineLarge)
        Text(
            "You stay in charge and can switch modes anytime in Settings.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        ModeOptionCard(
            title = "Normal",
            subtitle = "Works immediately with standard Android permissions. No extra apps needed.",
            bullets = listOf(
                "Analyze disk space, large files & BLAKE3 duplicates",
                "Clean shared-storage junk, thumbnails, empty dirs & installers",
                "Inspect user & system apps and launch standard uninstall",
                "Cleanup history & JSON export",
            ),
            icon = WiperZIcons.Shield,
            isSelected = selected == AccessMode.NORMAL,
            onClick = { onSelect(AccessMode.NORMAL) },
        )

        ModeOptionCard(
            title = "Full Control",
            subtitle = "Built-in Wireless Debugging (no extra app needed) or optional external Shizuku/Sui.",
            bullets = listOf(
                "Everything in Normal mode",
                "Browse & clean /Android/data & /Android/obb",
                "Trim caches & clear app caches (best-effort per OEM)",
                "Silent batch uninstall for User & System apps + History restore",
                "Run bg-dexopt, app compile & force-stop optimizations",
            ),
            icon = WiperZIcons.LockOpen,
            isSelected = selected == AccessMode.FULL_SHIZUKU,
            onClick = { onSelect(AccessMode.FULL_SHIZUKU) },
        )

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = MaterialTheme.shapes.large,
        ) {
            Text(
                if (selected == AccessMode.FULL_SHIZUKU) "Set up Full Control" else "Set up Normal Mode",
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun ModeOptionCard(
    title: String,
    subtitle: String,
    bullets: List<String>,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val border = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val bg = if (isSelected) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainer
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = bg,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, border),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(icon, contentDescription = null, tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(title, style = MaterialTheme.typography.titleLarge)
                }
                if (isSelected) {
                    Icon(WiperZIcons.CheckCircle, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                }
            }
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                bullets.forEach { b ->
                    Text("• $b", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
private fun PermissionSetupStep(
    mode: AccessMode,
    shizukuStatus: ShizukuStatus,
    adbState: BuiltInAdbState,
    hasAllFiles: Boolean,
    hasUsage: Boolean,
    onOpenAllFiles: () -> Unit,
    onOpenUsageAccess: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onRefreshShizuku: () -> Unit,
    onRequestShizuku: () -> Unit,
    onStartAdbDiscovery: () -> Unit,
    onStopAdbDiscovery: () -> Unit,
    onPairAdb: (Int, String) -> Unit,
    onConnectAdb: (Int) -> Unit,
    onDisconnectAdb: () -> Unit,
    onOpenShizukuRepo: () -> Unit,
    onBack: () -> Unit,
    onFinish: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Text("Grant permissions", style = MaterialTheme.typography.headlineLarge)
        Text(
            "You can skip optional steps and finish setup later from Settings.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        PermissionCard(
            title = "All Files Access",
            description = "Required to scan storage, find duplicates, leftover APKs, and clean junk files.",
            granted = hasAllFiles,
            actionLabel = if (hasAllFiles) "Granted" else "Grant",
            onAction = onOpenAllFiles,
        )

        PermissionCard(
            title = "Usage Access (Optional)",
            description = "Unlocks accurate app cache/data sizes and last-used timestamps.",
            granted = hasUsage,
            actionLabel = if (hasUsage) "Granted" else "Grant",
            onAction = onOpenUsageAccess,
        )

        if (!hasUsage && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ExpressiveOledCard(borderColor = WiperZAmber.copy(alpha = 0.4f)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Toggle greyed out on Pixel / Android 13–17?",
                        style = MaterialTheme.typography.titleSmall,
                        color = WiperZAmber,
                    )
                    Text(
                        "Android restricts special permissions for sideloaded APKs:\n" +
                            "1. Tap Grant above and try tapping the greyed-out toggle once (this unlocks the hidden menu option).\n" +
                            "2. Tap App Info below → tap ⋮ (top-right) → Allow restricted settings → confirm PIN/fingerprint.\n" +
                            "3. Return here and tap Grant again to enable Usage Access.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(onClick = onOpenAppInfo) {
                        Text("Open App Info")
                    }
                }
            }
        }

        if (mode == AccessMode.FULL_SHIZUKU) {
            WirelessDebuggingCard(
                adbState = adbState,
                onStartDiscovery = onStartAdbDiscovery,
                onStopDiscovery = onStopAdbDiscovery,
                onPair = onPairAdb,
                onConnect = onConnectAdb,
                onDisconnect = onDisconnectAdb,
            )

            val ready = shizukuStatus == ShizukuStatus.Ready
            val label = when (shizukuStatus) {
                ShizukuStatus.NotInstalled -> "Optional: external Shizuku app not installed"
                ShizukuStatus.Stopped -> "Shizuku installed but stopped"
                ShizukuStatus.PermissionDenied -> "Grant Shizuku"
                ShizukuStatus.Binding -> "Connecting…"
                ShizukuStatus.Ready -> "External Shizuku connected"
            }
            ExpressiveOledCard(
                borderColor = if (ready) WiperZEmerald.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("External Shizuku / Sui (Optional)", style = MaterialTheme.typography.titleMedium)
                            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (ready) {
                            Icon(WiperZIcons.CheckCircle, contentDescription = null, tint = WiperZEmerald)
                        }
                    }
                    if (!ready) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        ) {
                            if (shizukuStatus == ShizukuStatus.NotInstalled) {
                                OutlinedButton(onClick = onOpenShizukuRepo) { Text("Get Shizuku") }
                            } else {
                                OutlinedButton(onClick = onRefreshShizuku) { Text("Check") }
                                FilledTonalButton(onClick = onRequestShizuku) { Text("Authorize") }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp),
                shape = MaterialTheme.shapes.large,
            ) {
                Text("Back")
            }
            Button(
                onClick = onFinish,
                modifier = Modifier
                    .weight(1.5f)
                    .height(54.dp),
                shape = MaterialTheme.shapes.large,
            ) {
                Text("Enter WiperZ")
            }
        }
    }
}

@Composable
private fun PermissionCard(
    title: String,
    description: String,
    granted: Boolean,
    actionLabel: String,
    onAction: () -> Unit,
) {
    ExpressiveOledCard(
        borderColor = if (granted) WiperZEmerald.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = if (granted) WiperZIcons.CheckCircle else WiperZIcons.FolderOpen,
                    contentDescription = null,
                    tint = if (granted) WiperZEmerald else MaterialTheme.colorScheme.primary,
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                FilledTonalButton(onClick = onAction, enabled = !granted) {
                    Text(actionLabel)
                }
            }
        }
    }
}
