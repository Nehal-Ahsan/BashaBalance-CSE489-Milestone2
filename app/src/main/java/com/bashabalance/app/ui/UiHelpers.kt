package com.bashabalance.app.ui

import android.content.Context
import android.graphics.Typeface
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.bashabalance.app.R

fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

fun Context.recordCard(title: String, subtitle: String, footer: String? = null): LinearLayout =
    LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = ContextCompat.getDrawable(context, R.drawable.bg_card)
        val pad = context.dp(14)
        setPadding(pad, pad, pad, pad)
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = context.dp(9) }
        addView(TextView(context).apply {
            text = title; textSize = 16f; setTypeface(null, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(context, R.color.ink))
        })
        addView(TextView(context).apply {
            text = subtitle; textSize = 13f
            setTextColor(ContextCompat.getColor(context, R.color.muted))
            setPadding(0, context.dp(4), 0, 0)
        })
        if (footer != null) addView(TextView(context).apply {
            text = footer; textSize = 13f
            setTextColor(ContextCompat.getColor(context, R.color.forest))
            setPadding(0, context.dp(6), 0, 0)
        })
    }

fun showEmpty(container: LinearLayout, text: String) {
    container.removeAllViews()
    container.addView(TextView(container.context).apply {
        this.text = text
        textSize = 14f
        setPadding(0, context.dp(15), 0, context.dp(10))
    })
}
