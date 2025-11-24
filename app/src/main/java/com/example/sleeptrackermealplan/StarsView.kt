package com.example.sleeptrackermealplan

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.random.Random

class StarsView(context: Context, attrs: AttributeSet) : View(context, attrs) {

    private val paint = Paint().apply {
        color = Color.WHITE
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private data class Star(var x: Float, var y: Float, var size: Float, var alpha: Int, var speed: Int)
    private val stars = mutableListOf<Star>()
    private val starCount = 100 // Number of stars

    init {
        // Animate the stars to twinkle
        val animator = ValueAnimator.ofFloat(0f, 1f)
        animator.duration = 1000
        animator.repeatCount = ValueAnimator.INFINITE
        animator.interpolator = LinearInterpolator()
        animator.addUpdateListener {
            // Randomly change alpha for a twinkle effect
            stars.forEach { star ->
                if (Random.nextBoolean()) {
                    star.alpha = (100..255).random()
                }
            }
            invalidate()
        }
        animator.start()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        createStars(w, h)
    }

    private fun createStars(w: Int, h: Int) {
        stars.clear()
        for (i in 0 until starCount) {
            stars.add(
                Star(
                    x = Random.nextFloat() * w,
                    y = Random.nextFloat() * h,
                    size = Random.nextFloat() * 4f + 1f, // Size between 1 and 5
                    alpha = (100..255).random(),
                    speed = (1..3).random()
                )
            )
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        stars.forEach { star ->
            paint.alpha = star.alpha
            canvas.drawCircle(star.x, star.y, star.size, paint)
        }
    }
}