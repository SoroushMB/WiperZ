package com.wiperz.app

import com.wiperz.app.ui.components.WiperZIcons
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.fragment.app.FragmentActivity
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.wiperz.app.security.BiometricGate
import com.wiperz.app.shizuku.ShizukuStatus
import com.wiperz.app.theme.WiperZTheme
import com.wiperz.app.ui.analyze.AnalyzeScreen
import com.wiperz.app.ui.apps.AppsScreen
import com.wiperz.app.ui.clean.CleanScreen
import com.wiperz.app.ui.components.WiperZAnimDurationMs
import com.wiperz.app.ui.onboarding.OnboardingScreen
import com.wiperz.app.ui.secondary.HistoryScreen
import com.wiperz.app.ui.secondary.InstallersScreen
import com.wiperz.app.ui.secondary.OptimizeScreen
import com.wiperz.app.ui.secondary.PurgeScreen
import com.wiperz.app.ui.secondary.SettingsScreen
import com.wiperz.app.ui.status.StatusScreen

private data class NavTab(val route: String, val label: String, val icon: ImageVector)

private val topTabs = listOf(
    NavTab("status", "Status", WiperZIcons.Dashboard),
    NavTab("clean", "Clean", WiperZIcons.CleaningServices),
    NavTab("analyze", "Analyze", WiperZIcons.PieChart),
    NavTab("apps", "Apps", WiperZIcons.Apps),
)

class MainActivity : FragmentActivity() {

    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)

        setContent {
            val settings by vm.settings.collectAsState()
            val shizukuStatus by vm.shizukuStatus.collectAsState()
            val adbState by vm.adbState.collectAsState()
            val health by vm.health.collectAsState()
            val isBusy by vm.isBusy.collectAsState()
            val banner by vm.statusBanner.collectAsState()
            val history by vm.history.collectAsState()

            WiperZTheme(useDynamicColor = settings.useDynamicColor) {
                val requestBiometric: (String, String, () -> Unit) -> Unit = { title, subtitle, onOk ->
                    if (settings.biometricLockEnabled) {
                        BiometricGate.confirm(
                            activity = this,
                            title = title,
                            subtitle = subtitle,
                            onSuccess = onOk,
                            onDenied = { },
                        )
                    } else {
                        onOk()
                    }
                }

                AnimatedContent(
                    targetState = settings.onboardingCompleted,
                    transitionSpec = {
                        val spec = tween<Float>(durationMillis = WiperZAnimDurationMs, easing = EaseInOut)
                        fadeIn(animationSpec = spec) togetherWith fadeOut(animationSpec = spec)
                    },
                    label = "root_onboarding_transition",
                ) { completed ->
                    if (!completed) {
                        OnboardingScreen(
                            shizukuStatus = shizukuStatus,
                            adbState = adbState,
                            onRefreshShizuku = vm::refreshShizuku,
                            onRequestShizuku = vm::requestShizukuPermission,
                            onStartAdbDiscovery = vm::startAdbDiscovery,
                            onStopAdbDiscovery = vm::stopAdbDiscovery,
                            onPairAdb = vm::pairBuiltInAdb,
                            onConnectAdb = vm::connectBuiltInAdb,
                            onDisconnectAdb = vm::disconnectBuiltInAdb,
                            onFinish = vm::completeOnboarding,
                        )
                    } else {
                        WiperZRootShell(
                            vm = vm,
                            banner = banner,
                            shizukuReady = shizukuStatus == ShizukuStatus.Ready || adbState.connected,
                            health = health,
                            settings = settings,
                            shizukuStatus = shizukuStatus,
                            adbState = adbState,
                            isBusy = isBusy,
                            history = history,
                            onRequestBiometric = requestBiometric,
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        vm.refreshHealth()
        vm.refreshShizuku()
    }
}

@Composable
private fun WiperZRootShell(
    vm: MainViewModel,
    banner: String?,
    shizukuReady: Boolean,
    health: com.wiperz.app.core.DeviceHealthSnapshot,
    settings: com.wiperz.app.data.AppSettings,
    shizukuStatus: ShizukuStatus,
    adbState: com.wiperz.app.shizuku.BuiltInAdbState,
    isBusy: Boolean,
    history: uniffi.wiperz_core.HistorySummary,
    onRequestBiometric: (String, String, () -> Unit) -> Unit,
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: "status"
    val showBottomBar = topTabs.any { it.route == currentRoute }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(banner) {
        if (!banner.isNullOrBlank()) {
            snackbarHostState.showSnackbar(banner)
            vm.clearBanner()
        }
    }

    val cleanCandidates by vm.cleanCandidates.collectAsState()
    val selectedCleanPaths by vm.selectedCleanPaths.collectAsState()
    val dryRun by vm.dryRun.collectAsState()
    val lastPlan by vm.lastPlan.collectAsState()
    val lastReport by vm.lastReport.collectAsState()
    val dirSummary by vm.dirSummary.collectAsState()
    val analyzePath by vm.analyzePath.collectAsState()
    val largeFiles by vm.largeFiles.collectAsState()
    val duplicates by vm.duplicates.collectAsState()
    val apps by vm.installedApps.collectAsState()
    val purgeItems by vm.purgeCandidates.collectAsState()
    val installerItems by vm.installerCandidates.collectAsState()
    val installerMeta by vm.installerMeta.collectAsState()
    val whitelist by vm.whitelist.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                    topTabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                if (currentRoute != tab.route) {
                                    navController.navigate(tab.route) {
                                        popUpTo("status") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            NavHost(
                navController = navController,
                startDestination = "status",
                enterTransition = { fadeIn(animationSpec = tween(WiperZAnimDurationMs, easing = EaseInOut)) },
                exitTransition = { fadeOut(animationSpec = tween(WiperZAnimDurationMs, easing = EaseInOut)) },
                popEnterTransition = { fadeIn(animationSpec = tween(WiperZAnimDurationMs, easing = EaseInOut)) },
                popExitTransition = { fadeOut(animationSpec = tween(WiperZAnimDurationMs, easing = EaseInOut)) },
            ) {
                composable("status") {
                    StatusScreen(
                        health = health,
                        mode = settings.accessMode,
                        shizukuReady = shizukuReady,
                        history = history,
                        onQuickScan = {
                            vm.scanClean()
                            navController.navigate("clean")
                        },
                        onOpenClean = { navController.navigate("clean") },
                        onOpenPurge = { navController.navigate("purge") },
                        onOpenInstallers = { navController.navigate("installers") },
                        onOpenOptimize = { navController.navigate("optimize") },
                        onOpenHistory = { navController.navigate("history") },
                        onOpenSettings = { navController.navigate("settings") },
                    )
                }
                composable("clean") {
                    CleanScreen(
                        candidates = cleanCandidates,
                        selectedPaths = selectedCleanPaths,
                        dryRun = dryRun,
                        mode = vm.effectiveMode(),
                        isBusy = isBusy,
                        lastPlan = lastPlan,
                        lastReport = lastReport,
                        onScan = vm::scanClean,
                        onToggleItem = vm::toggleCleanSelection,
                        onToggleDryRun = vm::setDryRun,
                        onWhitelistPath = { vm.addWhitelistRule(it, false, "Clean screen") },
                        onExecute = vm::buildPreviewOrExecute,
                        onRequestBiometric = onRequestBiometric,
                    )
                }
                composable("analyze") {
                    LaunchedEffect(Unit) { if (dirSummary == null) vm.analyzePath(analyzePath) }
                    AnalyzeScreen(
                        currentPath = analyzePath,
                        dirSummary = dirSummary,
                        largeFiles = largeFiles,
                        duplicates = duplicates,
                        isBusy = isBusy,
                        onAnalyzePath = vm::analyzePath,
                        onScanLargeFiles = vm::scanLargeFiles,
                        onScanDuplicates = vm::scanDuplicates,
                        onDeletePath = vm::deleteManualPath,
                    )
                }
                composable("apps") {
                    LaunchedEffect(Unit) { if (apps.isEmpty()) vm.loadApps() }
                    AppsScreen(
                        apps = apps,
                        mode = vm.effectiveMode(),
                        isBusy = isBusy,
                        onRefresh = vm::loadApps,
                        onUninstallBatchShizuku = vm::uninstallViaShizuku,
                        onClearCacheShizuku = vm::clearAppCacheShizuku,
                        onForceStopShizuku = vm::forceStopAppShizuku,
                        onCompileShizuku = vm::compileAppShizuku,
                        onRequestBiometric = onRequestBiometric,
                    )
                }
                composable("purge") {
                    PurgeScreen(
                        items = purgeItems,
                        maxAgeDays = settings.purgeMaxAgeDays,
                        includeArtifacts = settings.includeDevArtifacts,
                        onBack = { navController.popBackStack() },
                        onScan = { age, artifacts -> vm.scanPurge(settings.purgeRoots, age, artifacts) },
                        onDeleteItem = { vm.deleteCandidatesDirect(listOf(it), "Purge") },
                    )
                }
                composable("installers") {
                    InstallersScreen(
                        items = installerItems,
                        metaMap = installerMeta,
                        onBack = { navController.popBackStack() },
                        onScan = vm::scanInstallersNow,
                        onDeleteItem = { vm.deleteCandidatesDirect(listOf(it), "Remove Installer") },
                    )
                }
                composable("optimize") {
                    OptimizeScreen(
                        mode = settings.accessMode,
                        shizukuReady = shizukuReady,
                        isBusy = isBusy,
                        onBack = { navController.popBackStack() },
                        onTrimCaches = vm::trimCachesShizuku,
                        onBgDexopt = vm::runBgDexoptShizuku,
                    )
                }
                composable("history") {
                    HistoryScreen(
                        history = history,
                        shizukuReady = shizukuReady,
                        onBack = { navController.popBackStack() },
                        onRestorePackage = vm::restoreSystemApp,
                        getExportJson = vm::getExportedHistoryJson,
                    )
                }
                composable("settings") {
                    SettingsScreen(
                        settings = settings,
                        shizukuStatus = shizukuStatus,
                        adbState = adbState,
                        whitelist = whitelist,
                        onBack = { navController.popBackStack() },
                        onSetMode = vm::setAccessMode,
                        onRequestShizuku = vm::requestShizukuPermission,
                        onRefreshShizuku = vm::refreshShizuku,
                        onStartAdbDiscovery = vm::startAdbDiscovery,
                        onStopAdbDiscovery = vm::stopAdbDiscovery,
                        onPairAdb = vm::pairBuiltInAdb,
                        onConnectAdb = vm::connectBuiltInAdb,
                        onDisconnectAdb = vm::disconnectBuiltInAdb,
                        onSetDynamicColor = vm::setDynamicColor,
                        onSetBiometric = vm::setBiometricLock,
                        onAddWhitelist = { p, g -> vm.addWhitelistRule(p, g, "Settings") },
                        onRemoveWhitelist = vm::removeWhitelistRule,
                    )
                }
            }
        }
    }
}
