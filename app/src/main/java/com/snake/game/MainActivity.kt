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
    private var snake = mutableListOf(Pair(5, 10), Pair(4, 10), Pair(3, 10))
    private var dir = Pair(1, 0)
    private var food = Pair(10, 10)
    private var score = 0
    private var cell = 80f
    private var lastX = 0f
    private var lastY = 0f
    private val paint = Paint()
    private val handler = Handler(Looper.getMainLooper())
    private var cols = 12
    private var rows = 20
    private val runnable = object : Runnable {
        override fun run() { move(); invalidate(); handler.postDelayed(this, 180) }
    }
    init { handler.postDelayed(runnable, 180); spawnFood() }
    private fun spawnFood() {
        do { food = Pair(Random.nextInt(0, cols), Random.nextInt(2, rows)) } while (snake.contains(food))
    }
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        cell = w / 12f
        cols = 12
        rows = (h / cell).toInt()
    }
    private fun move() {
        val head = snake.first()
        val newHead = Pair(head.first + dir.first, head.second + dir.second)
        if (newHead.first < 0 || newHead.second < 0 || newHead.first >= cols || newHead.second >= rows || snake.contains(newHead)) {
            snake = mutableListOf(Pair(5, 10), Pair(4, 10), Pair(3, 10)); dir = Pair(1, 0); score = 0; spawnFood(); return
        }
        snake.add(0, newHead)
        if (newHead == food) { score++; spawnFood() } else snake.removeAt(snake.size - 1)
    }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) { lastX = event.x; lastY = event.y }
        if (event.action == MotionEvent.ACTION_UP) {
            val dx = event.x - lastX; val dy = event.y - lastY
            if (kotlin.math.abs(dx) > kotlin.math.abs(dy)) dir = if (dx > 0) Pair(1, 0) else Pair(-1, 0)
            else dir = if (dy > 0) Pair(0, 1) else Pair(0, -1)
        }
        return true
    }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.BLACK)
        // ЯБЛОКО - большой красный круг + листик
        paint.color = Color.RED
        val cx = food.first * cell + cell / 2
        val cy = food.second * cell + cell / 2
        canvas.drawCircle(cx, cy, cell * 0.45f, paint)
        paint.color = Color.GREEN
        canvas.drawRect(cx - 4f, cy - cell * 0.55f, cx + 4f, cy - cell * 0.15f, paint)
        canvas.drawCircle(cx + cell * 0.3f, cy - cell * 0.5f, cell * 0.18f, paint)
        // ЗМЕЙКА
        paint.color = Color.GREEN
        for (s in snake) canvas.drawRect(s.first * cell + 2f, s.second * cell + 2f, s.first * cell + cell - 2f, s.second * cell + cell - 2f, paint)
        // СЧЁТ
        paint.color = Color.WHITE; paint.textSize = 55f
        canvas.drawText("Score: $score  🍎", 20f, 70f, paint)
    }
}
