package com.marcllorlor.batterandroidauto

import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import org.json.JSONObject

object Diagnostics {
    const val PKG_ANDROID_AUTO = "com.google.android.projection.gearhead"
    const val PKG_MAPS = "com.google.android.apps.maps"
    const val PKG_WAZE = "com.waze"
    const val PKG_GEMINI = "com.google.android.apps.bard"
    const val PKG_GOOGLE = "com.google.android.googlequicksearchbox"
    const val PKG_GMS = "com.google.android.gms"

    fun collect(context: Context): JSONObject {
        val pm = context.packageManager
        val power = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val uiMode = context.getSystemService(Context.UI_MODE_SERVICE) as UiModeManager
        val assistant = Settings.Secure.getString(context.contentResolver, "assistant").orEmpty()
        val voiceService = Settings.Secure.getString(
            context.contentResolver,
            "voice_interaction_service"
        ).orEmpty()
        val defaultAssistApp = Settings.Secure.getString(
            context.contentResolver,
            "assistant"
        ).orEmpty()

        val googleIsAssistant = assistant.contains(PKG_GOOGLE) ||
            voiceService.contains(PKG_GOOGLE) ||
            assistant.contains("google")
        val geminiInstalled = installed(pm, PKG_GEMINI)

        return JSONObject()
            .put("native", true)
            .put("manufacturer", Build.MANUFACTURER)
            .put("brand", Build.BRAND)
            .put("model", Build.MODEL)
            .put("device", marketName())
            .put("android", Build.VERSION.RELEASE)
            .put("sdk", Build.VERSION.SDK_INT)
            .put("hyperos", systemProperty("ro.mi.os.version.name").ifBlank {
                systemProperty("ro.miui.ui.version.name")
            })
            .put("carMode", uiMode.currentModeType == Configuration.UI_MODE_TYPE_CAR)
            .put("style", Prefs.style(context))
            .put("autoWallpaper", Prefs.autoWallpaper(context))
            .put("androidAuto", appInfo(pm, power, PKG_ANDROID_AUTO))
            .put("maps", appInfo(pm, power, PKG_MAPS))
            .put("waze", appInfo(pm, power, PKG_WAZE))
            .put("gemini", appInfo(pm, power, PKG_GEMINI))
            .put("googleApp", appInfo(pm, power, PKG_GOOGLE))
            .put("playServices", appInfo(pm, power, PKG_GMS))
            .put("assistantSetting", defaultAssistApp)
            .put("voiceInteractionService", voiceService)
            .put("googleIsDefaultAssistant", googleIsAssistant)
            .put("geminiInstalled", geminiInstalled)
            .put(
                "geminiLikelyActive",
                geminiInstalled && googleIsAssistant
            )
    }

    private fun appInfo(
        pm: PackageManager,
        power: PowerManager,
        packageName: String
    ): JSONObject {
        val present = installed(pm, packageName)
        val version = if (present) {
            try {
                pm.getPackageInfo(packageName, 0).versionName ?: ""
            } catch (_: Exception) {
                ""
            }
        } else {
            ""
        }
        val unrestricted = if (present) {
            power.isIgnoringBatteryOptimizations(packageName)
        } else {
            false
        }
        return JSONObject()
            .put("installed", present)
            .put("version", version)
            .put("batteryUnrestricted", unrestricted)
    }

    private fun installed(pm: PackageManager, packageName: String): Boolean {
        return try {
            pm.getPackageInfo(packageName, 0)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun marketName(): String {
        val market = systemProperty("ro.product.marketname")
        return market.ifBlank { Build.MODEL }
    }

    private fun systemProperty(key: String): String {
        return try {
            val clazz = Class.forName("android.os.SystemProperties")
            val method = clazz.getMethod("get", String::class.java)
            (method.invoke(null, key) as? String).orEmpty()
        } catch (_: Exception) {
            ""
        }
    }
}
