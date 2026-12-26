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

    /** How many copies of the strip go side by side on each print (1 = just the one strip, 2 or 3 = a cut-apart sheet). */
    const val COPIES = 2

    /** Bare-paper gap between neighbouring strips on the print, as a cutting guide. 12 px = about 0.5 mm (23 px = 1 mm). */
    const val CUT_GAP = 12

    const val GALLERY_FOLDER = "Photobooth"

    // ---- the print sheet: a 4x6" page (what Android sends the SELPHY) at 600 dpi ----
    // Measured from a real CP1500 print: it enlarges that page ~3.5% (so 1 px lands as ~0.0438 mm on the
    // paper, i.e. ~22.8 px per printed mm) and only the postcard between the tear-off perforations
    // (about 98 x 148 mm) is yours; it also sits ~1 mm lower than centre. The strips are centred in that
    // area with plain white paper around them. If a print comes out shifted, nudge PRINT_SHIFT_Y
    // (23 px = 1 mm; positive = strips move down on the paper).
    const val SHEET_W = 2400
    const val SHEET_H = 3600
    const val PRINT_SHIFT_Y = 26

    // ---- one strip ----
    // Photos: 868 x 1050 px = 38.0 x 46.0 mm. Around them a black border of 68 px = 3.0 mm on the left and
    // right and 78 px = 3.4 mm on the top and bottom, with 36 px = 1.6 mm black gaps between the photos.
    // So a strip is 1004 x 3378 px = 44.0 x 148.0 mm, and two strips plus the cut gap use 88.5 of the 98 mm of
    // paper width (about 4.8 mm of white either side).
    // The strip is already as tall as the printer can print (about 148 mm), so a thicker top/bottom border
    // means shorter photos (and the other way round). The side borders can be changed freely: 23 px = 1 mm.
    // 4 shots of this size will not fit a strip.
    const val PHOTO_W = 868
    const val PHOTO_H = 1050
    const val BORDER_SIDE = 68
    const val BORDER_TB = 78
    const val GAP = 36
    const val STRIP_W = PHOTO_W + 2 * BORDER_SIDE
    const val STRIP_H = SHOT_COUNT * PHOTO_H + (SHOT_COUNT - 1) * GAP + 2 * BORDER_TB
}
