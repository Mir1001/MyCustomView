package com.um.feri.cs.pora.costumview

import android.content.Context
import android.content.res.TypedArray
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

//Util function
private fun setTextSizeForWidth(
    paint: Paint, desiredWidth: Int,
    text: String
) {

    // Pick a reasonably large value for the test. Larger values produce
    // more accurate results, but may cause problems with hardware
    // acceleration. But there are workarounds for that, too; refer to
    // http://stackoverflow.com/questions/6253528/font-size-too-large-to-fit-in-cache
    val testTextSize = 48f

    // Get the bounds of the text, using our testTextSize.
    paint.textSize = testTextSize
    val bounds = Rect()
    paint.getTextBounds(text, 0, text.length, bounds)

    // Calculate the desired size as a proportion of our testTextSize.
    val desiredTextSize: Float = testTextSize * desiredWidth / bounds.width()

    // Set the paint for that size.
    paint.textSize = desiredTextSize
}

class MyClock @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    //devide circle on 60 parts
    private var units_of_60 = 15 //default we have 15/60 empty (1/4)
    private var circleCol = Color.BLACK
    private var circleLabel: String = "" //no data default

    private var indicator = 50 //default 50%
    val indicatorW = 40;
    var speed: Double = 0.0


    private var circlePaint: Paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var arcPaint: Paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rec = RectF()
    private val rec2 = RectF()

    init {
        setAttribute(attrs!!)
        speed = 1000.0
        setFocusable(false)
        indicator = 50
        circlePaint.color = Color.BLACK
        circlePaint.strokeWidth = 1f
        circlePaint.style = Paint.Style.STROKE
        arcPaint.color = circleCol
        arcPaint.strokeWidth = 1f
        arcPaint.style = Paint.Style.FILL_AND_STROKE
        setTextSizeForWidth(arcPaint, indicatorW, "100")
    }

    private fun setAttribute(attrs: AttributeSet) {
        val a: TypedArray = getContext().getTheme().obtainStyledAttributes(
            attrs,
            R.styleable.MyClock, 0, 0
        )
        try {
            circleCol = a.getInteger(R.styleable.MyClock_circleColor, Color.BLACK) //0 is default
            circleLabel = a.getString(R.styleable.MyClock_circleLabel).toString()
        } finally {
            a.recycle()
        }
    }

    fun setUnitsOf60ByTime(updatedTime: Long): Boolean {
        var unit = (updatedTime / speed % 60).toInt()
        if (unit > 60) unit = 60
        if (unit == units_of_60) return false
        units_of_60 = unit
        invalidate()
        return true
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val eventX = event.x
        val eventY = event.y
        val mMeasuredWidth: Int = getMeasuredWidth()
        val mMeasuredHeight: Int = getMeasuredHeight()
        val d = Math.min(mMeasuredWidth, mMeasuredHeight)
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                indicator = (eventY / d * 100).toInt()
                return true
            }
            MotionEvent.ACTION_MOVE ->         // path.lineTo(eventX, eventY);
                indicator = (eventY / d * 100).toInt()
            MotionEvent.ACTION_UP -> indicator = (eventY / d * 100).toInt()
            else -> return false
        }
        if (indicator > 100) indicator = 100
        if (indicator < 1) indicator = 1
        invalidate() // Schedules a repaint.
        return true
    }


    //https://stackoverflow.com/questions/12166476/android-canvas-drawtext-set-font-size-from-width
    override fun onDraw(canvas: Canvas) {
        val mMeasuredWidth: Int = getMeasuredWidth()
        val mMeasuredHeight: Int = getMeasuredHeight()
        val d = Math.min(mMeasuredWidth, mMeasuredHeight)
        val px = d / 2
        val py = d / 2
        val radius = Math.min(px, py) - 4
        rec[(px - radius).toFloat(), (py - radius).toFloat(), (px + radius).toFloat()] = (py
                + radius).toFloat()
        if (units_of_60 < 60) // if not empty circle
            canvas.drawArc(
                rec, (-90 + units_of_60 * 6).toFloat(), (
                        360 - units_of_60 * 6).toFloat(), true, arcPaint!!
            )
        canvas.drawCircle(
            px.toFloat(),
            py.toFloat(),
            radius.toFloat(),
            circlePaint
        ) //empty circle!

        canvas.drawCircle(
            (px + radius + 10 + indicatorW / 2).toFloat(), (d * indicator / 100).toFloat(),
            ((indicatorW - 5) / 2).toFloat(),
            arcPaint
        ) //empty circle!
        rec2[(px + radius + 10).toFloat(), (py - radius).toFloat(), (px + radius + 10 + indicatorW).toFloat()] =
            (py + radius).toFloat()
        canvas.drawRect(rec2, circlePaint)
        canvas.drawText(
            indicator.toString() + "", (px + radius + 12).toFloat(), py.toFloat(),
            arcPaint
        )
    }

}