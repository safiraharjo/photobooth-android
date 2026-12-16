package com.photobooth.vintage

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import java.util.Random
import kotlin.math.min

/**
 * Turns a raw camera JPEG into a "came out of an old photobooth" frame:
 * soft focus, blown-out flash highlights, crushed shadows, faded blacks,
 * vignette, film grain, a warm tint, and a few specks of dust.
 */
object VintageFilter {

    fun develop(jpeg: ByteArray, rotationDegrees: Int, outW: Int, outH: Int): Bitmap {
        val upright = decodeUpright(jpeg, rotationDegrees, outW)
        val framed = cropAndScale(upright, outW, outH)
        applyLook(framed)
        addDust(framed)
        return framed
    }

    /** Decode (down-sampled so we never blow the memory budget) and rotate/mirror to upright. */
    private fun decodeUpright(jpeg: ByteArray, rotationDegrees: Int, wantedShortSide: Int): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(jpeg, 0, jpeg.size, bounds)

        val shortSide = min(bounds.outWidth, bounds.outHeight)
        var sample = 1
        while (shortSide / (sample * 2) >= wantedShortSide) sample *= 2

        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = BitmapFactory.decodeByteArray(jpeg, 0, jpeg.size, opts)
            ?: throw IllegalStateException("Could not decode the photo")

        val matrix = Matrix()
        matrix.postRotate(rotationDegrees.toFloat())
        if (Config.MIRROR_PHOTOS) matrix.postScale(-1f, 1f)
        return Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
    }

    /** Centre-crop to the strip's photo shape (same crop the viewfinder window shows). */
    private fun cropAndScale(src: Bitmap, outW: Int, outH: Int): Bitmap {
        val targetAspect = outW.toFloat() / outH.toFloat()
        val srcAspect = src.width.toFloat() / src.height.toFloat()
        val cropW: Int
        val cropH: Int
        if (srcAspect > targetAspect) {
            cropH = src.height
            cropW = (src.height * targetAspect).toInt()
        } else {
            cropW = src.width
            cropH = (src.width / targetAspect).toInt()
        }
        val x = (src.width - cropW) / 2
        val y = (src.height - cropH) / 2
        val cropped = Bitmap.createBitmap(src, x, y, cropW, cropH)

        // Shrink then enlarge: a cheap soft-focus lens.
        val soft = Bitmap.createScaledBitmap(cropped, (outW * 0.8f).toInt(), (outH * 0.8f).toInt(), true)
        val scaled = Bitmap.createScaledBitmap(soft, outW, outH, true)
        return scaled.copy(Bitmap.Config.ARGB_8888, true)   // guarantee it is mutable
    }

    private fun applyLook(bmp: Bitmap) {
        val w = bmp.width
        val h = bmp.height
        val px = IntArray(w * h)
        bmp.getPixels(px, 0, w, 0, 0, w, h)

        val rnd = Random()
        val cx = w / 2f
        val cy = h / 2f
        val maxD2 = cx * cx + cy * cy
        val mono = Config.BLACK_AND_WHITE

        for (y in 0 until h) {
            val dy = y - cy
            for (x in 0 until w) {
                val i = y * w + x
                val c = px[i]
                var r = ((c shr 16) and 0xFF) / 255f
                var g = ((c shr 8) and 0xFF) / 255f
                var b = (c and 0xFF) / 255f
                val lum = 0.299f * r + 0.587f * g + 0.114f * b

                if (mono) {
                    // silver-gelatin black & white with a faint warm cast
                    r = lum * 1.04f
                    g = lum
                    b = lum * 0.90f
                } else {
                    // faded colour: pull saturation down 45% and warm it up
                    r = (lum + (r - lum) * 0.55f) * 1.05f
                    g = lum + (g - lum) * 0.55f
                    b = (lum + (b - lum) * 0.55f) * 0.90f
                }

                val dx = x - cx
                val vignette = 1f - 0.5f * ((dx * dx + dy * dy) / maxD2)
                val grain = (rnd.nextFloat() - 0.5f) * 0.14f

                val ro = shade(r, vignette, grain)
                val go = shade(g, vignette, grain)
                val bo = shade(b, vignette, grain)
                px[i] = (0xFF shl 24) or (ro shl 16) or (go shl 8) or bo
            }
        }
        bmp.setPixels(px, 0, w, 0, 0, w, h)
    }

    private fun shade(v: Float, vignette: Float, grain: Float): Int {
        // flash exposure + punchy contrast: highlights blow out, shadows crush
        var t = (v * 1.10f - 0.5f) * 1.35f + 0.5f
        t = t * vignette + grain
        // faded print: blacks never get fully black, whites never fully white
        t = 0.05f + t.coerceIn(0f, 1f) * 0.90f
        return (t * 255f + 0.5f).toInt()
    }

    private fun addDust(bmp: Bitmap) {
        val canvas = Canvas(bmp)
        val rnd = Random()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        repeat(16) {
            paint.color = if (rnd.nextBoolean()) Color.argb(70, 255, 255, 255) else Color.argb(60, 0, 0, 0)
            canvas.drawCircle(
                rnd.nextFloat() * bmp.width,
                rnd.nextFloat() * bmp.height,
                1.5f + rnd.nextFloat() * 3.5f,
                paint
            )
        }

        paint.color = Color.argb(45, 255, 255, 255)
        paint.strokeWidth = 1.5f
        repeat(rnd.nextInt(3)) {
            val x = rnd.nextFloat() * bmp.width
            canvas.drawLine(x, 0f, x + (rnd.nextFloat() - 0.5f) * 20f, bmp.height.toFloat(), paint)
        }
    }
}
