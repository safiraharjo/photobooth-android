package com.photobooth.vintage

/** Everything you might want to tweak lives here. */
object Config {
    const val SHOT_COUNT = 3
    const val COUNTDOWN_SECONDS = 3

    /** How long the white "flash" screen is on before the shutter fires. */
    const val FLASH_LEAD_MS = 350L
    const val PAUSE_BETWEEN_SHOTS_MS = 400L

    /** false = photos are saved the way other people see you (like a real booth). true = mirror image. */
    const val MIRROR_PHOTOS = false

    /** true = classic black & white booth look, false = faded warm colour. */
    const val BLACK_AND_WHITE = true

    /** Print two copies of the strip side by side on one 4x6" sheet = exactly what a SELPHY postcard holds. */
    const val PRINT_TWO_UP = true

    const val GALLERY_FOLDER = "Photobooth"

    // ---- strip geometry, in pixels: 1200 x 3600 = a 2x6 inch strip at 600 dpi ----
    // 3 portrait photos (~1.64" x 1.82") with a 0.18" black border and 0.09" black gaps.
    const val STRIP_W = 1200
    const val STRIP_H = 3600
    const val BORDER = 108
    const val GAP = 54
    const val PHOTO_W = STRIP_W - 2 * BORDER                                           // 984
    const val PHOTO_H = (STRIP_H - 2 * BORDER - (SHOT_COUNT - 1) * GAP) / SHOT_COUNT   // 1092
}
