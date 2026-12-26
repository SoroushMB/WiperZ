package com.wiperz.app.core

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
import com.wiperz.app.MainActivity
import com.wiperz.app.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Lightweight ForegroundService hosting active long-running operations
 * (BLAKE3 dedup, bulk clean/purge, bg-dexopt-job) with a live progress + Cancel notification.
 */
class ScanForegroundService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val title = intent.getStringExtra(EXTRA_TITLE) ?: "WiperZ working"
                val detail = intent.getStringExtra(EXTRA_DETAIL) ?: "Running task…"
                ensureChannel(this)
                val notif = buildNotification(title, detail)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        NOTIF_ID,
                        notif,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
                    )
                } else {
                    startForeground(NOTIF_ID, notif)
                }
                _activeTaskLabel.value = title
            }
            ACTION_CANCEL -> {
                cancelCallback?.invoke()
                stopSelfClean()
            }
            ACTION_STOP -> {
                stopSelfClean()
            }
        }
        return START_NOT_STICKY
    }

    private fun stopSelfClean() {
        _activeTaskLabel.value = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun buildNotification(title: String, detail: String): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val cancelIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, ScanForegroundService::class.java).apply { action = ACTION_CANCEL },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(detail)
            .setOngoing(true)
            .setProgress(0, 0, true)
            .setContentIntent(openIntent)
            .addAction(0, "Cancel", cancelIntent)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "wiperz_ops"
        const val NOTIF_ID = 4101
        const val ACTION_START = "com.wiperz.app.ACTION_START_OP"
        const val ACTION_STOP = "com.wiperz.app.ACTION_STOP_OP"
        const val ACTION_CANCEL = "com.wiperz.app.ACTION_CANCEL_OP"
        const val EXTRA_TITLE = "title"
        const val EXTRA_DETAIL = "detail"

        @Volatile
        var cancelCallback: (() -> Unit)? = null

        private val _activeTaskLabel = MutableStateFlow<String?>(null)
        val activeTaskLabel: StateFlow<String?> = _activeTaskLabel.asStateFlow()

        fun ensureChannel(context: Context) {
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.scan_channel_name),
                    NotificationManager.IMPORTANCE_LOW,
                ).apply {
                    description = context.getString(R.string.scan_channel_desc)
                }
                nm.createNotificationChannel(channel)
            }
        }

        fun startOp(context: Context, title: String, detail: String, onCancel: () -> Unit) {
            cancelCallback = onCancel
            val intent = Intent(context, ScanForegroundService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_DETAIL, detail)
            }
            runCatching {
                context.startForegroundService(intent)
            }
        }

        fun stopOp(context: Context) {
            cancelCallback = null
            runCatching {
                context.startService(
                    Intent(context, ScanForegroundService::class.java).apply {
                        action = ACTION_STOP
                    },
                )
            }
        }
    }
}
