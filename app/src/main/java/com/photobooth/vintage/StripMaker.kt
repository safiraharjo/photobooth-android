package com.photobooth.vintage

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface

object StripMaker {

    /** The developed photos -> one tall strip with an even black border, plus the caption. */
    fun compose(photos: List<Bitmap>): Bitmap {
        val strip = Bitmap.createBitmap(Config.STRIP_W, Config.STRIP_H, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(strip)
        canvas.drawColor(Color.BLACK)
        val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        photos.forEachIndexed { i, photo ->
            val top = Config.BORDER + i * (Config.PHOTO_H + Config.GAP)
            canvas.drawBitmap(photo, Config.BORDER.toFloat(), top.toFloat(), paint)
        }
        drawCaption(canvas)
        return strip
    }

    /**
     * "SAFIRA'S 30th [cocktail]" in small light-grey serif, right-aligned with the photos' right edge and
     * centred vertically in the bottom border. The "th" is a smaller, raised superscript.
     */
    private fun drawCaption(canvas: Canvas) {
        val main = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Config.CAPTION_COLOR
            textSize = Config.CAPTION_SIZE_PX
            typeface = Typeface.SERIF
        }
        val sup = Paint(main).apply { textSize = Config.CAPTION_SIZE_PX * 0.6f }

        val w1 = main.measureText(Config.CAPTION_MAIN)
        val w2 = sup.measureText(Config.CAPTION_SUP)
        val w3 = main.measureText(Config.CAPTION_TAIL)

        val bounds = Rect()
        main.getTextBounds(Config.CAPTION_MAIN, 0, Config.CAPTION_MAIN.length, bounds)
        val capHeight = bounds.height().toFloat()

        val right = (Config.STRIP_W - Config.BORDER).toFloat()
        val centerY = Config.STRIP_H - Config.BORDER / 2f
        val baseline = centerY + capHeight / 2f

        var x = right - (w1 + w2 + w3)
        canvas.drawText(Config.CAPTION_MAIN, x, baseline, main)
        x += w1
        canvas.drawText(Config.CAPTION_SUP, x, baseline - capHeight * 0.45f, sup)
        x += w2
        canvas.drawText(Config.CAPTION_TAIL, x, baseline, main)
    }

    /**
     * Two full strips side by side with a thin strip of bare paper between them as a cutting guide.
     * Each strip keeps its complete, even border. The sheet is padded with white top and bottom so it is
     * exactly 2:3 (a 4x6" postcard); the printer then shrinks the whole sheet by about 1%.
     */
    fun twoUp(strip: Bitmap): Bitmap {
        val w = strip.width
        val h = strip.height
        val sheetW = w * 2 + Config.CUT_GAP
        val sheetH = sheetW * 3 / 2
        val top = ((sheetH - h) / 2).toFloat()

        val sheet = Bitmap.createBitmap(sheetW, sheetH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(sheet)
        canvas.drawColor(Color.WHITE)
        canvas.drawBitmap(strip, 0f, top, null)
        canvas.drawBitmap(strip, (w + Config.CUT_GAP).toFloat(), top, null)
        return sheet
    }
}
