package com.photobooth.vintage

/** Everything you might want to tweak lives here. */
object Config {
    const val SHOT_COUNT = 3
    const val COUNTDOWN_SECONDS = 3

    /** How long the white "flash" screen is on before the shutter fires. */
    const val FLASH_LEAD_MS = 350L
    const val PAUSE_BETWEEN_SHOTS_MS = 400L

    /** true = saved photos are mirrored, exactly like the live preview. false = the way other people see you. */
    const val MIRROR_PHOTOS = true

    /** true = classic black & white booth look, false = faded warm colour. */
    const val BLACK_AND_WHITE = true

    /** Print two copies of the strip side by side on one 4x6" sheet = exactly what a SELPHY postcard holds. */
    const val PRINT_TWO_UP = true

    /**
     * Bare-paper gap between the two strips on the print, as a cutting guide. 24 px = 1 mm. Keep it even.
     * Both strips keep their full, equal borders; the whole sheet shrinks about 1% to make room.
     */
    const val CUT_GAP = 24

    const val GALLERY_FOLDER = "Photobooth"

    // ---- strip geometry, in pixels: 1202 x 3606 = a 2x6 inch strip (1:3) at ~600 dpi ----
    // Three photos of exactly 22:25 (about 41 x 46.5 mm on a 2x6" strip). The black border is the same
    // width on all four sides (4.9 mm); the black gaps between photos are 1.5 mm.
    // Trade-off: on a 2x6" strip with three photos, thinner border = bigger photos = a squarer photo shape.
    const val STRIP_W = 1202
    const val STRIP_H = 3606
    const val BORDER = 117
    const val GAP = 36
    const val PHOTO_W = STRIP_W - 2 * BORDER                                           // 968
    const val PHOTO_H = (STRIP_H - 2 * BORDER - (SHOT_COUNT - 1) * GAP) / SHOT_COUNT   // 1100

    // ---- caption printed in the bottom-right of the strip's border ----
    const val CAPTION_MAIN = "SAFIRA\u2019S 30"          // then a superscript "th", then the emoji
    const val CAPTION_SUP = "th"
    const val CAPTION_TAIL = " \uD83C\uDF78"             // cocktail glass
    const val CAPTION_SIZE_PX = 52f                      // about 6 pt on the printed strip
    val CAPTION_COLOR: Int = 0xFFC4C4C4.toInt()          // light grey
}
