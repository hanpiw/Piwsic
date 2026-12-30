package com.metrolist.android.floatinglyrics

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.Layout
import android.text.SpannableString
import android.text.Spanned
import android.text.TextUtils
import android.text.style.ForegroundColorSpan
import android.util.TypedValue
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import com.metrolist.shared.settings.FloatingLyricsSecondLine
import kotlin.math.roundToInt

/** Plain views, because a Compose tree would need its own lifecycle owners outside an activity. */
internal class FloatingLyricsView(
    context: Context,
) : LinearLayout(context) {
    var onDisplayChanged: () -> Unit = {}

    private val lineView = lyricsText(Typeface.DEFAULT_BOLD, MAIN_COLOR)
    private val secondLineView = lyricsText(Typeface.DEFAULT, SECOND_COLOR)
    private val pill =
        GradientDrawable().apply {
            setColor(BACKGROUND_COLOR)
            cornerRadius = dp(CORNER_RADIUS_DP).toFloat()
        }
    private var frame: FloatingLyricsFrame? = null
    private var style: FloatingLyricsStyle? = null

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(dp(HORIZONTAL_PADDING_DP), dp(VERTICAL_PADDING_DP), dp(HORIZONTAL_PADDING_DP), dp(VERTICAL_PADDING_DP))
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        val params = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
        addView(lineView, params)
        addView(secondLineView, LayoutParams(params))
        visibility = GONE
        updateMaxWidth()
    }

    fun render(
        frame: FloatingLyricsFrame?,
        style: FloatingLyricsStyle,
    ) {
        if (frame == this.frame && style == this.style) return
        if (style != this.style) applyStyle(style)
        this.frame = frame
        this.style = style
        if (frame != null) {
            lineView.text = highlighted(frame)
            val second =
                when (style.secondLine) {
                    FloatingLyricsSecondLine.NEXT_LINE -> frame.nextText
                    FloatingLyricsSecondLine.TRANSLATION -> frame.translation
                    FloatingLyricsSecondLine.NONE -> null
                }
            secondLineView.text = second
            secondLineView.visibility = if (second == null) GONE else VISIBLE
        }
        // A window whose root view is gone covers nothing.
        visibility = if (frame == null) GONE else VISIBLE
    }

    override fun onConfigurationChanged(newConfig: Configuration?) {
        super.onConfigurationChanged(newConfig)
        updateMaxWidth()
        onDisplayChanged()
    }

    private fun applyStyle(style: FloatingLyricsStyle) {
        lineView.setTextSize(TypedValue.COMPLEX_UNIT_SP, style.textSizeSp)
        secondLineView.setTextSize(TypedValue.COMPLEX_UNIT_SP, style.textSizeSp * SECOND_LINE_SCALE)
        background = if (style.hasBackground) pill else null
    }

    private fun highlighted(frame: FloatingLyricsFrame): CharSequence {
        val sung = frame.sungLength?.coerceIn(0, frame.text.length) ?: return frame.text
        if (sung == frame.text.length) return frame.text
        return SpannableString(frame.text).apply {
            setSpan(ForegroundColorSpan(UNSUNG_COLOR), sung, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }

    private fun updateMaxWidth() {
        val width = (resources.displayMetrics.widthPixels * MAX_WIDTH_FRACTION).roundToInt()
        lineView.maxWidth = width
        secondLineView.maxWidth = width
    }

    private fun lyricsText(
        typeface: Typeface,
        color: Int,
    ) = TextView(context).apply {
        this.typeface = typeface
        setTextColor(color)
        gravity = Gravity.CENTER
        maxLines = MAX_LINES
        ellipsize = TextUtils.TruncateAt.END
        breakStrategy = Layout.BREAK_STRATEGY_BALANCED
        setShadowLayer(dp(SHADOW_RADIUS_DP).toFloat(), 0f, dp(1).toFloat(), Color.BLACK)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).roundToInt()

    private companion object {
        const val MAIN_COLOR = Color.WHITE
        const val SECOND_COLOR = 0xD9FFFFFF.toInt()
        const val UNSUNG_COLOR = 0x8CFFFFFF.toInt()
        const val BACKGROUND_COLOR = 0x99000000.toInt()
        const val SECOND_LINE_SCALE = 0.75f
        const val MAX_WIDTH_FRACTION = 0.8f
        const val MAX_LINES = 2
        const val CORNER_RADIUS_DP = 16
        const val HORIZONTAL_PADDING_DP = 14
        const val VERTICAL_PADDING_DP = 6
        const val SHADOW_RADIUS_DP = 3
    }
}
