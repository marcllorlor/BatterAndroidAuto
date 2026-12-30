package com.marcllorlor.batterandroidauto

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast

object SettingsLauncher {
    fun open(context: Context, target: String, packageName: String? = null): Boolean {
        val intents = intentsFor(context, target, packageName)
        for (intent in intents) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                return true
            } catch (_: ActivityNotFoundException) {
            } catch (_: SecurityException) {
            }
        }
        Toast.makeText(context, "No se pudo abrir ese ajuste", Toast.LENGTH_SHORT).show()
        return false
    }

    private fun intentsFor(
        context: Context,
        target: String,
        packageName: String?
    ): List<Intent> {
        return when (target) {
            "android_auto" -> listOf(
                Intent("com.android.settings.action.IA_SETTINGS").setPackage(Diagnostics.PKG_ANDROID_AUTO),
                Intent().setComponent(
                    ComponentName(
                        Diagnostics.PKG_ANDROID_AUTO,
                        "com.google.android.projection.gearhead.companion.settings.DefaultSettingsActivity"
                    )
                ),
                appDetails(Diagnostics.PKG_ANDROID_AUTO),
                Intent(Settings.ACTION_SETTINGS)
            )
            "app_details" -> listOf(
                appDetails(packageName ?: context.packageName),
                Intent(Settings.ACTION_APPLICATION_SETTINGS)
            )
            "battery" -> listOf(
                Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
                appDetails(packageName ?: Diagnostics.PKG_ANDROID_AUTO)
            )
            "xiaomi_autostart" -> listOf(
                Intent().setComponent(
                    ComponentName(
                        "com.miui.securitycenter",
                        "com.miui.permcenter.autostart.AutoStartManagementActivity"
                    )
                ),
                Intent("miui.intent.action.OP_AUTO_START").addCategory(Intent.CATEGORY_DEFAULT),
                appDetails(packageName ?: Diagnostics.PKG_ANDROID_AUTO)
            )
            "xiaomi_battery" -> listOf(
                Intent().setComponent(
                    ComponentName(
                        "com.miui.powerkeeper",
                        "com.miui.powerkeeper.ui.HiddenAppsConfigActivity"
                    )
                ).putExtra("package_name", packageName ?: Diagnostics.PKG_ANDROID_AUTO)
                    .putExtra("package_label", packageName ?: "Android Auto"),
                appDetails(packageName ?: Diagnostics.PKG_ANDROID_AUTO)
            )
            "default_apps" -> listOf(
                Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS),
                Intent(Settings.ACTION_VOICE_INPUT_SETTINGS),
                Intent(Settings.ACTION_SETTINGS)
            )
            "voice_input" -> listOf(
                Intent(Settings.ACTION_VOICE_INPUT_SETTINGS),
                Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
            )
            "gemini" -> listOf(
                context.packageManager.getLaunchIntentForPackage(Diagnostics.PKG_GEMINI)
                    ?: Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${Diagnostics.PKG_GEMINI}")),
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=${Diagnostics.PKG_GEMINI}")
                )
            )
            "google_app" -> listOf(
                context.packageManager.getLaunchIntentForPackage(Diagnostics.PKG_GOOGLE)
                    ?: Intent(Settings.ACTION_SETTINGS)
            )
            "play_store_gemini" -> listOf(
                Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${Diagnostics.PKG_GEMINI}")),
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=${Diagnostics.PKG_GEMINI}")
                )
            )
            "maps" -> listOf(appDetails(Diagnostics.PKG_MAPS))
            "waze" -> listOf(appDetails(Diagnostics.PKG_WAZE))
            "play_services" -> listOf(appDetails(Diagnostics.PKG_GMS))
            else -> listOf(Intent(Settings.ACTION_SETTINGS))
        }
    }

    private fun appDetails(packageName: String): Intent {
        return Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).setData(
            Uri.parse("package:$packageName")
        )
    }
}
