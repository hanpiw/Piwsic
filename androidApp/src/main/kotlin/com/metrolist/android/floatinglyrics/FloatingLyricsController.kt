package com.metrolist.android.floatinglyrics

import android.content.Context
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import com.metrolist.android.widget.widgetScreenInteractive
import com.metrolist.shared.api.lyrics.LyricsUtils
import com.metrolist.shared.model.LyricsWithProvider
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.isVideoSong
import com.metrolist.shared.repository.LyricsRepository
import com.metrolist.shared.settings.FloatingLyricsSecondLine
import com.metrolist.shared.settings.Settings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import timber.log.Timber
import kotlin.math.roundToLong
import android.provider.Settings as AndroidSettings

/** Shows the current lyric over other apps while music plays and this app is in the background. */
internal class FloatingLyricsController(
    private val context: Context,
    private val lyricsRepository: LyricsRepository,
    private val currentSong: StateFlow<SongItem?>,
    private val isPlaying: Flow<Boolean>,
    private val positionMs: () -> Long,
    private val playbackSpeed: () -> Float,
) {
    /** [scope] must run on the main thread, which owns both the window and the player position. */
    fun start(scope: CoroutineScope) {
        scope.launch {
            snapshotFlow { Settings.shared.floatingLyricsEnabled }.collectLatest { enabled ->
                if (enabled) observeVisibility()
            }
        }
    }

    private suspend fun observeVisibility() {
        val inBackground =
            ProcessLifecycleOwner
                .get()
                .lifecycle.currentStateFlow
                .map { !it.isAtLeast(Lifecycle.State.STARTED) }
                .distinctUntilChanged()
        combine(
            inBackground,
            isPlaying,
            widgetScreenInteractive(context),
            snapshotFlow { Settings.shared.floatingLyricsHideWhenPaused },
        ) { background, playing, interactive, hideWhenPaused ->
            background && interactive && (playing || !hideWhenPaused)
        }.distinctUntilChanged()
            .collectLatest { visible ->
                // The permission can change in system settings at any time, so check it whenever the window is due.
                if (visible && AndroidSettings.canDrawOverlays(context)) showLyrics()
            }
    }

    private suspend fun showLyrics() {
        val maxOpacity = maxFloatingLyricsOpacity(context)
        val window = FloatingLyricsWindow(context, FloatingLyricsStyle.fromSettings(maxOpacity))
        try {
            if (!window.show()) return
            coroutineScope {
                launch {
                    snapshotFlow { FloatingLyricsStyle.fromSettings(maxOpacity) }.collect(window::setStyle)
                }
                currentSong.distinctUntilChangedBy { it?.id }.collectLatest { song ->
                    window.render(null)
                    if (song == null) return@collectLatest
                    val songOffsetMs = lyricsRepository.getLyricsOffset(song.id)
                    timelines(song).collectLatest { followPlayback(window, it, songOffsetMs) }
                }
            }
        } finally {
            window.remove()
        }
    }

    private suspend fun followPlayback(
        window: FloatingLyricsWindow,
        timeline: FloatingLyricsTimeline,
        songOffsetMs: Int,
    ) {
        if (timeline.isEmpty) awaitCancellation()
        while (true) {
            val offsetMs = LyricsUtils.combinedLyricsOffsetMs(songOffsetMs, Settings.shared.globalLyricsOffsetMs)
            val position = LyricsUtils.lyricsPositionForOffset(positionMs(), offsetMs) + LOOK_AHEAD_MS
            window.render(timeline.frameAt(position))
            val untilChange =
                timeline.nextChangeAfter(position)?.let { ((it - position) / playbackSpeed().coerceAtLeast(MIN_SPEED)).roundToLong() }
            // The upper bound picks up seeks and pauses, which move the position without an event here.
            delay((untilChange ?: MAX_WAIT_MS).coerceIn(MIN_WAIT_MS, MAX_WAIT_MS))
        }
    }

    /** Emits again when a better source or a translation arrives. Lyrics without timing emit nothing. */
    private fun timelines(song: SongItem): Flow<FloatingLyricsTimeline> =
        channelFlow {
            var published: LyricsWithProvider? = null

            suspend fun publish(
                lyrics: LyricsWithProvider,
                allowRemoteTranslation: Boolean,
            ) {
                val entries = LyricsUtils.parseLyrics(lyrics.lyrics)
                if (!LyricsUtils.hasPlaybackTiming(entries)) return
                val enriched =
                    lyricsRepository.enrichLyricsEntries(song.id, entries, allowRemoteTranslation = allowRemoteTranslation)
                val settings = Settings.shared
                send(FloatingLyricsTimeline(enriched, settings.isLyricsRomanizationActive && settings.lyricsRomanizeAsMain))
            }

            try {
                val result =
                    lyricsRepository.getLyrics(
                        videoId = song.id,
                        title = song.title,
                        artist = song.artists.joinToString { it.name },
                        duration = song.duration?.takeIf { it > 0L }?.times(1000L),
                        album = song.album?.name,
                        isVideoContext = song.isVideoSong,
                        onLyricsAvailable = { candidate ->
                            published = candidate
                            publish(candidate, allowRemoteTranslation = false)
                        },
                    ) ?: return@channelFlow
                if (result != published) publish(result, allowRemoteTranslation = false)
                if (Settings.shared.floatingLyricsSecondLine == FloatingLyricsSecondLine.TRANSLATION) {
                    publish(result, allowRemoteTranslation = true)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Timber.w(error, "Floating lyrics could not load")
            }
        }.conflate().flowOn(Dispatchers.Default)

    private companion object {
        /** Starts a line slightly early, like the lyrics view, so the text is up when it is sung. */
        const val LOOK_AHEAD_MS = 100L
        const val MIN_WAIT_MS = 16L
        const val MAX_WAIT_MS = 500L
        const val MIN_SPEED = 0.1f
    }
}
