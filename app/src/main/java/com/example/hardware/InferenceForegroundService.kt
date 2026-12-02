package com.example.hardware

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
import android.os.PowerManager
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.util.concurrent.atomic.AtomicReference

/**
 * Keeps active local LLM / Whisper / benchmark execution alive under Xiaomi HyperOS
 * background restrictions (PowerKeeper) by combining a declared `dataSync` foreground
 * service with a bounded PARTIAL_WAKE_LOCK.
 */
class InferenceForegroundService : Service() {

  private var wakeLock: PowerManager.WakeLock? = null

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onCreate() {
    super.onCreate()
    ensureNotificationChannel()
  }

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    if (intent?.action == ACTION_STOP_INFERENCE) {
      InferenceWakeCoordinator.onStopRequested?.invoke()
      releaseWakeLock()
      stopForegroundCompat()
      stopSelf()
      return START_NOT_STICKY
    }

    val statusText = intent?.getStringExtra(EXTRA_STATUS_TEXT)
      ?: "در حال اجرای مدل محلی روی دستگاه…"
    val notification = buildNotification(statusText)

    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        startForeground(
          NOTIFICATION_ID,
          notification,
          ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        )
      } else {
        startForeground(NOTIFICATION_ID, notification)
      }
    } catch (_: Throwable) {
      stopSelf()
      return START_NOT_STICKY
    }

    acquireWakeLock()
    return START_NOT_STICKY
  }

  override fun onDestroy() {
    releaseWakeLock()
    super.onDestroy()
  }

  private fun acquireWakeLock() {
    if (wakeLock?.isHeld == true) return
    try {
      val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
      val lock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "SaliLocalo:InferenceLock")
      lock.setReferenceCounted(false)
      // Safety ceiling (15 minutes) so a crashed process never drains battery forever.
      lock.acquire(15L * 60L * 1000L)
      wakeLock = lock
    } catch (_: Throwable) {
    }
  }

  private fun releaseWakeLock() {
    try {
      wakeLock?.let {
        if (it.isHeld) it.release()
      }
    } catch (_: Throwable) {
    } finally {
      wakeLock = null
    }
  }

  private fun stopForegroundCompat() {
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        stopForeground(STOP_FOREGROUND_REMOVE)
      } else {
        @Suppress("DEPRECATION")
        stopForeground(true)
      }
    } catch (_: Throwable) {
    }
  }

  private fun ensureNotificationChannel() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
    if (manager.getNotificationChannel(CHANNEL_ID) != null) return
    val channel = NotificationChannel(
      CHANNEL_ID,
      "Local AI Inference",
      NotificationManager.IMPORTANCE_LOW
    ).apply {
      description = "Keeps offline model loading, inference, and benchmarks active on HyperOS"
      setShowBadge(false)
    }
    manager.createNotificationChannel(channel)
  }

  private fun buildNotification(statusText: String): Notification {
    val openIntent = Intent(this, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val pendingOpen = PendingIntent.getActivity(
      this,
      0,
      openIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val stopIntent = Intent(this, InferenceForegroundService::class.java).apply {
      action = ACTION_STOP_INFERENCE
    }
    val pendingStop = PendingIntent.getService(
      this,
      1,
      stopIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      Notification.Builder(this, CHANNEL_ID)
    } else {
      @Suppress("DEPRECATION")
      Notification.Builder(this)
    }

    return builder
      .setContentTitle(getString(R.string.app_name))
      .setContentText(statusText)
      .setSmallIcon(android.R.drawable.stat_notify_sync)
      .setContentIntent(pendingOpen)
      .setOngoing(true)
      .setOnlyAlertOnce(true)
      .addAction(
        Notification.Action.Builder(
          null,
          "توقف",
          pendingStop
        ).build()
      )
      .build()
  }

  companion object {
    const val CHANNEL_ID = "sali_localo_inference"
    const val NOTIFICATION_ID = 4201
    const val ACTION_STOP_INFERENCE = "com.example.hardware.ACTION_STOP_INFERENCE"
    const val EXTRA_STATUS_TEXT = "extra_status_text"
  }
}

/**
 * Reference-counted coordinator so overlapping or sequential tasks cleanly start/stop
 * [InferenceForegroundService] without leaking wake locks.
 */
object InferenceWakeCoordinator {
  @Volatile
  var onStopRequested: (() -> Unit)? = null

  private val activeToken = AtomicReference<String?>(null)

  fun acquire(context: Context, tag: String, statusText: String) {
    activeToken.set(tag)
    try {
      val intent = Intent(context.applicationContext, InferenceForegroundService::class.java).apply {
        putExtra(InferenceForegroundService.EXTRA_STATUS_TEXT, statusText)
      }
      ContextCompat.startForegroundService(context.applicationContext, intent)
    } catch (_: Throwable) {
      // Non-fatal if background FGS launch is restricted by Android 14+ while screen is off.
    }
  }

  fun release(context: Context, tag: String) {
    if (activeToken.compareAndSet(tag, null) || activeToken.get() == null) {
      try {
        context.applicationContext.stopService(
          Intent(context.applicationContext, InferenceForegroundService::class.java)
        )
      } catch (_: Throwable) {
      }
    }
  }

  fun releaseAll(context: Context) {
    activeToken.set(null)
    try {
      context.applicationContext.stopService(
        Intent(context.applicationContext, InferenceForegroundService::class.java)
      )
    } catch (_: Throwable) {
    }
  }
}
