package com.wiperz.app.shizuku

import android.content.Context
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.os.Process
import androidx.annotation.Keep
import java.io.File
import kotlin.system.exitProcess

/**
 * Runs inside the Shizuku/Sui UserService process (typically UID 2000 shell).
 * Exposes narrow, validated operations only — never an arbitrary execShell(String).
 */
class WiperZUserService @Keep constructor(@Suppress("UNUSED_PARAMETER") context: Context? = null) :
    IWiperZPrivilegedService.Stub() {

    @Keep
    constructor() : this(null)

    private val packageRegex = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
    private val allowedCompileModes = setOf("speed-profile", "speed", "verify", "everything", "quicken")
    private val allowedPathPrefixes = listOf("/storage/", "/sdcard/", "/mnt/media_rw/")

    override fun destroy() {
        exitProcess(0)
    }

    override fun getUid(): Int = Process.myUid()

    override fun listEntries(path: String, offset: Int, limit: Int): Bundle {
        val out = Bundle()
        if (!isAllowedPath(path)) {
            return errBundle("Rejected path: $path")
        }
        return runCatching {
            val dir = File(path)
            val all = dir.listFiles()?.sortedBy { it.name.lowercase() } ?: emptyList()
            val safeOffset = offset.coerceAtLeast(0).coerceAtMost(all.size)
            val safeLimit = limit.coerceIn(1, 200)
            val slice = all.subList(safeOffset, (safeOffset + safeLimit).coerceAtMost(all.size))
            val entries = ArrayList<Bundle>(slice.size)
            for (f in slice) {
                entries.add(
                    Bundle().apply {
                        putString("path", f.absolutePath)
                        putString("name", f.name)
                        putBoolean("isDir", f.isDirectory)
                        putLong("size", if (f.isFile) f.length() else 0L)
                        putLong("mtime", f.lastModified() / 1000L)
                    },
                )
            }
            out.apply {
                putBoolean("ok", true)
                putInt("total", all.size)
                putParcelableArrayList("entries", entries)
            }
        }.getOrElse { errBundle(it.message ?: "listEntries failed") }
    }

    override fun statPath(path: String): Bundle {
        if (!isAllowedPath(path)) return errBundle("Rejected path: $path")
        return runCatching {
            val f = File(path)
            Bundle().apply {
                putBoolean("ok", f.exists())
                putString("path", f.absolutePath)
                putBoolean("isDir", f.isDirectory)
                putLong("size", if (f.isFile) f.length() else 0L)
                putLong("mtime", f.lastModified() / 1000L)
            }
        }.getOrElse { errBundle(it.message ?: "statPath failed") }
    }

    override fun openRead(path: String): ParcelFileDescriptor? {
        if (!isAllowedPath(path)) return null
        val f = File(path)
        if (!f.exists() || !f.isFile) return null
        return runCatching {
            ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY)
        }.getOrNull()
    }

    override fun deleteScopedPath(path: String): Bundle {
        if (!isAllowedPath(path)) return errBundle("Rejected path: $path")
        return runCatching {
            val target = File(path)
            if (!target.exists()) return okBundle("Already absent")
            val deleted = if (target.isDirectory) target.deleteRecursively() else target.delete()
            if (deleted) okBundle("Deleted $path") else errBundle("Could not delete $path")
        }.getOrElse { errBundle(it.message ?: "Delete failed") }
    }

    override fun clearAppCache(packageName: String): Bundle {
        if (!isValidPackage(packageName)) return errBundle("Invalid package: $packageName")
        val extCache = File("/storage/emulated/0/Android/data/$packageName/cache")
        val extCleared = if (extCache.exists()) extCache.deleteRecursively() else false
        val pmResult = runCommand(listOf("pm", "clear", "--cache-only", packageName))
        return if (pmResult.first == 0 || extCleared) {
            okBundle(
                buildString {
                    if (pmResult.first == 0) append("Internal cache cleared. ")
                    if (extCleared) append("External cache cleared. ")
                    if (pmResult.first != 0) append("Note: internal cache restricted by OS/OEM (${pmResult.second.trim()}).")
                }.trim(),
            )
        } else {
            errBundle(pmResult.second.ifBlank { "Cache clear denied under UID ${Process.myUid()}" })
        }
    }

    override fun trimCaches(targetBytes: Long): Bundle {
        val bytes = if (targetBytes <= 0L) 999_999_999_999L else targetBytes
        val res = runCommand(listOf("pm", "trim-caches", bytes.toString()))
        return if (res.first == 0) okBundle("Trimmed caches") else errBundle(res.second)
    }

    override fun uninstallPackage(packageName: String, keepData: Boolean): Bundle {
        if (!isValidPackage(packageName)) return errBundle("Invalid package: $packageName")
        val cmd = mutableListOf("pm", "uninstall", "--user", "0")
        if (keepData) cmd.add("-k")
        cmd.add(packageName)
        val res = runCommand(cmd)
        return if (res.first == 0 && res.second.contains("Success", ignoreCase = true)) {
            okBundle(res.second.trim())
        } else {
            errBundle(res.second.trim().ifBlank { "Uninstall failed (exit ${res.first})" })
        }
    }

    override fun installExistingPackage(packageName: String): Bundle {
        if (!isValidPackage(packageName)) return errBundle("Invalid package: $packageName")
        val res = runCommand(listOf("cmd", "package", "install-existing", packageName))
        return if (res.first == 0) {
            okBundle(res.second.trim().ifBlank { "Restored $packageName" })
        } else {
            errBundle(res.second.trim().ifBlank { "Restore failed (exit ${res.first})" })
        }
    }

    override fun compilePackage(packageName: String, mode: String): Bundle {
        if (!isValidPackage(packageName)) return errBundle("Invalid package: $packageName")
        if (mode !in allowedCompileModes) return errBundle("Unsupported compile mode: $mode")
        val res = runCommand(listOf("cmd", "package", "compile", "-m", mode, "-f", packageName))
        return if (res.first == 0) okBundle(res.second.trim()) else errBundle(res.second.trim())
    }

    override fun runBgDexopt(): Bundle {
        val res = runCommand(listOf("cmd", "package", "bg-dexopt-job"))
        return if (res.first == 0) {
            okBundle(res.second.trim().ifBlank { "Background dexopt completed" })
        } else {
            errBundle(res.second.trim().ifBlank { "bg-dexopt-job exited ${res.first}" })
        }
    }

    override fun forceStopPackage(packageName: String): Bundle {
        if (!isValidPackage(packageName)) return errBundle("Invalid package: $packageName")
        val res = runCommand(listOf("am", "force-stop", packageName))
        return if (res.first == 0) okBundle("Force-stopped $packageName") else errBundle(res.second)
    }

    private fun isValidPackage(pkg: String): Boolean =
        pkg.length in 3..255 && packageRegex.matches(pkg)

    private fun isAllowedPath(path: String): Boolean {
        if (path.isBlank() || path.contains('\u0000') || path.split('/').any { it == ".." }) {
            return false
        }
        return allowedPathPrefixes.any { path.startsWith(it) }
    }

    private fun runCommand(args: List<String>): Pair<Int, String> {
        return runCatching {
            val proc = ProcessBuilder(args).redirectErrorStream(true).start()
            val text = proc.inputStream.bufferedReader().readText()
            val code = proc.waitFor()
            code to text
        }.getOrElse { -1 to (it.message ?: "Process execution failed") }
    }

    private fun okBundle(msg: String) = Bundle().apply {
        putBoolean("ok", true)
        putString("message", msg)
    }

    private fun errBundle(msg: String) = Bundle().apply {
        putBoolean("ok", false)
        putString("message", msg)
    }
}
