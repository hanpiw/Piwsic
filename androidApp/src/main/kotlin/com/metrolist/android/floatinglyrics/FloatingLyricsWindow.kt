package com.metrolist.android.floatinglyrics

import android.content.Context
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import android.view.Gravity
import android.view.WindowManager
import com.metrolist.shared.settings.FloatingLyricsAnchor
import timber.log.Timber
import kotlin.math.roundToInt

/** The overlay window. It never takes touches or focus, so the app underneath keeps both. Main thread only. */
internal class FloatingLyricsWindow(
    context: Context,
    private var style: FloatingLyricsStyle,
) {
    private val windowContext = overlayContext(context)
    private val windowManager = requireNotNull(windowContext.getSystemService(WindowManager::class.java))
    private val view = FloatingLyricsView(windowContext)
    private val params = floatingLyricsLayoutParams()
    private var frame: FloatingLyricsFrame? = null
    private var isAttached = false

    fun show(): Boolean {
        place()
        view.onDisplayChanged = ::updatePlacement
        isAttached =
            try {
                windowManager.addView(view, params)
                true
            } catch (error: WindowManager.BadTokenException) {
                Timber.w(error, "Floating lyrics are not allowed over other apps")
                false
            } catch (error: SecurityException) {
                Timber.w(error, "Floating lyrics are not allowed over other apps")
                false
            }
        return isAttached
    }

    fun render(frame: FloatingLyricsFrame?) {
        this.frame = frame
        view.render(frame, style)
    }

    fun setStyle(style: FloatingLyricsStyle) {
        this.style = style
        view.render(frame, style)
        updatePlacement()
    }

    fun remove() {
        if (!isAttached) return
        isAttached = false
        windowManager.removeViewImmediate(view)
    }

    private fun updatePlacement() {
        place()
        if (isAttached) windowManager.updateViewLayout(view, params)
    }

    private fun place() {
        val edge =
            when (style.anchor) {
                FloatingLyricsAnchor.BOTTOM -> Gravity.BOTTOM
                FloatingLyricsAnchor.CENTER -> Gravity.CENTER_VERTICAL
                FloatingLyricsAnchor.TOP -> Gravity.TOP
            }
        params.gravity = edge or Gravity.CENTER_HORIZONTAL
        params.y =
            if (style.anchor == FloatingLyricsAnchor.CENTER) {
                0
            } else {
                (windowContext.resources.displayMetrics.heightPixels * style.offset).roundToInt()
            }
        // The limit counts the window's own alpha. Translucent views inside an opaque window would still block touches.
        params.alpha = style.opacity
    }
}

@Suppress("DEPRECATION")
private val overlayType: Int =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
    } else {
        WindowManager.LayoutParams.TYPE_PHONE
    }

private fun floatingLyricsLayoutParams() =
    WindowManager
        .LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT,
        ).apply { title = "FloatingLyrics" }

private fun overlayContext(context: Context): Context {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return context
    val display =
        context.getSystemService(DisplayManager::class.java)?.getDisplay(Display.DEFAULT_DISPLAY) ?: return context
    return context.createDisplayContext(display).createWindowContext(overlayType, null)
}
