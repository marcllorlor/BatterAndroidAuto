package com.marcllorlor.batterandroidauto

import android.app.UiModeManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class CarModeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != UiModeManager.ACTION_ENTER_CAR_MODE) return
        if (!Prefs.autoWallpaper(context)) return
        WallpaperRenderer.apply(context, Prefs.style(context))
    }
}
