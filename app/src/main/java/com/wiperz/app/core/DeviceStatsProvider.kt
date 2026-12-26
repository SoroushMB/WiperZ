package com.wiperz.app.core

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.StatFs
import android.os.SystemClock

data class DeviceHealthSnapshot(
    val totalStorageBytes: Long = 0L,
    val usedStorageBytes: Long = 0L,
    val freeStorageBytes: Long = 0L,
    val totalRamBytes: Long = 0L,
    val usedRamBytes: Long = 0L,
    val batteryPercent: Int = 0,
    val batteryTempC: Float = 0f,
    val isCharging: Boolean = false,
    val thermalStatus: String = "Nominal",
    val uptimeMillis: Long = 0L,
    val androidVersion: String = Build.VERSION.RELEASE ?: "",
    val sdkInt: Int = Build.VERSION.SDK_INT,
)

object DeviceStatsProvider {

    fun snapshot(context: Context): DeviceHealthSnapshot {
        val dataDir = Environment.getDataDirectory()
        val stat = runCatching { StatFs(dataDir.path) }.getOrNull()
        val totalStorage = stat?.totalBytes ?: 0L
        val freeStorage = stat?.availableBytes ?: 0L
        val usedStorage = (totalStorage - freeStorage).coerceAtLeast(0L)

        val am = context.getSystemService(ActivityManager::class.java)
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val totalRam = memInfo.totalMem
        val usedRam = (totalRam - memInfo.availMem).coerceAtLeast(0L)

        val batteryIntent = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
        )
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100 / scale) else 0
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val pm = context.getSystemService(PowerManager::class.java)
        val thermal = when (pm?.currentThermalStatus) {
            PowerManager.THERMAL_STATUS_NONE -> "Nominal"
            PowerManager.THERMAL_STATUS_LIGHT -> "Light"
            PowerManager.THERMAL_STATUS_MODERATE -> "Moderate"
            PowerManager.THERMAL_STATUS_SEVERE -> "Severe"
            PowerManager.THERMAL_STATUS_CRITICAL -> "Critical"
            PowerManager.THERMAL_STATUS_EMERGENCY,
            PowerManager.THERMAL_STATUS_SHUTDOWN,
            -> "Emergency"
            else -> "Nominal"
        }

        return DeviceHealthSnapshot(
            totalStorageBytes = totalStorage,
            usedStorageBytes = usedStorage,
            freeStorageBytes = freeStorage,
            totalRamBytes = totalRam,
            usedRamBytes = usedRam,
            batteryPercent = pct,
            batteryTempC = tempTenths / 10f,
            isCharging = charging,
            thermalStatus = thermal,
            uptimeMillis = SystemClock.elapsedRealtime(),
        )
    }

    fun formatUptime(millis: Long): String {
        val totalMinutes = millis / 60_000L
        val days = totalMinutes / (60 * 24)
        val hours = (totalMinutes / 60) % 24
        val mins = totalMinutes % 60
        return when {
            days > 0 -> "${days}d ${hours}h"
            hours > 0 -> "${hours}h ${mins}m"
            else -> "${mins}m"
        }
    }
}
