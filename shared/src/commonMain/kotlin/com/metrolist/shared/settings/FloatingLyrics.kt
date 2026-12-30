package com.metrolist.shared.settings

/** Screen edge the floating lyrics hang from. Stored by ordinal, so only append entries. */
enum class FloatingLyricsAnchor {
    BOTTOM,
    CENTER,
    TOP,
}

/** What the smaller line under the current lyric shows. Stored by ordinal, so only append entries. */
enum class FloatingLyricsSecondLine {
    NEXT_LINE,
    TRANSLATION,
    NONE,
}

val FloatingLyricsTextSizeRange = 12f..32f

/** Distance from the anchored edge, as a share of the screen height. */
val FloatingLyricsOffsetRange = 0f..0.4f

const val MIN_FLOATING_LYRICS_OPACITY = 0.3f
