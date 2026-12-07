package com.meng.live

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.provider.CalendarContract
import android.provider.Settings
import android.webkit.JavascriptInterface

class AndroidBridge(private val ctx: Context) {

    @JavascriptInterface
    fun executeCommand(action: String, value: String) {
        when (action.lowercase()) {
            "flashlight", "torch", "senter" -> {
                try {
                    val cm = ctx.getSystemService(Context.CAMERA_SERVICE) as CameraManager
                    if (cm.cameraIdList.isNotEmpty()) {
                        cm.setTorchMode(cm.cameraIdList[0], value == "on" || value == "true")
                    }
                } catch (_: Exception) {}
            }
            "wifi" -> {
                val intent = Intent(Settings.Panel.ACTION_WIFI).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                ctx.startActivity(intent)
            }
            "bluetooth" -> {
                val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                ctx.startActivity(intent)
            }
            "silent", "dnd", "senyap" -> {
                try {
                    val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    if (nm.isNotificationPolicyAccessGranted) {
                        val mode = if (value == "on" || value == "true")
                            NotificationManager.INTERRUPTION_FILTER_NONE
                        else
                            NotificationManager.INTERRUPTION_FILTER_ALL
                        nm.setInterruptionFilter(mode)
                    }
                } catch (_: Exception) {}
            }
            "open_app" -> {
                val pm = ctx.packageManager
                val target = value.lowercase().trim()
                val pkgs = pm.getInstalledApplications(0)
                val match = pkgs.firstOrNull {
                    pm.getApplicationLabel(it).toString().lowercase().contains(target) ||
                    it.packageName.lowercase().contains(target)
                }
                if (match != null) {
                    val launch = pm.getLaunchIntentForPackage(match.packageName)
                    launch?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)?.let { ctx.startActivity(it) }
                }
            }
            "create_schedule" -> {
                val parts = value.split("|")
                val title = parts.getOrNull(0) ?: "Pengingat Meng"
                val calIntent = Intent(Intent.ACTION_INSERT)
                    .setData(CalendarContract.Events.CONTENT_URI)
                    .putExtra(CalendarContract.Events.TITLE, title)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                ctx.startActivity(calIntent)
            }
        }
    }
}
