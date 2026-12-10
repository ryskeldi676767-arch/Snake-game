package com.snake.game
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.MotionEvent
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(SnakeView(this))
    }
}

class SnakeView(ctx: Context) : View(ctx) {
    private var snake = mutableListOf(Pair(10, 10), Pair(9, 10), Pair(8, 10))
    private var dir = Pair(1, 0)
    private var food = Pair(15, 10)
    private var score = 0
    private val cell = 60f
    private var lastX = 0f
    private var lastY = 0f
    private val paint = Paint()
    private val handler = Handler(Looper.getMainLooper())
    private val runnable = object : Runnable {
        override fun run() {
            move()
            invalidate()
            handler.postDelayed(this, 150)
        }
    }
    init { handler.postDelayed(runnable, 150) }
    private fun move() {
        val head = snake.first()
        val newHead = Pair(head.first + dir.first, head.second + dir.second)
        if (newHead.first < 0 || newHead.second < 0 || newHead.first > 17 || newHead.second > 30 || snake.contains(newHead)) {
            snake = mutableListOf(Pair(10, 10), Pair(9, 10), Pair(8, 10))
            dir = Pair(1, 0)
            score = 0
            return
        }
        snake.add(0, newHead)
        if (newHead == food) {
            score++
            food = Pair(Random.nextInt(0, 18), Random.nextInt(0, 31))
        } else {
            snake.removeAt(snake.size - 1)
        }
    }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) { lastX = event.x; lastY = event.y }
        if (event.action == MotionEvent.ACTION_UP) {
            val dx = event.x - lastX
            val dy = event.y - lastY
            dir = if (kotlin.math.abs(dx) > kotlin.math.abs(dy)) {
                if (dx > 0) Pair(1, 0) else Pair(-1, 0)
            } else {
                if (dy > 0) Pair(0, 1) else Pair(0, -1)
            }
        }
        return true
    }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.BLACK)
        paint.color = Color.RED
        canvas.drawRect(food.first * cell, food.second * cell, food.first * cell + cell, food.second * cell + cell, paint)
        paint.color = Color.GREEN
        for (s in snake) {
            canvas.drawRect(s.first * cell, s.second * cell, s.first * cell + cell, s.second * cell + cell, paint)
        }
        paint.color = Color.WHITE
        paint.textSize = 50f
        canvas.drawText("Score: $score", 20f, 60f, paint)
    }
}
