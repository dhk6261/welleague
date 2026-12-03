package com.example.welleague.ui

import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.FrameLayout
import com.example.welleague.R
import com.example.welleague.util.LOG_TAG
import kotlin.math.abs

class SwipeFrameLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    var onSwipeLeft: (() -> Unit)? = null

    private val threshold = resources.getDimension(R.dimen.swipe_threshold)
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private var downX = 0f
    private var downRawX = 0f

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downRawX = event.rawX
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                translationX = (event.rawX - downRawX).coerceAtMost(0f)
                return true
            }
            MotionEvent.ACTION_UP -> {
                val dxRaw = event.rawX - downRawX
                val dxLocal = event.x - downX
                Log.d(LOG_TAG, "swipe end: dx(rawX)=${dxRaw.toInt()} dx(x)=${dxLocal.toInt()}")
                if (dxRaw < -threshold) {
                    animate().translationX(-width.toFloat()).withEndAction { onSwipeLeft?.invoke() }
                } else {
                    animate().translationX(0f)
                    if (abs(dxRaw) < touchSlop) performClick()
                }
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                animate().translationX(0f)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean = super.performClick()
}
