package com.wiperz.app.shizuku

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.IBinder
import com.wiperz.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku

enum class ShizukuStatus {
    NotInstalled,
    Stopped,
    PermissionDenied,
    Binding,
    Ready,
}

enum class PrivilegedProvider {
    None,
    BuiltInAdb,
    ExternalShizuku,
}

data class PrivilegedResult(val ok: Boolean, val message: String)

class ShizukuManager(private val context: Context) {

    val builtInAdb = BuiltInAdbBackend(context)

    private val _status = MutableStateFlow(ShizukuStatus.Stopped)
    val status: StateFlow<ShizukuStatus> = _status.asStateFlow()

    val adbState: StateFlow<BuiltInAdbState> = builtInAdb.state

    fun activeProvider(): PrivilegedProvider = when {
        builtInAdb.isConnected() -> PrivilegedProvider.BuiltInAdb
        service != null -> PrivilegedProvider.ExternalShizuku
        else -> PrivilegedProvider.None
    }

    fun isAnyPrivilegedReady(): Boolean = activeProvider() != PrivilegedProvider.None

    @Volatile
    private var service: IWiperZPrivilegedService? = null

    private val permissionRequestCode = 9104

    private val permissionListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == permissionRequestCode) {
                if (grantResult == PackageManager.PERMISSION_GRANTED) {
                    bindUserService()
                } else {
                    _status.value = ShizukuStatus.PermissionDenied
                }
            }
        }

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        refreshStatus()
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        service = null
        refreshStatus()
    }

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            service = if (binder != null && binder.pingBinder()) {
                IWiperZPrivilegedService.Stub.asInterface(binder)
            } else {
                null
            }
            _status.value = if (service != null) ShizukuStatus.Ready else ShizukuStatus.Stopped
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            service = null
            refreshStatus()
        }
    }

    private val userServiceArgs: Shizuku.UserServiceArgs by lazy {
        Shizuku.UserServiceArgs(ComponentName(context.packageName, WiperZUserService::class.java.name))
            .daemon(false)
            .processNameSuffix("wiperz_priv")
            .debuggable(BuildConfig.DEBUG)
            .version(BuildConfig.VERSION_CODE)
            .tag("wiperz_user_service")
    }

    fun register() {
        Shizuku.addRequestPermissionResultListener(permissionListener)
        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        refreshStatus()
    }

    fun unregister() {
        runCatching { Shizuku.removeRequestPermissionResultListener(permissionListener) }
        runCatching { Shizuku.removeBinderReceivedListener(binderReceivedListener) }
        runCatching { Shizuku.removeBinderDeadListener(binderDeadListener) }
    }

    fun isShizukuInstalled(): Boolean {
        val pm = context.packageManager
        return listOf("moe.shizuku.privileged.api", "rikka.sui").any { pkg ->
            runCatching { pm.getPackageInfo(pkg, 0) }.isSuccess
        }
    }

    fun refreshStatus() {
        val pingOk = runCatching { Shizuku.pingBinder() }.getOrDefault(false)
        if (!pingOk) {
            service = null
            _status.value = if (isShizukuInstalled()) ShizukuStatus.Stopped else ShizukuStatus.NotInstalled
            return
        }
        if (runCatching { Shizuku.isPreV11() }.getOrDefault(true)) {
            _status.value = ShizukuStatus.PermissionDenied
            return
        }
        val granted = runCatching {
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        }.getOrDefault(false)
        if (!granted) {
            _status.value = ShizukuStatus.PermissionDenied
        } else if (service != null) {
            _status.value = ShizukuStatus.Ready
        } else {
            bindUserService()
        }
    }

    fun requestPermission() {
        val pingOk = runCatching { Shizuku.pingBinder() }.getOrDefault(false)
        if (!pingOk) {
            refreshStatus()
            return
        }
        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
            bindUserService()
        } else if (!Shizuku.shouldShowRequestPermissionRationale()) {
            Shizuku.requestPermission(permissionRequestCode)
        } else {
            _status.value = ShizukuStatus.PermissionDenied
        }
    }

    fun bindUserService() {
        _status.value = ShizukuStatus.Binding
        runCatching {
            Shizuku.bindUserService(userServiceArgs, serviceConnection)
        }.onFailure {
            service = null
            _status.value = ShizukuStatus.Stopped
        }
    }

    fun requireService(): IWiperZPrivilegedService? = service

    suspend fun clearAppCache(packageName: String): PrivilegedResult =
        if (builtInAdb.isConnected()) builtInAdb.clearAppCache(packageName)
        else withService { it.clearAppCache(packageName).toResult() }

    suspend fun trimCaches(bytes: Long = 999_999_999_999L): PrivilegedResult =
        if (builtInAdb.isConnected()) builtInAdb.trimCaches(bytes)
        else withService { it.trimCaches(bytes).toResult() }

    suspend fun uninstallPackage(packageName: String, keepData: Boolean = false): PrivilegedResult =
        if (builtInAdb.isConnected()) builtInAdb.uninstallPackage(packageName, keepData)
        else withService { it.uninstallPackage(packageName, keepData).toResult() }

    suspend fun installExistingPackage(packageName: String): PrivilegedResult =
        if (builtInAdb.isConnected()) builtInAdb.installExistingPackage(packageName)
        else withService { it.installExistingPackage(packageName).toResult() }

    suspend fun compilePackage(packageName: String, mode: String = "speed-profile"): PrivilegedResult =
        if (builtInAdb.isConnected()) builtInAdb.compilePackage(packageName, mode)
        else withService { it.compilePackage(packageName, mode).toResult() }

    suspend fun runBgDexopt(): PrivilegedResult =
        if (builtInAdb.isConnected()) builtInAdb.runBgDexopt()
        else withService { it.runBgDexopt().toResult() }

    suspend fun forceStopPackage(packageName: String): PrivilegedResult =
        if (builtInAdb.isConnected()) builtInAdb.forceStopPackage(packageName)
        else withService { it.forceStopPackage(packageName).toResult() }

    suspend fun deleteScopedPath(path: String): PrivilegedResult =
        if (builtInAdb.isConnected()) builtInAdb.deleteScopedPath(path)
        else withService { it.deleteScopedPath(path).toResult() }

    suspend fun listEntries(path: String, offset: Int = 0, limit: Int = 100): Bundle? =
        if (builtInAdb.isConnected()) {
            builtInAdb.listEntries(path, offset, limit)
        } else {
            withContext(Dispatchers.IO) {
                val svc = service ?: return@withContext null
                runCatching { svc.listEntries(path, offset, limit) }.getOrNull()
            }
        }

    private suspend fun withService(block: (IWiperZPrivilegedService) -> PrivilegedResult): PrivilegedResult =
        withContext(Dispatchers.IO) {
            val svc = service ?: return@withContext PrivilegedResult(false, "Shizuku service is not connected.")
            runCatching { block(svc) }.getOrElse {
                PrivilegedResult(false, it.message ?: "Shizuku IPC failed.")
            }
        }

    private fun Bundle.toResult(): PrivilegedResult = PrivilegedResult(
        ok = getBoolean("ok", false),
        message = getString("message", ""),
    )
}
