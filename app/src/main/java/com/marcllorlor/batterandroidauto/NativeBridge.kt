package com.marcllorlor.batterandroidauto

import android.webkit.JavascriptInterface
import org.json.JSONObject

class NativeBridge(private val activity: MainActivity) {
    @JavascriptInterface
    fun getDiagnostics(): String = Diagnostics.collect(activity).toString()

    @JavascriptInterface
    fun applyWallpaper(styleId: String): String {
        val ok = WallpaperRenderer.apply(activity, styleId)
        return JSONObject().put("ok", ok).put("style", styleId).toString()
    }

    @JavascriptInterface
    fun setAutoWallpaper(enabled: Boolean) {
        Prefs.setAutoWallpaper(activity, enabled)
    }

    @JavascriptInterface
    fun saveStyle(styleId: String) {
        Prefs.setStyle(activity, styleId)
    }

    @JavascriptInterface
    fun openTarget(target: String, packageName: String?) {
        activity.runOnUiThread {
            SettingsLauncher.open(activity, target, packageName)
        }
    }
}
