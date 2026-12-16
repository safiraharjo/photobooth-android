package com.photobooth.vintage

/** Everything you might want to tweak lives here. */
object Config {
    const val SHOT_COUNT = 4
    const val COUNTDOWN_SECONDS = 3

    /** How long the white "flash" screen is on before the shutter fires. */
    const val FLASH_LEAD_MS = 350L
    const val PAUSE_BETWEEN_SHOTS_MS = 400L

    /** false = photos are saved the way other people see you (like a real booth). true = mirror image. */
    const val MIRROR_PHOTOS = false

    /** true = classic black & white booth look, false = faded warm colour. */
    const val BLACK_AND_WHITE = true

    /** Print two copies of the strip side by side on one 4x6" sheet (cut down the middle). */
    const val PRINT_TWO_UP = true

    const val GALLERY_FOLDER = "Photobooth"

    // ---- strip geometry, in pixels: 1200 x 3600 = a 2x6 inch strip at 600 dpi ----
    const val STRIP_W = 1200
    const val STRIP_H = 3600
    const val BORDER = 72
    const val GAP = 48
    const val PHOTO_W = STRIP_W - 2 * BORDER                                           // 1056
    const val PHOTO_H = (STRIP_H - 2 * BORDER - (SHOT_COUNT - 1) * GAP) / SHOT_COUNT   // 828
}
