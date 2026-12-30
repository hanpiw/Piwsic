package com.metrolist.android.floatinglyrics

import com.metrolist.shared.api.lyrics.LyricsUtils
import com.metrolist.shared.model.LyricsEntry
import com.metrolist.shared.model.WordTimestamp

internal data class FloatingLyricsFrame(
    val text: String,
    /** How much of [text] has been sung, or null when the line has no word timing. */
    val sungLength: Int?,
    val translation: String?,
    val nextText: String?,
)

/** Finds the line to show at a position and when that next changes, so nothing has to redraw every frame. */
internal class FloatingLyricsTimeline(
    entries: List<LyricsEntry>,
    romanizeAsMain: Boolean,
) {
    private class WordStep(
        val startMs: Long,
        val endIndex: Int,
    )

    private class Line(
        val startMs: Long,
        val endMs: Long,
        val text: String,
        val translation: String?,
        val steps: List<WordStep>,
    )

    private val lines: List<Line>

    init {
        val timed = entries.filterNot { it.isBackground }.sortedBy { it.time }
        lines =
            timed.mapIndexedNotNull { index, entry ->
                val romanized = entry.romanizedText?.takeIf { romanizeAsMain && it.isNotBlank() }
                val text = (romanized ?: entry.text).trim()
                // A blank entry marks an instrumental break. It ends the line before it.
                if (text.isEmpty()) return@mapIndexedNotNull null
                Line(
                    startMs = entry.time,
                    endMs = lineEnd(entry, timed.getOrNull(index + 1)),
                    text = text,
                    translation = entry.translatedText?.trim()?.takeIf { it.isNotEmpty() && !it.equals(text, ignoreCase = true) },
                    steps = wordSteps(text, if (romanized == null) entry.words else entry.romanizedWords),
                )
            }
    }

    val isEmpty: Boolean get() = lines.isEmpty()

    fun frameAt(positionMs: Long): FloatingLyricsFrame? {
        val index = lastStartedIndex(positionMs)
        val line = lines.getOrNull(index)?.takeIf { positionMs < it.endMs } ?: return null
        return FloatingLyricsFrame(
            text = line.text,
            sungLength = if (line.steps.isEmpty()) null else line.steps.lastOrNull { it.startMs <= positionMs }?.endIndex ?: 0,
            translation = line.translation,
            nextText = lines.getOrNull(index + 1)?.text,
        )
    }

    /** The first position after [positionMs] where [frameAt] can return something else. */
    fun nextChangeAfter(positionMs: Long): Long? {
        val index = lastStartedIndex(positionMs)
        val current = lines.getOrNull(index)?.takeIf { positionMs < it.endMs }
        return listOfNotNull(
            current?.endMs,
            current?.steps?.firstOrNull { it.startMs > positionMs }?.startMs,
            lines.getOrNull(index + 1)?.startMs,
        ).minOrNull()
    }

    private fun lastStartedIndex(positionMs: Long): Int {
        var low = 0
        var high = lines.size
        while (low < high) {
            val mid = (low + high) ushr 1
            if (lines[mid].startMs <= positionMs) low = mid + 1 else high = mid
        }
        return low - 1
    }

    private fun lineEnd(
        entry: LyricsEntry,
        next: LyricsEntry?,
    ): Long {
        val sungUntil = LyricsUtils.getLineEndTime(entry, next, LyricsUtils.FINAL_DYNAMIC_LINE_DURATION_MS)
        return when {
            next == null -> sungUntil
            next.time - sungUntil <= MAX_HELD_GAP_MS -> next.time
            else -> sungUntil + LINGER_MS
        }
    }

    private fun wordSteps(
        text: String,
        words: List<WordTimestamp>?,
    ): List<WordStep> {
        val timed = words.orEmpty().filter { !it.isBackground && !it.isLineTimed && it.text.isNotBlank() }
        if (timed.none { it.endTime > it.startTime }) return emptyList()
        var searchFrom = 0
        return timed.map { word ->
            val token = word.text.trim()
            val start = text.indexOf(token, searchFrom)
            // Words that do not spell out the line cannot be highlighted in it.
            if (start < 0) return emptyList()
            searchFrom = start + token.length
            WordStep((word.startTime * 1000).toLong(), searchFrom)
        }
    }

    private companion object {
        /** Shorter pauses between lines keep the sung line instead of blinking. */
        const val MAX_HELD_GAP_MS = 4_000L
        const val LINGER_MS = 1_000L
    }
}
