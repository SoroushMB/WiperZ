package com.wiperz.app.shizuku

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Build
import android.os.Bundle
import io.github.muntashirakon.adb.AbsAdbConnectionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder
import java.io.ByteArrayInputStream
import java.io.File
import java.math.BigInteger
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.cert.Certificate
import java.security.cert.CertificateFactory
import java.security.spec.PKCS8EncodedKeySpec
import java.util.Date

data class BuiltInAdbState(
    val connected: Boolean = false,
    val pairingPort: Int? = null,
    val connectPort: Int? = null,
    val host: String = "127.0.0.1",
    val busy: Boolean = false,
    val statusMessage: String = "Not paired yet",
    val hasPairedKey: Boolean = false,
)

private class WiperZAdbConnectionManager(context: Context) : AbsAdbConnectionManager() {
    private val keyDir = File(context.filesDir, "adb_key").apply { mkdirs() }
    private val privFile = File(keyDir, "adb_rsa.pk8")
    private val certFile = File(keyDir, "adb_cert.der")

    private val privateKey: PrivateKey
    private val certificate: Certificate

    init {
        setApi(Build.VERSION.SDK_INT)
        if (privFile.exists() && certFile.exists()) {
            val kf = KeyFactory.getInstance("RSA")
            privateKey = kf.generatePrivate(PKCS8EncodedKeySpec(privFile.readBytes()))
            val cf = CertificateFactory.getInstance("X.509")
            certificate = cf.generateCertificate(ByteArrayInputStream(certFile.readBytes()))
        } else {
            val kpg = KeyPairGenerator.getInstance("RSA")
            kpg.initialize(2048)
            val kp = kpg.generateKeyPair()
            val now = Date()
            val expiry = Date(now.time + 10L * 365L * 86_400_000L)
            val issuer = X500Name("CN=WiperZ")
            val serial = BigInteger.valueOf(System.currentTimeMillis())
            val builder = JcaX509v3CertificateBuilder(
                issuer,
                serial,
                now,
                expiry,
                issuer,
                kp.public,
            )
            val signer = JcaContentSignerBuilder("SHA256withRSA").build(kp.private)
            val cert = JcaX509CertificateConverter().getCertificate(builder.build(signer))
            privFile.writeBytes(kp.private.encoded)
            certFile.writeBytes(cert.encoded)
            privateKey = kp.private
            certificate = cert
        }
    }

    fun hasSavedKey(): Boolean = privFile.exists() && certFile.exists()

    override fun getPrivateKey(): PrivateKey = privateKey

    override fun getCertificate(): Certificate = certificate

    override fun getDeviceName(): String = "WiperZ"
}

/**
 * Built-in Wireless Debugging (Android 11+) ADB backend.
 * Runs entirely inside WiperZ — zero separate Shizuku manager app required.
 * Connects strictly to loopback (127.0.0.1) with validated typed operations only.
 */
class BuiltInAdbBackend(private val context: Context) {

    private val _state = MutableStateFlow(BuiltInAdbState())
    val state: StateFlow<BuiltInAdbState> = _state.asStateFlow()

    private val packageRegex = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
    private val allowedCompileModes = setOf("speed-profile", "speed", "verify", "everything", "quicken")
    private val allowedPathPrefixes = listOf("/storage/", "/sdcard/", "/mnt/media_rw/")

    @Volatile
    private var manager: WiperZAdbConnectionManager? = null

    private var pairingListener: NsdManager.DiscoveryListener? = null
    private var connectListener: NsdManager.DiscoveryListener? = null

    private fun ensureManager(): WiperZAdbConnectionManager {
        return manager ?: synchronized(this) {
            manager ?: WiperZAdbConnectionManager(context).also {
                manager = it
                _state.value = _state.value.copy(hasPairedKey = it.hasSavedKey())
            }
        }
    }

    fun isConnected(): Boolean = runCatching { manager?.isConnected == true }.getOrDefault(false)

    fun startDiscovery() {
        val nsd = context.getSystemService(NsdManager::class.java) ?: return
        stopDiscovery()
        pairingListener = makeDiscoveryListener(nsd, "_adb-tls-pairing._tcp.") { host, port ->
            _state.value = _state.value.copy(
                host = host,
                pairingPort = port,
                statusMessage = "Pairing port detected ($port)",
            )
        }
        connectListener = makeDiscoveryListener(nsd, "_adb-tls-connect._tcp.") { host, port ->
            _state.value = _state.value.copy(
                host = host,
                connectPort = port,
                statusMessage = if (_state.value.connected) "Connected" else "Connect port detected ($port)",
            )
        }
        runCatching { nsd.discoverServices("_adb-tls-pairing._tcp.", NsdManager.PROTOCOL_DNS_SD, pairingListener) }
        runCatching { nsd.discoverServices("_adb-tls-connect._tcp.", NsdManager.PROTOCOL_DNS_SD, connectListener) }
    }

    fun stopDiscovery() {
        val nsd = context.getSystemService(NsdManager::class.java) ?: return
        pairingListener?.let { runCatching { nsd.stopServiceDiscovery(it) } }
        connectListener?.let { runCatching { nsd.stopServiceDiscovery(it) } }
        pairingListener = null
        connectListener = null
    }

    private fun makeDiscoveryListener(
        nsd: NsdManager,
        serviceType: String,
        onFound: (host: String, port: Int) -> Unit,
    ): NsdManager.DiscoveryListener = object : NsdManager.DiscoveryListener {
        override fun onStartDiscoveryFailed(type: String?, errorCode: Int) {}
        override fun onStopDiscoveryFailed(type: String?, errorCode: Int) {}
        override fun onDiscoveryStarted(type: String?) {}
        override fun onDiscoveryStopped(type: String?) {}
        override fun onServiceLost(serviceInfo: NsdServiceInfo?) {}
        override fun onServiceFound(serviceInfo: NsdServiceInfo?) {
            val info = serviceInfo ?: return
            if (info.serviceType?.contains(serviceType.trimEnd('.')) != true) return
            @Suppress("DEPRECATION")
            runCatching {
                nsd.resolveService(
                    info,
                    object : NsdManager.ResolveListener {
                        override fun onResolveFailed(si: NsdServiceInfo?, code: Int) {}
                        override fun onServiceResolved(resolved: NsdServiceInfo?) {
                            val r = resolved ?: return
                            val port = r.port
                            if (port > 0) {
                                // Always target loopback for on-device Wireless Debugging safety.
                                onFound("127.0.0.1", port)
                            }
                        }
                    },
                )
            }
        }
    }

    suspend fun pair(pairingPort: Int, pairingCode: String): PrivilegedResult = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return@withContext PrivilegedResult(false, "Wireless Debugging pairing requires Android 11+.")
        }
        val code = pairingCode.filter { it.isDigit() }
        if (pairingPort !in 1..65535 || code.length != 6) {
            return@withContext PrivilegedResult(false, "Enter a valid pairing port and 6-digit code.")
        }
        _state.value = _state.value.copy(busy = true, statusMessage = "Pairing with Wireless Debugging…")
        runCatching {
            val mgr = ensureManager()
            val ok = mgr.pair("127.0.0.1", pairingPort, code)
            _state.value = _state.value.copy(
                busy = false,
                hasPairedKey = true,
                statusMessage = if (ok) "Paired! Now tap Connect." else "Pairing failed. Check code & port.",
            )
            PrivilegedResult(ok, _state.value.statusMessage)
        }.getOrElse {
            val msg = "Pairing error: ${it.message ?: "unknown"}"
            _state.value = _state.value.copy(busy = false, statusMessage = msg)
            PrivilegedResult(false, msg)
        }
    }

    suspend fun connect(connectPort: Int): PrivilegedResult = withContext(Dispatchers.IO) {
        if (connectPort !in 1..65535) {
            return@withContext PrivilegedResult(false, "Enter a valid connect port.")
        }
        _state.value = _state.value.copy(busy = true, statusMessage = "Connecting to 127.0.0.1:$connectPort…")
        runCatching {
            val mgr = ensureManager()
            val ok = mgr.connect("127.0.0.1", connectPort)
            _state.value = _state.value.copy(
                busy = false,
                connected = ok,
                connectPort = connectPort,
                statusMessage = if (ok) "Built-in Wireless Debugging connected" else "Connection refused — is Wireless Debugging ON?",
            )
            PrivilegedResult(ok, _state.value.statusMessage)
        }.getOrElse {
            val msg = "Connect error: ${it.message ?: "unknown"}"
            _state.value = _state.value.copy(busy = false, connected = false, statusMessage = msg)
            PrivilegedResult(false, msg)
        }
    }

    suspend fun disconnect() = withContext(Dispatchers.IO) {
        runCatching { manager?.disconnect() }
        _state.value = _state.value.copy(connected = false, statusMessage = "Disconnected")
    }

    private suspend fun execValidated(cmd: String): PrivilegedResult = withContext(Dispatchers.IO) {
        val mgr = manager ?: return@withContext PrivilegedResult(false, "Built-in ADB not connected.")
        if (!isConnected()) {
            _state.value = _state.value.copy(connected = false, statusMessage = "Disconnected")
            return@withContext PrivilegedResult(false, "Built-in ADB disconnected.")
        }
        runCatching {
            mgr.openStream("shell:$cmd").use { stream ->
                val text = stream.openInputStream().bufferedReader().use { it.readText() }.trim()
                PrivilegedResult(true, text.ifBlank { "Done" })
            }
        }.getOrElse {
            PrivilegedResult(false, it.message ?: "ADB command failed")
        }
    }

    private fun shellQuote(s: String): String = "'" + s.replace("'", "'\\''") + "'"

    private fun isValidPackage(pkg: String): Boolean =
        pkg.length in 3..255 && packageRegex.matches(pkg)

    private fun isAllowedPath(path: String): Boolean {
        if (path.isBlank() || path.contains('\u0000') || path.split('/').any { it == ".." }) {
            return false
        }
        return allowedPathPrefixes.any { path.startsWith(it) }
    }

    suspend fun listEntries(path: String, offset: Int, limit: Int): Bundle? {
        if (!isAllowedPath(path)) return null
        val q = shellQuote(path)
        val res = execValidated("ls -la $q 2>/dev/null")
        if (!res.ok) return null
        val parsed = ArrayList<Bundle>()
        val lines = res.message.lineSequence().drop(1)
            .filter { it.isNotBlank() && !it.startsWith("total ") }
            .toList()
        val safeOffset = offset.coerceAtLeast(0).coerceAtMost(lines.size)
        val safeLimit = limit.coerceIn(1, 200)
        for (line in lines.subList(safeOffset, (safeOffset + safeLimit).coerceAtMost(lines.size))) {
            val parts = line.trim().split(Regex("\\s+"), limit = 9)
            if (parts.size < 8) continue
            val isDir = parts[0].startsWith('d')
            val name = parts.last()
            if (name == "." || name == "..") continue
            val size = parts.getOrNull(4)?.toLongOrNull() ?: 0L
            val full = if (path.endsWith('/')) "$path$name" else "$path/$name"
            parsed.add(
                Bundle().apply {
                    putString("path", full)
                    putString("name", name)
                    putBoolean("isDir", isDir)
                    putLong("size", if (isDir) 0L else size)
                    putLong("mtime", 0L)
                },
            )
        }
        return Bundle().apply {
            putBoolean("ok", true)
            putInt("total", lines.size)
            putParcelableArrayList("entries", parsed)
        }
    }

    suspend fun deleteScopedPath(path: String): PrivilegedResult {
        if (!isAllowedPath(path)) return PrivilegedResult(false, "Rejected path: $path")
        val q = shellQuote(path)
        val res = execValidated("rm -rf -- $q && echo WIPERZ_OK")
        val ok = res.ok && res.message.contains("WIPERZ_OK")
        return PrivilegedResult(ok, if (ok) "Deleted $path" else res.message)
    }

    suspend fun clearAppCache(packageName: String): PrivilegedResult {
        if (!isValidPackage(packageName)) return PrivilegedResult(false, "Invalid package: $packageName")
        val extPath = "/storage/emulated/0/Android/data/$packageName/cache"
        val res = execValidated(
            "rm -rf -- ${shellQuote(extPath)} 2>/dev/null; pm clear --cache-only $packageName 2>&1",
        )
        return PrivilegedResult(
            res.ok && (res.message.contains("Success", ignoreCase = true) || res.message.isBlank()),
            res.message.ifBlank { "Cleared cache for $packageName" },
        )
    }

    suspend fun trimCaches(targetBytes: Long): PrivilegedResult {
        val bytes = if (targetBytes <= 0L) 999_999_999_999L else targetBytes
        return execValidated("pm trim-caches $bytes")
    }

    suspend fun uninstallPackage(packageName: String, keepData: Boolean): PrivilegedResult {
        if (!isValidPackage(packageName)) return PrivilegedResult(false, "Invalid package: $packageName")
        val flag = if (keepData) "-k " else ""
        val res = execValidated("pm uninstall --user 0 $flag$packageName 2>&1")
        val ok = res.ok && res.message.contains("Success", ignoreCase = true)
        return PrivilegedResult(ok, res.message)
    }

    suspend fun installExistingPackage(packageName: String): PrivilegedResult {
        if (!isValidPackage(packageName)) return PrivilegedResult(false, "Invalid package: $packageName")
        val res = execValidated("cmd package install-existing $packageName 2>&1")
        val ok = res.ok && !res.message.contains("not found", ignoreCase = true) && !res.message.contains("Error", ignoreCase = true)
        return PrivilegedResult(ok, res.message)
    }

    suspend fun compilePackage(packageName: String, mode: String): PrivilegedResult {
        if (!isValidPackage(packageName)) return PrivilegedResult(false, "Invalid package: $packageName")
        if (mode !in allowedCompileModes) return PrivilegedResult(false, "Unsupported compile mode: $mode")
        return execValidated("cmd package compile -m $mode -f $packageName 2>&1")
    }

    suspend fun runBgDexopt(): PrivilegedResult = execValidated("cmd package bg-dexopt-job 2>&1")

    suspend fun forceStopPackage(packageName: String): PrivilegedResult {
        if (!isValidPackage(packageName)) return PrivilegedResult(false, "Invalid package: $packageName")
        return execValidated("am force-stop $packageName 2>&1")
    }
}
