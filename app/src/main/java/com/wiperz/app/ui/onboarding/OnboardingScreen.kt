package com.wiperz.app.ui.onboarding

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.wiperz.app.R
import com.wiperz.app.core.AppInventoryProvider
import com.wiperz.app.shizuku.BuiltInAdbState
import com.wiperz.app.shizuku.ShizukuStatus
import com.wiperz.app.theme.WiperZAmber
import com.wiperz.app.theme.WiperZEmerald
import com.wiperz.app.ui.components.ExpressiveOledCard
import com.wiperz.app.ui.components.IconAction
import com.wiperz.app.ui.components.InfoToggleIcon
import com.wiperz.app.ui.components.WiperZAnimDurationMs
import com.wiperz.app.ui.components.WiperZExpandable
import com.wiperz.app.ui.components.WiperZIcons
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
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                val spec = tween<Float>(durationMillis = WiperZAnimDurationMs, easing = EaseInOut)
                fadeIn(animationSpec = spec) togetherWith fadeOut(animationSpec = spec)
            },
            label = "onboarding_step",
        ) { current ->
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
                    hasAllFiles = hasAllFiles,
                    hasUsage = hasUsage,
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
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/RikkaApps/Shizuku/releases/latest")),
                            )
                        }
                    },
                    onBack = { step = 1 },
                    onFinish = { onFinish(chosenMode) },
                )
            }
        }
    }
}

@Composable
private fun WelcomeStep(onContinue: () -> Unit) {
    var showInfo by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            InfoToggleIcon(expanded = showInfo, onToggle = { showInfo = !showInfo }, label = "About WiperZ")
        }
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
                text = "Full control over your Android device — powered by Rust.",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            WiperZExpandable(visible = showInfo) {
                ExpressiveOledCard {
                    Text(
                        "Open source (GPL-3.0) · Zero ads · Zero telemetry · Preview-first cleaning · Built for Android 17 · Embedded Google Sans Flex.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        Button(
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = MaterialTheme.shapes.large,
        ) {
            Text("Continue", style = MaterialTheme.typography.labelLarge)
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
        Text("Access level", style = MaterialTheme.typography.headlineLarge)

        ModeOptionCard(
            title = "Normal",
            subtitle = "Standard Android permissions.",
            bullets = listOf(
                "Disk analyzer, large files & BLAKE3 duplicates",
                "Shared-storage junk, thumbnails, empty dirs & installers",
                "User & system app inspector + standard uninstall",
                "History & JSON export",
            ),
            icon = WiperZIcons.Shield,
            isSelected = selected == AccessMode.NORMAL,
            onClick = { onSelect(AccessMode.NORMAL) },
        )

        ModeOptionCard(
            title = "Full Control",
            subtitle = "Built-in Wireless Debugging or Shizuku/Sui.",
            bullets = listOf(
                "Everything in Normal mode",
                "Browse & clean /Android/data & /Android/obb",
                "Trim caches & clear app caches (best-effort per OEM)",
                "Silent batch uninstall (User & System) + History restore",
                "ART bg-dexopt, compile & force-stop optimizations",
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
            Text("Continue", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun ModeOptionCard(
    title: String,
    subtitle: String,
    bullets: List<String>,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    var showInfo by remember { mutableStateOf(false) }
    val border = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val bg = if (isSelected) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainer
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = bg,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, border),
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Column {
                        Text(title, style = MaterialTheme.typography.titleLarge)
                        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InfoToggleIcon(expanded = showInfo, onToggle = { showInfo = !showInfo }, label = "Capabilities")
                    if (isSelected) {
                        Icon(WiperZIcons.CheckCircle, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            WiperZExpandable(visible = showInfo) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    bullets.forEach { b ->
                        Text("• $b", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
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
    var showShizukuInfo by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Text("Permissions", style = MaterialTheme.typography.headlineLarge)

        PermissionCard(
            title = "All Files Access",
            infoText = "Required to scan storage, find duplicates, leftover APKs, and clean junk files.",
            granted = hasAllFiles,
            onAction = onOpenAllFiles,
        )

        PermissionCard(
            title = "Usage Access",
            infoText = buildString {
                append("Optional — unlocks accurate app cache/data sizes and last-used timestamps.")
                if (!hasUsage && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    append("\n\nGreyed out on Pixel / Android 13–17? Tap Grant and touch the disabled toggle once, then open App Info → ⋮ → Allow restricted settings → confirm PIN/fingerprint.")
                }
            },
            granted = hasUsage,
            onAction = onOpenUsageAccess,
            secondaryIcon = if (!hasUsage && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) WiperZIcons.Settings else null,
            secondaryLabel = "Open App Info",
            onSecondaryAction = onOpenAppInfo,
            highlightInfo = !hasUsage && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
        )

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
                ShizukuStatus.NotInstalled -> "Not installed"
                ShizukuStatus.Stopped -> "Stopped"
                ShizukuStatus.PermissionDenied -> "Needs authorization"
                ShizukuStatus.Binding -> "Connecting…"
                ShizukuStatus.Ready -> "Connected"
            }
            ExpressiveOledCard(
                borderColor = if (ready) WiperZEmerald.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Shizuku / Sui", style = MaterialTheme.typography.titleMedium)
                            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            InfoToggleIcon(
                                expanded = showShizukuInfo,
                                onToggle = { showShizukuInfo = !showShizukuInfo },
                                label = "Shizuku info",
                            )
                            when {
                                ready -> Icon(WiperZIcons.CheckCircle, contentDescription = "Connected", tint = WiperZEmerald)
                                shizukuStatus == ShizukuStatus.NotInstalled -> IconAction(
                                    icon = WiperZIcons.Download,
                                    label = "Download Shizuku",
                                    onClick = onOpenShizukuRepo,
                                    tonal = true,
                                )
                                else -> {
                                    IconAction(icon = WiperZIcons.Download, label = "Download Shizuku", onClick = onOpenShizukuRepo)
                                    IconAction(icon = WiperZIcons.Refresh, label = "Check Shizuku", onClick = onRefreshShizuku)
                                    IconAction(icon = WiperZIcons.LockOpen, label = "Authorize Shizuku", onClick = onRequestShizuku, tonal = true)
                                }
                            }
                        }
                    }
                    WiperZExpandable(visible = showShizukuInfo) {
                        Text(
                            "Optional alternative to built-in Wireless Debugging. If Shizuku or Sui is already running, WiperZ automatically routes privileged commands through it.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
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
                Text("Enter")
            }
        }
    }
}

@Composable
private fun PermissionCard(
    title: String,
    infoText: String,
    granted: Boolean,
    onAction: () -> Unit,
    secondaryIcon: ImageVector? = null,
    secondaryLabel: String = "",
    onSecondaryAction: (() -> Unit)? = null,
    highlightInfo: Boolean = false,
) {
    var showInfo by remember { mutableStateOf(false) }
    ExpressiveOledCard(
        borderColor = when {
            granted -> WiperZEmerald.copy(alpha = 0.45f)
            highlightInfo && showInfo -> WiperZAmber.copy(alpha = 0.45f)
            else -> MaterialTheme.colorScheme.outlineVariant
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = if (granted) WiperZIcons.CheckCircle else WiperZIcons.FolderOpen,
                        contentDescription = null,
                        tint = if (granted) WiperZEmerald else MaterialTheme.colorScheme.primary,
                    )
                    Text(title, style = MaterialTheme.typography.titleMedium)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InfoToggleIcon(
                        expanded = showInfo,
                        onToggle = { showInfo = !showInfo },
                        label = "More info",
                    )
                    if (!granted) {
                        IconAction(
                            icon = WiperZIcons.LockOpen,
                            label = "Grant $title",
                            onClick = onAction,
                            tonal = true,
                        )
                    }
                }
            }
            WiperZExpandable(visible = showInfo) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        infoText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (highlightInfo) WiperZAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (secondaryIcon != null && onSecondaryAction != null) {
                        IconAction(
                            icon = secondaryIcon,
                            label = secondaryLabel,
                            onClick = onSecondaryAction,
                            tonal = true,
                        )
                    }
                }
            }
        }
    }
}
