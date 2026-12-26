package com.photobooth.vintage

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint

object StripMaker {

    /** The developed photos -> one tall strip with a black border (a bit deeper top and bottom than at the sides). */
    fun compose(photos: List<Bitmap>): Bitmap {
        val strip = Bitmap.createBitmap(Config.STRIP_W, Config.STRIP_H, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(strip)
        canvas.drawColor(Color.BLACK)
        val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        photos.forEachIndexed { i, photo ->
            val top = Config.BORDER_TB + i * (Config.PHOTO_H + Config.GAP)
            canvas.drawBitmap(photo, Config.BORDER_SIDE.toFloat(), top.toFloat(), paint)
        }
        return strip
    }

    /**
     * The sheet we hand to the printer: COPIES strips side by side with a thin strip of bare paper between
     * neighbours as a cutting guide, centred on a white 4x6" page (see Config for where the printer's
     * 98 x 148 mm of usable postcard sits).
     */
    fun printSheet(strip: Bitmap): Bitmap {
        val w = strip.width
        val h = strip.height
        val n = Config.COPIES
        val gap = Config.CUT_GAP
        val x0 = (Config.SHEET_W - (n * w + (n - 1) * gap)) / 2
        val y0 = (Config.SHEET_H - h) / 2 + Config.PRINT_SHIFT_Y

        val sheet = Bitmap.createBitmap(Config.SHEET_W, Config.SHEET_H, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(sheet)
        canvas.drawColor(Color.WHITE)
        for (i in 0 until n) {
            canvas.drawBitmap(strip, (x0 + i * (w + gap)).toFloat(), y0.toFloat(), null)
        }
        return sheet
    }
}
