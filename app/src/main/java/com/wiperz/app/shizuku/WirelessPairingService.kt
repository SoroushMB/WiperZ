package com.wiperz.app.shizuku

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.RemoteInput
import com.wiperz.app.MainActivity
import com.wiperz.app.R
import com.wiperz.app.WiperZApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Hosts Wireless Debugging pairing via an inline RemoteInput notification,
 * matching Shizuku's no-split-screen flow: users keep the pairing popup open,
 * pull down the shade, type the 6-digit code, and tap Send.
 */
class WirelessPairingService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var observerJob: Job? = null
    private var pendingAutoConnect = false
    private var latestPairingPort: Int? = null
    private var latestConnectPort: Int? = null
    private var lastMessage = "Open Settings → Wireless debugging → Pair device with pairing code."

    private val app: WiperZApp get() = application as WiperZApp

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ensureChannel(this)
        when (intent?.action) {
            ACTION_START -> {
                isRunning = true
                pendingAutoConnect = false
                lastMessage = "Searching for pairing port… Open Wireless debugging → Pair device with pairing code."
                startForegroundCompat(buildNotification(lastMessage, allowReply = true))
                app.shizuku.builtInAdb.startDiscovery()
                observeAdbState()
            }
            ACTION_SUBMIT_CODE -> {
                val raw = RemoteInput.getResultsFromIntent(intent)
                    ?.getCharSequence(KEY_PAIRING_CODE)
                    ?.toString()
                    ?.trim()
                    .orEmpty()
                val tokens = raw.split(Regex("[:\\s,/]+")).filter { it.isNotBlank() }
                // Accept either "123456" (uses auto-detected port) OR "41235 123456" / "41235:123456"
                // (works even when a strict lockdown VPN blocks mDNS completely).
                val (parsedPort, parsedCode) = if (tokens.size >= 2) {
                    tokens[0].toIntOrNull() to tokens[1].filter(Char::isDigit)
                } else {
                    (latestPairingPort ?: app.shizuku.adbState.value.pairingPort) to raw.filter(Char::isDigit)
                }
                when {
                    parsedCode.length != 6 -> {
                        lastMessage = "Enter 6 digits (or '<port> <code>', e.g. 41235 123456)."
                        notifyUpdate(buildNotification(lastMessage, allowReply = true))
                    }
                    parsedPort == null || parsedPort !in 1..65535 -> {
                        lastMessage = "Port not auto-detected yet (VPN may block mDNS). Reply with '<port> <code>' (e.g. 41235 $parsedCode)."
                        notifyUpdate(buildNotification(lastMessage, allowReply = true))
                    }
                    else -> {
                        lastMessage = "Pairing on 127.0.0.1:$parsedPort…"
                        notifyUpdate(buildNotification(lastMessage, allowReply = false))
                        scope.launch {
                            val res = app.shizuku.builtInAdb.pair(parsedPort, parsedCode)
                            if (res.ok) {
                                pendingAutoConnect = true
                                val cPort = latestConnectPort ?: app.shizuku.adbState.value.connectPort
                                if (cPort != null) {
                                    connectAndFinish(cPort)
                                } else {
                                    lastMessage = "Paired! Waiting for connect port (or enter it inside WiperZ)."
                                    notifyUpdate(buildNotification(lastMessage, allowReply = false))
                                }
                            } else {
                                lastMessage = "${res.message} — try again with the current code (or '<port> <code>')."
                                notifyUpdate(buildNotification(lastMessage, allowReply = true))
                            }
                        }
                    }
                }
            }
            ACTION_STOP -> {
                stopClean()
            }
        }
        return START_NOT_STICKY
    }

    private fun observeAdbState() {
        observerJob?.cancel()
        observerJob = scope.launch {
            app.shizuku.adbState.collectLatest { st ->
                latestPairingPort = st.pairingPort
                latestConnectPort = st.connectPort
                if (st.connected) {
                    notifyResult("Full Control connected!", "Wireless Debugging is active. You can return to WiperZ.")
                    stopClean(removeNotif = false)
                    return@collectLatest
                }
                if (pendingAutoConnect && st.connectPort != null && !st.busy) {
                    connectAndFinish(st.connectPort)
                    return@collectLatest
                }
                if (!st.busy && !pendingAutoConnect) {
                    val text = when {
                        st.pairingPort != null -> "Pairing port ${st.pairingPort} detected. Tap \"Enter code\" and enter the 6 digits."
                        st.vpnActive -> "VPN active — Wi-Fi mDNS bypass enabled. If no port appears, reply '<port> <code>' (e.g. 41235 123456)."
                        else -> lastMessage
                    }
                    notifyUpdate(buildNotification(text, allowReply = true))
                }
            }
        }
    }

    private suspend fun connectAndFinish(port: Int) {
        pendingAutoConnect = false
        lastMessage = "Connecting to 127.0.0.1:$port…"
        notifyUpdate(buildNotification(lastMessage, allowReply = false))
        val res = app.shizuku.builtInAdb.connect(port)
        if (res.ok) {
            notifyResult("WiperZ Full Control Connected", "Connected via Wireless Debugging (port $port).")
            stopClean(removeNotif = false)
        } else {
            lastMessage = "Paired, but connect failed: ${res.message}"
            notifyUpdate(buildNotification(lastMessage, allowReply = true))
        }
    }

    private fun startForegroundCompat(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIF_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NOTIF_ID, notification)
        }
    }

    private fun notifyUpdate(notification: Notification) {
        getSystemService(NotificationManager::class.java)?.notify(NOTIF_ID, notification)
    }

    private fun notifyResult(title: String, text: String) {
        val openIntent = PendingIntent.getActivity(
            this,
            20,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notif = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(text)
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .build()
        getSystemService(NotificationManager::class.java)?.notify(RESULT_NOTIF_ID, notif)
    }

    private fun buildNotification(text: String, allowReply: Boolean): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            10,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val stopIntent = PendingIntent.getService(
            this,
            11,
            Intent(this, WirelessPairingService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("WiperZ Pairing")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openIntent)
            .addAction(0, "Stop", stopIntent)

        if (allowReply) {
            val remoteInput = RemoteInput.Builder(KEY_PAIRING_CODE)
                .setLabel("6-digit code (or port code)")
                .build()
            val replyFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }
            val replyIntent = PendingIntent.getService(
                this,
                12,
                Intent(this, WirelessPairingService::class.java).apply { action = ACTION_SUBMIT_CODE },
                replyFlags,
            )
            val replyAction = NotificationCompat.Action.Builder(0, "Enter code", replyIntent)
                .addRemoteInput(remoteInput)
                .setAllowGeneratedReplies(false)
                .build()
            builder.addAction(replyAction)
        }

        return builder.build()
    }

    private fun stopClean(removeNotif: Boolean = true) {
        isRunning = false
        observerJob?.cancel()
        if (removeNotif) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            stopForeground(STOP_FOREGROUND_DETACH)
        }
        stopSelf()
    }

    override fun onDestroy() {
        isRunning = false
        observerJob?.cancel()
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "wiperz_pairing"
        const val NOTIF_ID = 4201
        const val RESULT_NOTIF_ID = 4202
        const val ACTION_START = "com.wiperz.app.ACTION_PAIRING_START"
        const val ACTION_SUBMIT_CODE = "com.wiperz.app.ACTION_PAIRING_SUBMIT_CODE"
        const val ACTION_STOP = "com.wiperz.app.ACTION_PAIRING_STOP"
        const val KEY_PAIRING_CODE = "pairing_code"

        @Volatile
        var isRunning: Boolean = false

        fun ensureChannel(context: Context) {
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                val ch = NotificationChannel(
                    CHANNEL_ID,
                    "Wireless Debugging Pairing",
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = "Lets you enter the 6-digit Wireless Debugging pairing code directly from the notification shade."
                }
                nm.createNotificationChannel(ch)
            }
        }

        fun start(context: Context) {
            ensureChannel(context)
            val intent = Intent(context, WirelessPairingService::class.java).apply {
                action = ACTION_START
            }
            context.startForegroundService(intent)
        }
    }
}
