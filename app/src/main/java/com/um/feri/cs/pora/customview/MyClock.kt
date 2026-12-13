package com.um.feri.cs.pora.customview

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import kotlin.math.min

class MyClock @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // A quarter of the dial starts empty, then the sweep fills as time passes.
    private var progress = 15.0
    private var lastUpdateMs = 0L

    private var circleColor = Color.BLACK
    private var circleLabel: String = ""

    private var indicator = 50

    /** Milliseconds for one full turn when [indicator] is 100. */
    var speed: Double = 1000.0

    private val density = resources.displayMetrics.density
    private val trackWidth = 40f * density
    private val trackGap = 12f * density
    private val labelGap = 8f * density
    private val strokePx = 2f * density

    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = strokePx
        color = Color.BLACK
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        textAlign = Paint.Align.CENTER
    }
    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        textAlign = Paint.Align.CENTER
    }

    private val dialRect = RectF()
    private val trackRect = RectF()
    private val arcRect = RectF()
    private var labelBaseline = 0f
    private var knobRadius = 0f

    init {
        attrs?.let { readAttributes(it) }
        arcPaint.color = circleColor
        labelPaint.color = circleColor
        valuePaint.color = circleColor
        isClickable = true
        updateSpeakableText()
    }

    private fun readAttributes(attrs: AttributeSet) {
        val styled = context.theme.obtainStyledAttributes(attrs, R.styleable.MyClock, 0, 0)
        try {
            circleColor = styled.getColor(R.styleable.MyClock_circleColor, Color.BLACK)
            circleLabel = styled.getString(R.styleable.MyClock_circleLabel).orEmpty()
        } finally {
            styled.recycle()
        }
    }

    fun setUnitsOf60ByTime(updatedTime: Long): Boolean {
        val previous = lastUpdateMs
        lastUpdateMs = updatedTime
        if (previous == 0L) return false
        val elapsed = updatedTime - previous
        // A long gap means the clock was stopped. Do not jump the dial ahead.
        if (elapsed <= 0L || elapsed > MAX_ELAPSED_MS) return false
        progress = advanceUnits(progress, elapsed, turnDurationMs())
        invalidate()
        return true
    }

    private fun turnDurationMs(): Double {
        return speed.coerceAtLeast(1.0) * 100.0 / indicator
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desired = (200f * density).toInt()
        setMeasuredDimension(
            resolveSize(desired, widthMeasureSpec),
            resolveSize(desired, heightMeasureSpec)
        )
    }

    override fun onDraw(canvas: Canvas) {
        if (!layoutContent()) return
        val radius = dialRect.width() / 2f - strokePx / 2f
        val cx = dialRect.centerX()
        val cy = dialRect.centerY()
        arcRect.set(cx - radius, cy - radius, cx + radius, cy + radius)

        val sweep = (360.0 - progress * 6.0).toFloat()
        if (sweep >= 359.9f) {
            canvas.drawCircle(cx, cy, radius, arcPaint)
        } else if (sweep > 0f) {
            canvas.drawArc(arcRect, (-90.0 + progress * 6.0).toFloat(), sweep, true, arcPaint)
        }
        canvas.drawCircle(cx, cy, radius, ringPaint)
        canvas.drawRect(trackRect, ringPaint)

        val travel = trackRect.height() - 2f * knobRadius
        val knobY = trackRect.top + knobRadius + travel * indicator / 100f
        canvas.drawCircle(trackRect.centerX(), knobY, knobRadius, arcPaint)

        if (circleLabel.isNotEmpty()) {
            canvas.drawText(circleLabel, dialRect.centerX(), labelBaseline, labelPaint)
        }
        canvas.drawText(indicator.toString(), trackRect.centerX(), labelBaseline, valuePaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                moveIndicator(event.y)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                moveIndicator(event.y)
                return true
            }
            MotionEvent.ACTION_UP -> {
                moveIndicator(event.y)
                parent?.requestDisallowInterceptTouchEvent(false)
                performClick()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                return false
            }
        }
        return false
    }

    override fun performClick(): Boolean {
        return super.performClick()
    }

    private fun moveIndicator(y: Float) {
        if (!layoutContent()) return
        val travelTop = trackRect.top + knobRadius
        val travelBottom = trackRect.bottom - knobRadius
        val span = travelBottom - travelTop
        if (span <= 0f) return
        val fraction = ((y - travelTop) / span).coerceIn(0f, 1f)
        val next = (fraction * 100).toInt().coerceIn(MIN_INDICATOR, 100)
        if (next == indicator) return
        indicator = next
        updateSpeakableText()
        invalidate()
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        info.contentDescription = contentDescription
    }

    private fun updateSpeakableText() {
        contentDescription = if (circleLabel.isEmpty()) {
            context.getString(R.string.clock_speed, indicator)
        } else {
            context.getString(R.string.clock_description, circleLabel, indicator)
        }
    }

    private fun layoutContent(): Boolean {
        val inset = strokePx
        val left = paddingLeft + inset
        val top = paddingTop + inset
        val right = width - paddingRight - inset
        val bottom = height - paddingBottom - inset
        val availableWidth = right - left
        val availableHeight = bottom - top
        if (availableWidth <= 0f || availableHeight <= 0f) return false

        val preferredText = (availableHeight * 0.14f).coerceIn(12f * density, 22f * density)
        fitText(labelPaint, circleLabel.ifEmpty { " " }, availableWidth * 0.55f, preferredText)
        fitText(valuePaint, "100", trackWidth, preferredText)
        val textBlock = maxOf(labelPaint.fontSpacing, valuePaint.fontSpacing) + labelGap
        val dialSize = min(availableWidth - trackWidth - trackGap, availableHeight - textBlock)
        if (dialSize <= strokePx * 2) return false

        val groupWidth = dialSize + trackGap + trackWidth
        val groupLeft = left + (availableWidth - groupWidth) / 2f
        val groupTop = top + (availableHeight - textBlock - dialSize) / 2f
        dialRect.set(groupLeft, groupTop, groupLeft + dialSize, groupTop + dialSize)
        val trackLeft = dialRect.right + trackGap
        trackRect.set(trackLeft, dialRect.top, trackLeft + trackWidth, dialRect.bottom)

        val textPaint = if (circleLabel.isNotEmpty()) labelPaint else valuePaint
        labelBaseline = dialRect.bottom + labelGap - textPaint.ascent()
        knobRadius = min(trackWidth * 0.32f, dialSize / 2f)
        return true
    }

    private fun fitText(paint: Paint, text: String, maxWidth: Float, preferred: Float) {
        paint.textSize = preferred
        if (text.isBlank() || maxWidth <= 0f) return
        val measured = paint.measureText(text)
        if (measured > maxWidth) {
            paint.textSize = preferred * maxWidth / measured
        }
    }

    companion object {
        private const val MAX_ELAPSED_MS = 200L
        private const val MIN_INDICATOR = 1
    }
}
