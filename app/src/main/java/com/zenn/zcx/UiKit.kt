package com.zenn.zcx

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView

object UiKit {
    val BG = Color.parseColor("#0B0B12")
    val CARD = Color.parseColor("#161622")
    val SOFT = Color.parseColor("#2A2A3C")
    val ACCENT = Color.parseColor("#B14CFF")
    val TEXT = Color.parseColor("#F2F2F7")
    val MUTED = Color.parseColor("#A4A4BA")
    val GOOD = Color.parseColor("#3DDC97")
    val WARN = Color.parseColor("#FFB020")
    val BAD = Color.parseColor("#FF5C6C")

    fun dp(ctx: Context, v: Int): Int = (v * ctx.resources.displayMetrics.density).toInt()

    fun rounded(color: Int, radiusPx: Float): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radiusPx
        }

    fun levelColor(percent: Int): Int = when {
        percent < 60 -> GOOD
        percent < 80 -> WARN
        else -> BAD
    }

    fun card(ctx: Context): LinearLayout = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(CARD, dp(ctx, 16).toFloat())
        setPadding(dp(ctx, 16), dp(ctx, 14), dp(ctx, 16), dp(ctx, 14))
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(ctx, 12) }
    }

    fun title(ctx: Context, t: String): TextView = TextView(ctx).apply {
        text = t
        setTextColor(TEXT)
        textSize = 16f
        typeface = Typeface.DEFAULT_BOLD
    }

    fun body(ctx: Context, t: String = ""): TextView = TextView(ctx).apply {
        text = t
        setTextColor(MUTED)
        textSize = 13f
        setPadding(0, dp(ctx, 6), 0, 0)
    }

    fun bar(ctx: Context): ProgressBar =
        ProgressBar(ctx, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progressBackgroundTintList = ColorStateList.valueOf(SOFT)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(ctx, 10)
            ).apply { topMargin = dp(ctx, 10) }
        }

    fun button(ctx: Context, text: String, color: Int = ACCENT, onClick: () -> Unit): Button =
        Button(ctx).apply {
            this.text = text
            setTextColor(Color.WHITE)
            isAllCaps = false
            textSize = 14f
            background = rounded(color, dp(ctx, 12).toFloat())
            stateListAnimator = null
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(ctx, 48)
            ).apply { topMargin = dp(ctx, 8) }
            setOnClickListener { onClick() }
        }
}
