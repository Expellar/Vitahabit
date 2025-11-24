package com.example.sleeptrackermealplan

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View

class SleepGraphView(context: Context, attrs: AttributeSet) : View(context, attrs) {

    // Paint for the orange line curve
    private val linePaint = Paint().apply {
        color = Color.parseColor("#F0A837")
        strokeWidth = 8f
        style = Paint.Style.STROKE
        isAntiAlias = true
    }

    // Paint for the gradient fill below the curve
    private val fillPaint = Paint().apply {
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    // Paint for text labels (Sun, Mon, etc.)
    private val textPaint = Paint().apply {
        color = Color.GRAY
        textSize = 30f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    // Paint for horizontal grid lines
    private val gridPaint = Paint().apply {
        color = Color.parseColor("#404040") // Dark grey for subtle grid
        strokeWidth = 2f
        style = Paint.Style.STROKE
    }

    // Data points: 7 days of sleep (in hours)
    var sleepData: List<Float> = emptyList()
        set(value) {
            field = value
            invalidate() // Redraw whenever data is updated
        }

    // X-Axis Labels
    private val daysOfWeek = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (sleepData.isEmpty()) return

        val w = width.toFloat()
        val h = height.toFloat()

        // Margins to make room for text
        val bottomMargin = 60f
        val leftMargin = 60f
        val rightMargin = 30f

        val graphHeight = h - bottomMargin
        val graphWidth = w - leftMargin - rightMargin

        // 1. Draw Grid Lines & Y-Axis Labels (0h, 2h, 4h, 6h, 8h, 10h)
        val maxHours = 10f
        val steps = 5 // How many lines

        for (i in 0..steps) {
            val y = graphHeight - (i * (graphHeight / steps))
            // Draw horizontal line
            canvas.drawLine(leftMargin, y, w - rightMargin, y, gridPaint)

            // Draw text label on the left
            val labelValue = i * 2
            val label = "${labelValue}h"
            // Align text to the right of the left margin
            textPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText(label, leftMargin - 10f, y + 10f, textPaint)
        }

        // 2. Draw X-Axis Labels (Days)
        val spacing = graphWidth / (daysOfWeek.size - 1)
        textPaint.textAlign = Paint.Align.CENTER

        for (i in daysOfWeek.indices) {
            val x = leftMargin + (i * spacing)
            canvas.drawText(daysOfWeek[i], x, h - 15f, textPaint)
        }

        // 3. Draw the Graph Curve
        val path = Path()
        val fillPath = Path()

        val points = sleepData.mapIndexed { index, hours ->
            val x = leftMargin + (index * spacing)
            // Clamp hours to max to prevent drawing off-screen
            val hVal = if(hours > maxHours) maxHours else hours
            val y = graphHeight - ((hVal / maxHours) * graphHeight)
            Pair(x, y)
        }

        if (points.isNotEmpty()) {
            // Start path
            path.moveTo(points[0].first, points[0].second)

            // Start fill path from bottom-left
            fillPath.moveTo(points[0].first, graphHeight)
            fillPath.lineTo(points[0].first, points[0].second)

            // Cubic Bezier Curve for smoothness
            for (i in 0 until points.size - 1) {
                val p1 = points[i]
                val p2 = points[i+1]

                // Control points for curve
                val cx1 = (p1.first + p2.first) / 2
                val cy1 = p1.second
                val cx2 = (p1.first + p2.first) / 2
                val cy2 = p2.second

                path.cubicTo(cx1, cy1, cx2, cy2, p2.first, p2.second)
                fillPath.cubicTo(cx1, cy1, cx2, cy2, p2.first, p2.second)
            }

            // Close the fill shape
            fillPath.lineTo(points.last().first, graphHeight)
            fillPath.close()

            // Draw Gradient
            val gradient = LinearGradient(0f, 0f, 0f, graphHeight,
                Color.parseColor("#F0A837"), Color.TRANSPARENT, Shader.TileMode.CLAMP)
            fillPaint.shader = gradient

            canvas.drawPath(fillPath, fillPaint)
            canvas.drawPath(path, linePaint)

            // Draw small dots at data points
            val dotPaint = Paint(linePaint).apply { style = Paint.Style.FILL }
            for (p in points) {
                canvas.drawCircle(p.first, p.second, 8f, dotPaint)
            }
        }
    }
}