package com.marcllorlor.batterandroidauto

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.min

object WallpaperRenderer {
    fun apply(context: Context, styleId: String): Boolean {
        return try {
            val bitmap = render(styleId, 1920, 1080)
            WallpaperManager.getInstance(context).setBitmap(bitmap)
            Prefs.setStyle(context, styleId)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun render(styleId: String, width: Int, height: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        when (styleId) {
            "nothing" -> drawNothing(canvas, width, height)
            "pixel" -> drawPixel(canvas, width, height)
            "iphone" -> drawIphone(canvas, width, height)
            "hyperos" -> drawHyperOs(canvas, width, height)
            else -> drawDefault(canvas, width, height)
        }
        return bitmap
    }

    private fun fill(canvas: Canvas, color: Int) {
        canvas.drawColor(color)
    }

    private fun drawDefault(canvas: Canvas, w: Int, h: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.shader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            intArrayOf(Color.parseColor("#10141C"), Color.parseColor("#1B2838"), Color.parseColor("#0E1A24")),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        paint.shader = RadialGradient(
            w * 0.72f, h * 0.28f, min(w, h) * 0.55f,
            Color.parseColor("#553DDC97"), Color.TRANSPARENT, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
    }

    private fun drawNothing(canvas: Canvas, w: Int, h: Int) {
        fill(canvas, Color.parseColor("#050505"))
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = Color.parseColor("#2A2A2A")
        val step = 28f
        var y = 18f
        while (y < h) {
            var x = 18f
            while (x < w) {
                canvas.drawCircle(x, y, 2.2f, paint)
                x += step
            }
            y += step
        }
        paint.color = Color.parseColor("#D71921")
        canvas.drawCircle(w * 0.86f, h * 0.18f, 18f, paint)
        paint.shader = RadialGradient(
            w * 0.2f, h * 0.8f, min(w, h) * 0.45f,
            Color.parseColor("#33FFFFFF"), Color.TRANSPARENT, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
    }

    private fun drawPixel(canvas: Canvas, w: Int, h: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.shader = LinearGradient(
            0f, 0f, 0f, h.toFloat(),
            Color.parseColor("#E8F0FE"), Color.parseColor("#F8F4EC"), Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        paint.shader = null
        paint.color = Color.parseColor("#D2E3FC")
        canvas.drawRoundRect(RectF(w * 0.08f, h * 0.12f, w * 0.46f, h * 0.58f), 80f, 80f, paint)
        paint.color = Color.parseColor("#FCE8B2")
        canvas.drawRoundRect(RectF(w * 0.52f, h * 0.22f, w * 0.92f, h * 0.78f), 90f, 90f, paint)
        paint.color = Color.parseColor("#C8E6C9")
        canvas.drawCircle(w * 0.28f, h * 0.78f, h * 0.16f, paint)
        paint.color = Color.parseColor("#F8BBD0")
        canvas.drawCircle(w * 0.78f, h * 0.16f, h * 0.12f, paint)
    }

    private fun drawIphone(canvas: Canvas, w: Int, h: Int) {
        fill(canvas, Color.parseColor("#05060A"))
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val blobs = listOf(
            Triple(0.22f, 0.30f, "#7B5CFF"),
            Triple(0.70f, 0.22f, "#FF5C8A"),
            Triple(0.55f, 0.72f, "#3DDCFF"),
            Triple(0.18f, 0.78f, "#FFB347")
        )
        blobs.forEach { (x, y, color) ->
            paint.shader = RadialGradient(
                w * x, h * y, min(w, h) * 0.38f,
                Color.parseColor(color), Color.TRANSPARENT, Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        }
        paint.shader = LinearGradient(
            0f, 0f, 0f, h.toFloat(),
            Color.parseColor("#66000000"), Color.parseColor("#99000000"), Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
    }

    private fun drawHyperOs(canvas: Canvas, w: Int, h: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.shader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            intArrayOf(
                Color.parseColor("#071428"),
                Color.parseColor("#123A6B"),
                Color.parseColor("#1E6F8C"),
                Color.parseColor("#F28C28")
            ),
            floatArrayOf(0f, 0.38f, 0.72f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        paint.shader = RadialGradient(
            w * 0.8f, h * 0.2f, min(w, h) * 0.4f,
            Color.parseColor("#66FFFFFF"), Color.TRANSPARENT, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
    }
}
