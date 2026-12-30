package com.marcllorlor.batterandroidauto

import android.content.Context

object Prefs {
    private const val NAME = "batter_auto"
    const val KEY_STYLE = "style"
    const val KEY_AUTO_WALLPAPER = "auto_wallpaper"

    fun style(context: Context): String =
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)
            .getString(KEY_STYLE, "default") ?: "default"

    fun setStyle(context: Context, style: String) {
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_STYLE, style)
            .apply()
    }

    fun autoWallpaper(context: Context): Boolean =
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_AUTO_WALLPAPER, false)

    fun setAutoWallpaper(context: Context, enabled: Boolean) {
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_AUTO_WALLPAPER, enabled)
            .apply()
    }
}
