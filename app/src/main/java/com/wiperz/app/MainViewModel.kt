package com.wiperz.app

import android.app.Application
import android.content.Context
import android.os.Environment
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.wiperz.app.core.AppInventoryProvider
import com.wiperz.app.core.DeviceHealthSnapshot
import com.wiperz.app.core.DeviceStatsProvider
import com.wiperz.app.core.InstalledAppInfo
import com.wiperz.app.core.InstallerMeta
import com.wiperz.app.core.ScanForegroundService
import com.wiperz.app.data.AppSettings
import com.wiperz.app.shizuku.BuiltInAdbState
import com.wiperz.app.shizuku.ShizukuStatus
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uniffi.wiperz_core.AccessMode
import uniffi.wiperz_core.CancelToken
import uniffi.wiperz_core.CleanupCandidate
import uniffi.wiperz_core.CleanupPlan
import uniffi.wiperz_core.DirEntryInfo
import uniffi.wiperz_core.DirSummary
import uniffi.wiperz_core.DuplicateGroup
import uniffi.wiperz_core.ExecutionReport
import uniffi.wiperz_core.FileKind
import uniffi.wiperz_core.HistoryEntry
import uniffi.wiperz_core.HistorySummary
import uniffi.wiperz_core.LargeFileEntry
import uniffi.wiperz_core.RestoreRecord
import uniffi.wiperz_core.WhitelistRule
import uniffi.wiperz_core.aggregateVirtualEntries
import uniffi.wiperz_core.analyzeDirectory
import uniffi.wiperz_core.appendHistory
import uniffi.wiperz_core.buildCleanupPlan
import uniffi.wiperz_core.executeCleanupPlan
import uniffi.wiperz_core.exportHistoryJson
import uniffi.wiperz_core.findDuplicates
import uniffi.wiperz_core.findLargeFiles
import uniffi.wiperz_core.loadHistory
import uniffi.wiperz_core.loadWhitelist
import uniffi.wiperz_core.markPackageRestored
import uniffi.wiperz_core.saveWhitelist
import uniffi.wiperz_core.scanCleanupCandidates
import uniffi.wiperz_core.scanInstallers
import uniffi.wiperz_core.scanPurgeTargets

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as WiperZApp
    private val context: Context get() = app.applicationContext

    private val historyPath = File(context.filesDir, "wiperz_history.jsonl").absolutePath
    private val whitelistPath = File(context.filesDir, "wiperz_whitelist.json").absolutePath

    val settings: StateFlow<AppSettings> = app.prefs.settingsFlow.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        AppSettings(),
    )

    val shizukuStatus: StateFlow<ShizukuStatus> = app.shizuku.status
    val adbState: StateFlow<BuiltInAdbState> = app.shizuku.adbState

    private val _health = MutableStateFlow(DeviceStatsProvider.snapshot(context))
    val health: StateFlow<DeviceHealthSnapshot> = _health.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _cleanCandidates = MutableStateFlow<List<CleanupCandidate>>(emptyList())
    val cleanCandidates: StateFlow<List<CleanupCandidate>> = _cleanCandidates.asStateFlow()

    private val _selectedCleanPaths = MutableStateFlow<Set<String>>(emptySet())
    val selectedCleanPaths: StateFlow<Set<String>> = _selectedCleanPaths.asStateFlow()

    private val _dryRun = MutableStateFlow(true)
    val dryRun: StateFlow<Boolean> = _dryRun.asStateFlow()

    private val _lastPlan = MutableStateFlow<CleanupPlan?>(null)
    val lastPlan: StateFlow<CleanupPlan?> = _lastPlan.asStateFlow()

    private val _lastReport = MutableStateFlow<ExecutionReport?>(null)
    val lastReport: StateFlow<ExecutionReport?> = _lastReport.asStateFlow()

    private val _dirSummary = MutableStateFlow<DirSummary?>(null)
    val dirSummary: StateFlow<DirSummary?> = _dirSummary.asStateFlow()

    private val _analyzePath = MutableStateFlow(defaultStorageRoot())
    val analyzePath: StateFlow<String> = _analyzePath.asStateFlow()

    private val _largeFiles = MutableStateFlow<List<LargeFileEntry>>(emptyList())
    val largeFiles: StateFlow<List<LargeFileEntry>> = _largeFiles.asStateFlow()

    private val _duplicates = MutableStateFlow<List<DuplicateGroup>>(emptyList())
    val duplicates: StateFlow<List<DuplicateGroup>> = _duplicates.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    private val _purgeCandidates = MutableStateFlow<List<CleanupCandidate>>(emptyList())
    val purgeCandidates: StateFlow<List<CleanupCandidate>> = _purgeCandidates.asStateFlow()

    private val _installerCandidates = MutableStateFlow<List<CleanupCandidate>>(emptyList())
    val installerCandidates: StateFlow<List<CleanupCandidate>> = _installerCandidates.asStateFlow()

    private val _installerMeta = MutableStateFlow<Map<String, InstallerMeta>>(emptyMap())
    val installerMeta: StateFlow<Map<String, InstallerMeta>> = _installerMeta.asStateFlow()

    private val _whitelist = MutableStateFlow<List<WhitelistRule>>(emptyList())
    val whitelist: StateFlow<List<WhitelistRule>> = _whitelist.asStateFlow()

    private val _history = MutableStateFlow(HistorySummary(0uL, 0uL, 0uL, emptyList()))
    val history: StateFlow<HistorySummary> = _history.asStateFlow()

    private var activeCancelToken: CancelToken? = null

    init {
        refreshHealth()
        loadLocalStores()
    }

    fun defaultStorageRoot(): String =
        Environment.getExternalStorageDirectory()?.absolutePath ?: "/storage/emulated/0"

    fun effectiveMode(): AccessMode {
        return if (
            settings.value.accessMode == AccessMode.FULL_SHIZUKU &&
            app.shizuku.isAnyPrivilegedReady()
        ) {
            AccessMode.FULL_SHIZUKU
        } else {
            AccessMode.NORMAL
        }
    }

    fun startAdbDiscovery() {
        app.shizuku.builtInAdb.startDiscovery()
    }

    fun stopAdbDiscovery() {
        app.shizuku.builtInAdb.stopDiscovery()
    }

    fun pairBuiltInAdb(port: Int, code: String) {
        viewModelScope.launch {
            val res = app.shizuku.builtInAdb.pair(port, code)
            _statusBanner.value = res.message
        }
    }

    fun connectBuiltInAdb(port: Int) {
        viewModelScope.launch {
            val res = app.shizuku.builtInAdb.connect(port)
            _statusBanner.value = res.message
        }
    }

    fun disconnectBuiltInAdb() {
        viewModelScope.launch {
            app.shizuku.builtInAdb.disconnect()
            _statusBanner.value = "Wireless Debugging disconnected"
        }
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun refreshHealth() {
        _health.value = DeviceStatsProvider.snapshot(context)
    }

    fun refreshShizuku() {
        app.shizuku.refreshStatus()
    }

    fun requestShizukuPermission() {
        app.shizuku.requestPermission()
    }

    fun completeOnboarding(mode: AccessMode) {
        viewModelScope.launch {
            app.prefs.completeOnboarding(mode)
            if (mode == AccessMode.FULL_SHIZUKU) {
                app.shizuku.refreshStatus()
            }
        }
    }

    fun setAccessMode(mode: AccessMode) {
        viewModelScope.launch {
            app.prefs.setAccessMode(mode)
            if (mode == AccessMode.FULL_SHIZUKU) {
                app.shizuku.refreshStatus()
            }
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { app.prefs.setDynamicColor(enabled) }
    }

    fun setBiometricLock(enabled: Boolean) {
        viewModelScope.launch { app.prefs.setBiometricLock(enabled) }
    }

    fun setDryRun(enabled: Boolean) {
        _dryRun.value = enabled
    }

    fun toggleCleanSelection(path: String) {
        val current = _selectedCleanPaths.value.toMutableSet()
        if (!current.add(path)) current.remove(path)
        _selectedCleanPaths.value = current
    }

    fun selectAllSafeClean() {
        _selectedCleanPaths.value = _cleanCandidates.value
            .filter { it.autoSelected }
            .map { it.path }
            .toSet()
    }

    fun cancelActiveTask() {
        activeCancelToken?.cancel()
        ScanForegroundService.stopOp(context)
        _isBusy.value = false
    }

    private fun loadLocalStores() {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { loadWhitelist(whitelistPath) }.onSuccess { _whitelist.value = it }
            runCatching { loadHistory(historyPath) }.onSuccess { _history.value = it }
        }
    }

    fun addWhitelistRule(pattern: String, isGlob: Boolean, note: String = "") {
        val trimmed = pattern.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            val updated = _whitelist.value + WhitelistRule(trimmed, isGlob, note)
            runCatching { saveWhitelist(whitelistPath, updated) }.onSuccess {
                _whitelist.value = updated
                _statusBanner.value = "Added to whitelist"
            }
        }
    }

    fun removeWhitelistRule(pattern: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = _whitelist.value.filterNot { it.pattern == pattern }
            runCatching { saveWhitelist(whitelistPath, updated) }.onSuccess {
                _whitelist.value = updated
            }
        }
    }

    fun scanClean() {
        if (_isBusy.value) return
        val token = CancelToken()
        activeCancelToken = token
        _isBusy.value = true
        _lastReport.value = null
        viewModelScope.launch {
            val root = defaultStorageRoot()
            val candidates = withContext(Dispatchers.IO) {
                val installed = context.packageManager.getInstalledPackages(0).map { it.packageName }
                scanCleanupCandidates(listOf(root), installed, token)
            }
            _cleanCandidates.value = candidates
            _selectedCleanPaths.value = candidates
                .filter { it.autoSelected && (!it.requiresShizuku || effectiveMode() == AccessMode.FULL_SHIZUKU) }
                .map { it.path }
                .toSet()
            _isBusy.value = false
            activeCancelToken = null
        }
    }

    fun buildPreviewOrExecute(executeReal: Boolean) {
        val candidates = _cleanCandidates.value
        val selected = _selectedCleanPaths.value.toList()
        if (selected.isEmpty()) {
            _statusBanner.value = "Select at least one item first."
            return
        }
        val mode = effectiveMode()
        val dry = !executeReal
        viewModelScope.launch {
            val plan = withContext(Dispatchers.IO) {
                buildCleanupPlan(candidates, selected, _whitelist.value, mode, dry)
            }
            _lastPlan.value = plan
            if (dry) {
                _statusBanner.value = "Preview ready: ${plan.items.size} items (${plan.skipped.size} skipped)."
                return@launch
            }
            _isBusy.value = true
            ScanForegroundService.startOp(context, "WiperZ Cleaning", "${plan.items.size} items") {
                cancelActiveTask()
            }
            val report = withContext(Dispatchers.IO) {
                executeCleanupPlan(plan, listOf(defaultStorageRoot()))
            }
            var shizukuDeleted = 0uL
            var shizukuBytes = 0uL
            var shizukuFailed = 0uL
            if (mode == AccessMode.FULL_SHIZUKU) {
                for (item in plan.items.filter { it.requiresShizuku }) {
                    val res = app.shizuku.deleteScopedPath(item.path)
                    if (res.ok) {
                        shizukuDeleted += 1uL
                        shizukuBytes += item.sizeBytes
                    } else {
                        shizukuFailed += 1uL
                    }
                }
            }
            val totalDeleted = report.deletedCount + shizukuDeleted
            val totalFailed = report.failedCount + shizukuFailed
            val totalBytes = report.reclaimedBytes + shizukuBytes
            val merged = report.copy(
                deletedCount = totalDeleted,
                failedCount = totalFailed,
                reclaimedBytes = totalBytes,
            )
            _lastReport.value = merged
            withContext(Dispatchers.IO) {
                runCatching {
                    appendHistory(
                        historyPath,
                        HistoryEntry(
                            id = UUID.randomUUID().toString(),
                            timestampEpochSecs = merged.timestampEpochSecs,
                            action = "Clean",
                            mode = mode,
                            itemCount = totalDeleted,
                            failedCount = totalFailed,
                            reclaimedBytes = totalBytes,
                            notes = if (plan.skipped.isNotEmpty()) "${plan.skipped.size} skipped by guardrails" else "Completed",
                            restore = null,
                        ),
                    )
                    _history.value = loadHistory(historyPath)
                }
            }
            ScanForegroundService.stopOp(context)
            _isBusy.value = false
            refreshHealth()
            scanClean()
        }
    }

    fun analyzePath(path: String = _analyzePath.value) {
        activeCancelToken?.cancel()
        val token = CancelToken()
        activeCancelToken = token
        _analyzePath.value = path
        _isBusy.value = true
        viewModelScope.launch {
            val isRestrictedAndroidDir = path.contains("/Android/data") || path.contains("/Android/obb")
            val summary = if (isRestrictedAndroidDir && effectiveMode() == AccessMode.FULL_SHIZUKU) {
                val bundle = app.shizuku.listEntries(path, 0, 200)
                val entries = bundle?.getParcelableArrayList<android.os.Bundle>("entries").orEmpty().map { b ->
                    val entryPath = b.getString("path", "")
                    DirEntryInfo(
                        path = entryPath,
                        name = b.getString("name", ""),
                        isDir = b.getBoolean("isDir", false),
                        sizeBytes = b.getLong("size", 0L).toULong(),
                        modifiedEpochSecs = b.getLong("mtime", 0L).toULong(),
                        childCount = 0uL,
                        fileKind = FileKind.OTHER,
                    )
                }
                withContext(Dispatchers.IO) { aggregateVirtualEntries(path, entries) }
            } else {
                withContext(Dispatchers.IO) { analyzeDirectory(path, 80u, token) }
            }
            _dirSummary.value = summary
            _isBusy.value = false
        }
    }

    fun scanLargeFiles() {
        activeCancelToken?.cancel()
        val token = CancelToken()
        activeCancelToken = token
        _isBusy.value = true
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                findLargeFiles(listOf(defaultStorageRoot()), (10L * 1024L * 1024L).toULong(), 100u, token)
            }
            _largeFiles.value = res
            _isBusy.value = false
        }
    }

    fun scanDuplicates() {
        activeCancelToken?.cancel()
        val token = CancelToken()
        activeCancelToken = token
        _isBusy.value = true
        ScanForegroundService.startOp(context, "WiperZ Duplicate Scan", "Hashing files with BLAKE3…") {
            cancelActiveTask()
        }
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                findDuplicates(listOf(defaultStorageRoot()), (512L * 1024L).toULong(), 50u, token)
            }
            _duplicates.value = res
            ScanForegroundService.stopOp(context)
            _isBusy.value = false
        }
    }

    fun deleteManualPath(path: String, sizeBytes: ULong) {
        viewModelScope.launch {
            val ok = if (effectiveMode() == AccessMode.FULL_SHIZUKU &&
                (path.contains("/Android/data") || path.contains("/Android/obb"))
            ) {
                app.shizuku.deleteScopedPath(path).ok
            } else {
                withContext(Dispatchers.IO) {
                    val f = File(path)
                    if (f.isDirectory) f.deleteRecursively() else f.delete()
                }
            }
            if (ok) {
                withContext(Dispatchers.IO) {
                    runCatching {
                        appendHistory(
                            historyPath,
                            HistoryEntry(
                                id = UUID.randomUUID().toString(),
                                timestampEpochSecs = (System.currentTimeMillis() / 1000L).toULong(),
                                action = "Manual Delete",
                                mode = effectiveMode(),
                                itemCount = 1uL,
                                failedCount = 0uL,
                                reclaimedBytes = sizeBytes,
                                notes = path,
                                restore = null,
                            ),
                        )
                        _history.value = loadHistory(historyPath)
                    }
                }
                _statusBanner.value = "Deleted ${File(path).name}"
                analyzePath(_analyzePath.value)
                refreshHealth()
            } else {
                _statusBanner.value = "Could not delete ${File(path).name}"
            }
        }
    }

    fun loadApps() {
        _isBusy.value = true
        viewModelScope.launch {
            val list = withContext(Dispatchers.IO) { AppInventoryProvider.loadInstalledApps(context) }
            _installedApps.value = list
            _isBusy.value = false
        }
    }

    fun uninstallViaShizuku(apps: List<InstalledAppInfo>) {
        if (apps.isEmpty()) return
        viewModelScope.launch {
            _isBusy.value = true
            var okCount = 0
            var failCount = 0
            for (target in apps) {
                val res = app.shizuku.uninstallPackage(target.packageName, keepData = false)
                if (res.ok) {
                    okCount += 1
                    withContext(Dispatchers.IO) {
                        runCatching {
                            appendHistory(
                                historyPath,
                                HistoryEntry(
                                    id = UUID.randomUUID().toString(),
                                    timestampEpochSecs = (System.currentTimeMillis() / 1000L).toULong(),
                                    action = if (target.isSystemApp) "Uninstall System App" else "Uninstall App",
                                    mode = AccessMode.FULL_SHIZUKU,
                                    itemCount = 1uL,
                                    failedCount = 0uL,
                                    reclaimedBytes = target.totalBytes.toULong(),
                                    notes = target.label,
                                    restore = if (target.isSystemApp) {
                                        RestoreRecord(
                                            packageName = target.packageName,
                                            appLabel = target.label,
                                            wasSystemApp = true,
                                            restored = false,
                                        )
                                    } else {
                                        null
                                    },
                                ),
                            )
                        }
                    }
                } else {
                    failCount += 1
                }
            }
            withContext(Dispatchers.IO) {
                runCatching { _history.value = loadHistory(historyPath) }
            }
            _statusBanner.value = "Uninstalled $okCount app(s)" + if (failCount > 0) " · $failCount failed" else ""
            _isBusy.value = false
            loadApps()
        }
    }

    fun restoreSystemApp(packageName: String) {
        viewModelScope.launch {
            val res = app.shizuku.installExistingPackage(packageName)
            if (res.ok) {
                withContext(Dispatchers.IO) {
                    runCatching {
                        markPackageRestored(historyPath, packageName)
                        _history.value = loadHistory(historyPath)
                    }
                }
                _statusBanner.value = "Restored $packageName"
                loadApps()
            } else {
                _statusBanner.value = "Restore failed: ${res.message}"
            }
        }
    }

    fun clearAppCacheShizuku(packageName: String) {
        viewModelScope.launch {
            val res = app.shizuku.clearAppCache(packageName)
            _statusBanner.value = if (res.ok) res.message else "Cache clear: ${res.message}"
            loadApps()
        }
    }

    fun forceStopAppShizuku(packageName: String) {
        viewModelScope.launch {
            val res = app.shizuku.forceStopPackage(packageName)
            _statusBanner.value = res.message
        }
    }

    fun compileAppShizuku(packageName: String) {
        viewModelScope.launch {
            val res = app.shizuku.compilePackage(packageName, "speed-profile")
            _statusBanner.value = res.message
        }
    }

    fun trimCachesShizuku() {
        viewModelScope.launch {
            _isBusy.value = true
            val res = app.shizuku.trimCaches()
            _statusBanner.value = res.message
            _isBusy.value = false
            refreshHealth()
        }
    }

    fun runBgDexoptShizuku() {
        viewModelScope.launch {
            _isBusy.value = true
            ScanForegroundService.startOp(context, "WiperZ Optimize", "Running bg-dexopt-job…") {
                cancelActiveTask()
            }
            val res = app.shizuku.runBgDexopt()
            ScanForegroundService.stopOp(context)
            _statusBanner.value = res.message
            _isBusy.value = false
        }
    }

    fun scanPurge(roots: Set<String> = settings.value.purgeRoots, maxAgeDays: Int = settings.value.purgeMaxAgeDays, includeArtifacts: Boolean = settings.value.includeDevArtifacts) {
        val scanRoots = if (roots.isEmpty()) listOf(File(defaultStorageRoot(), "Download").absolutePath) else roots.toList()
        val token = CancelToken()
        activeCancelToken = token
        _isBusy.value = true
        viewModelScope.launch {
            app.prefs.setPurgeConfig(roots, maxAgeDays, includeArtifacts)
            val res = withContext(Dispatchers.IO) {
                scanPurgeTargets(scanRoots, maxAgeDays.toULong(), includeArtifacts, token)
            }
            _purgeCandidates.value = res
            _isBusy.value = false
        }
    }

    fun scanInstallersNow() {
        val token = CancelToken()
        activeCancelToken = token
        _isBusy.value = true
        viewModelScope.launch {
            val root = defaultStorageRoot()
            val list = withContext(Dispatchers.IO) { scanInstallers(listOf(root), token) }
            val meta = withContext(Dispatchers.IO) {
                list.associate { it.path to AppInventoryProvider.inspectInstaller(context, it.path) }
            }
            _installerCandidates.value = list
            _installerMeta.value = meta
            _isBusy.value = false
        }
    }

    fun deleteCandidatesDirect(items: List<CleanupCandidate>, actionLabel: String) {
        if (items.isEmpty()) return
        viewModelScope.launch {
            val plan = withContext(Dispatchers.IO) {
                buildCleanupPlan(items, items.map { it.path }, _whitelist.value, effectiveMode(), false)
            }
            val report = withContext(Dispatchers.IO) {
                executeCleanupPlan(plan, listOf(defaultStorageRoot()))
            }
            withContext(Dispatchers.IO) {
                runCatching {
                    appendHistory(
                        historyPath,
                        HistoryEntry(
                            id = UUID.randomUUID().toString(),
                            timestampEpochSecs = report.timestampEpochSecs,
                            action = actionLabel,
                            mode = effectiveMode(),
                            itemCount = report.deletedCount,
                            failedCount = report.failedCount,
                            reclaimedBytes = report.reclaimedBytes,
                            notes = "Removed ${report.deletedCount} item(s)",
                            restore = null,
                        ),
                    )
                    _history.value = loadHistory(historyPath)
                }
            }
            _statusBanner.value = "Removed ${report.deletedCount} item(s)"
            refreshHealth()
        }
    }

    suspend fun getExportedHistoryJson(): String = withContext(Dispatchers.IO) {
        runCatching { exportHistoryJson(historyPath) }.getOrDefault("{}")
    }
}
