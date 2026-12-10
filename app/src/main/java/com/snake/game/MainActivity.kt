package com.snake.game
import android.os.Bundle
import android.view.MotionEvent
import androidx.appcompat.app.AppCompatActivity
import android.content.Context
import android.graphics.*
import android.view.View
import android.os.Handler
import android.os.Looper
import kotlin.random.Random

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(SnakeView(this))
    }
}

class SnakeView(ctx: Context) : View(ctx) {
    var snake = mutableListOf(Pair(10,10), Pair(9,10), Pair(8,10))
    var dir = Pair(1,0)
    var food = Pair(15,10)
    var score = 0
    var cell = 60f
    var lastX = 0f; var lastY = 0f
    val handler = Handler(Looper.getMainLooper())
    val paint = Paint()
    val runnable = object : Runnable {
        override fun run() {
            move()
            invalidate()
            handler.postDelayed(this, 150)
        }
    }
    init { handler.postDelayed(runnable, 150) }
    fun move() {
        val head = snake.first()
        val newHead = Pair(head.first + dir.first, head.second + dir.second)
        if (newHead.first < 0 || newHead.second < 0 || newHead.first > 17 || newHead.second > 30 || snake.contains(newHead)) {
            snake = mutableListOf(Pair(10,10), Pair(9,10), Pair(8,10))
            dir = Pair(1,0); score = 0; return
        }
        snake.add(0, newHead)
        if (newHead == food) {
            score++
            food = Pair(Random.nextInt(0,18), Random.nextInt(0,31))
        } else snake.removeAt(snake.size-1)
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.action == MotionEvent.ACTION_DOWN) { lastX = e.x; lastY = e.y }
        if (e.action == MotionEvent.ACTION_UP) {
            val dx = e.x - lastX; val dy = e.y - lastY
            if (Math.abs(dx) > Math.abs(dy)) dir = if (dx>0) Pair(1,0) else Pair(-1,0)
            else dir = if (dy>0) Pair(0,1) else Pair(0,-1)
        }
        return true
    }
    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        c.drawColor(Color.BLACK)
        paint.color = Color.RED
        c.drawRect(food.first*cell, food.second*cell, food.first*cell+cell, food.second*cell+cell, paint)
        paint.color = Color.GREEN
        for (s in snake) c.drawRect(s.first*cell, s.second*cell, s.first*cell+cell, s.second*cell+cell, paint)
        paint.color = Color.WHITE; paint.textSize = 50f
        c.drawText("Счёт: $score", 20f, 60f, paint)
    }
}
