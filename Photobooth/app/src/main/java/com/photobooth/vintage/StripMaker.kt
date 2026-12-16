package com.photobooth.vintage

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint

object StripMaker {

    /** Four developed photos -> one tall strip with a black border. */
    fun compose(photos: List<Bitmap>): Bitmap {
        val strip = Bitmap.createBitmap(Config.STRIP_W, Config.STRIP_H, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(strip)
        canvas.drawColor(Color.BLACK)
        val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        photos.forEachIndexed { i, photo ->
            val top = Config.BORDER + i * (Config.PHOTO_H + Config.GAP)
            canvas.drawBitmap(photo, Config.BORDER.toFloat(), top.toFloat(), paint)
        }
        return strip
    }

    /** Two strips side by side = exactly one 4x6" postcard (SELPHY paper). Cut down the middle. */
    fun twoUp(strip: Bitmap): Bitmap {
        val sheet = Bitmap.createBitmap(strip.width * 2, strip.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(sheet)
        canvas.drawColor(Color.WHITE)
        canvas.drawBitmap(strip, 0f, 0f, null)
        canvas.drawBitmap(strip, strip.width.toFloat(), 0f, null)
        return sheet
    }
}
