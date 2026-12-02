package com.example.hardware

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings

/**
 * Play-compliant Xiaomi / HyperOS background & battery settings helper.
 * Reads real Android exemption state (`isIgnoringBatteryOptimizations`) and opens
 * standard or Xiaomi system settings screens with safe fallbacks.
 */
object HyperOsSettingsHelper {

  fun isIgnoringBatteryOptimizations(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return true
    return try {
      val pm = context.applicationContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
      pm?.isIgnoringBatteryOptimizations(context.packageName) == true
    } catch (_: Throwable) {
      false
    }
  }

  fun openBatteryOptimizationSettings(context: Context): Boolean {
    val pkg = context.packageName
    val candidates = listOf(
      // HyperOS / MIUI App Battery Saver detail page
      Intent().apply {
        component = ComponentName(
          "com.miui.powerkeeper",
          "com.miui.powerkeeper.ui.HiddenAppsConfigActivity"
        )
        putExtra("package_name", pkg)
        putExtra("package_label", "Sali-Localo")
      },
      // Standard Android Battery Optimization list (no special permission needed)
      Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
      // Safe fallback to App Details
      Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", pkg, null)
      }
    )
    return launchFirstResolvable(context, candidates)
  }

  fun openAutostartSettings(context: Context): Boolean {
    val pkg = context.packageName
    val candidates = listOf(
      Intent().apply {
        component = ComponentName(
          "com.miui.securitycenter",
          "com.miui.permcenter.autostart.AutoStartManagementActivity"
        )
      },
      Intent("miui.intent.action.OP_AUTO_START").apply {
        addCategory(Intent.CATEGORY_DEFAULT)
      },
      Intent("miui.intent.action.APP_PERM_EDITOR").apply {
        putExtra("extra_pkgname", pkg)
      },
      Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", pkg, null)
      }
    )
    return launchFirstResolvable(context, candidates)
  }

  private fun launchFirstResolvable(context: Context, intents: List<Intent>): Boolean {
    val pm = context.packageManager
    for (intent in intents) {
      try {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (intent.resolveActivity(pm) != null) {
          context.startActivity(intent)
          return true
        }
      } catch (_: Throwable) {
        // Some Xiaomi ROMs restrict non-exported MIUI activities on Android 14+; try next fallback.
      }
    }
    return false
  }
}
