package com.wiperz.app.core

import android.app.AppOpsManager
import android.app.usage.StorageStatsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import android.os.storage.StorageManager
import java.io.File
import java.util.zip.ZipFile
import uniffi.wiperz_core.PackageRiskInfo
import uniffi.wiperz_core.classifyPackageRisk

data class InstalledAppInfo(
    val packageName: String,
    val label: String,
    val versionName: String,
    val versionCode: Long,
    val isSystemApp: Boolean,
    val appBytes: Long,
    val dataBytes: Long,
    val cacheBytes: Long,
    val lastUsedEpochMs: Long,
    val hasMultiAbiBloat: Boolean,
    val abiCount: Int,
    val risk: PackageRiskInfo,
) {
    val totalBytes: Long get() = appBytes + dataBytes + cacheBytes
}

data class InstallerMeta(
    val packageName: String?,
    val archiveVersionCode: Long?,
    val installedVersionCode: Long?,
    val statusLabel: String,
)

object AppInventoryProvider {

    fun hasUsageStatsPermission(context: Context): Boolean {
        val appOps = context.getSystemService(AppOpsManager::class.java) ?: return false
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName,
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun getActiveLauncherPackage(context: Context): String {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val info = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return info?.activityInfo?.packageName ?: ""
    }

    fun loadInstalledApps(context: Context): List<InstalledAppInfo> {
        val pm = context.packageManager
        val activeLauncher = getActiveLauncherPackage(context)
        val usageOk = hasUsageStatsPermission(context)

        val lastUsedMap = if (usageOk) {
            val usm = context.getSystemService(UsageStatsManager::class.java)
            val now = System.currentTimeMillis()
            val stats = usm?.queryUsageStats(
                UsageStatsManager.INTERVAL_YEARLY,
                now - 365L * 86_400_000L,
                now,
            ).orEmpty()
            stats.associate { it.packageName to it.lastTimeUsed }
        } else {
            emptyMap()
        }

        val storageStats = if (usageOk) context.getSystemService(StorageStatsManager::class.java) else null
        val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)

        return apps.mapNotNull { info ->
            runCatching {
                val pkgInfo = pm.getPackageInfo(info.packageName, 0)
                val label = info.loadLabel(pm).toString()
                val isSystem = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    pkgInfo.longVersionCode
                } else {
                    @Suppress("DEPRECATION")
                    pkgInfo.versionCode.toLong()
                }
                var appBytes = runCatching { File(info.sourceDir).length() }.getOrDefault(0L)
                var dataBytes = 0L
                var cacheBytes = 0L
                if (storageStats != null) {
                    runCatching {
                        val s = storageStats.queryStatsForPackage(
                            StorageManager.UUID_DEFAULT,
                            info.packageName,
                            Process.myUserHandle(),
                        )
                        appBytes = s.appBytes
                        dataBytes = s.dataBytes
                        cacheBytes = s.cacheBytes
                    }
                }
                val abiCount = countApkAbis(info.sourceDir)
                val risk = classifyPackageRisk(info.packageName, isSystem, activeLauncher)
                InstalledAppInfo(
                    packageName = info.packageName,
                    label = label,
                    versionName = pkgInfo.versionName ?: "",
                    versionCode = versionCode,
                    isSystemApp = isSystem,
                    appBytes = appBytes,
                    dataBytes = dataBytes,
                    cacheBytes = cacheBytes,
                    lastUsedEpochMs = lastUsedMap[info.packageName] ?: 0L,
                    hasMultiAbiBloat = abiCount > 1,
                    abiCount = abiCount,
                    risk = risk,
                )
            }.getOrNull()
        }.sortedByDescending { it.totalBytes }
    }

    fun inspectInstaller(context: Context, apkPath: String): InstallerMeta {
        val pm = context.packageManager
        val archive = runCatching { pm.getPackageArchiveInfo(apkPath, 0) }.getOrNull()
            ?: return InstallerMeta(null, null, null, "Bundle / Unreadable")
        val pkgName = archive.packageName ?: return InstallerMeta(null, null, null, "Unknown")
        val archVer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            archive.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            archive.versionCode.toLong()
        }
        val installed = runCatching { pm.getPackageInfo(pkgName, 0) }.getOrNull()
        val instVer = installed?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                it.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                it.versionCode.toLong()
            }
        }
        val status = when {
            instVer == null -> "Not installed"
            instVer == archVer -> "Already installed"
            instVer > archVer -> "Older than installed"
            else -> "Newer update"
        }
        return InstallerMeta(pkgName, archVer, instVer, status)
    }

    private fun countApkAbis(sourceDir: String?): Int {
        if (sourceDir.isNullOrBlank()) return 0
        return runCatching {
            ZipFile(sourceDir).use { zip ->
                val abis = mutableSetOf<String>()
                val entries = zip.entries()
                while (entries.hasMoreElements()) {
                    val name = entries.nextElement().name
                    if (name.startsWith("lib/")) {
                        val seg = name.split('/').getOrNull(1)
                        if (!seg.isNullOrBlank()) abis.add(seg)
                    }
                }
                abis.size
            }
        }.getOrDefault(0)
    }
}
