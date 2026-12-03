package com.example.clawdpet

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

interface PetHost {
    fun pos(): IntArray
    fun move(x: Int, y: Int)
    fun screenW(): Int
    fun screenH(): Int
    fun savePos()
}

class PetView(
    context: Context,
    private val px: Int,
    colorIndex: Int,
    private val host: PetHost
) : View(context) {

    private enum class Mood { IDLE, SLEEP, DRAG, PET, WALK }

    private class Particle(var x: Float, var y: Float, val vy: Float, var life: Int, val heart: Boolean)

    companion object {
        val COLORS = intArrayOf(0xFFD97757.toInt(), 0xFF4FBF98.toInt(), 0xFF9B8AEE.toInt())
        private const val SLEEP_MS = 60_000L

        // X = тело, k = глаз
        private val BODY = arrayOf(
            "..XXXXXXXXXX..",
            "..XXXXXXXXXX..",
            "..XXkXXXXkXX..",
            "..XXkXXXXkXX..",
            "XXXXXXXXXXXXXX",
            "XXXXXXXXXXXXXX",
            "..XXXXXXXXXX..",
            "..XXXXXXXXXX.."
        )
        private const val LEGS_A = "..X.X....X.X.."
        private const val LEGS_B = "...X.X..X.X..."
        private val HEART = arrayOf(
            ".XX.XX.",
            "XXXXXXX",
            "XXXXXXX",
            ".XXXXX.",
            "..XXX..",
            "...X..."
        )

        private val PHRASES = mapOf(
            "hello" to listOf("Привет!", "Я Clawd!", "О, это ты!"),
            "idle" to listOf(
                "Чем помочь?", "Хм…", "Думаю…", "Можно я тут посижу?", "Ты молодец!",
                "Не забудь попить воды", "Пип-пип!", "*оглядывается*", "Пишу код… шучу"
            ),
            "tap" to listOf("Ой!", "Эй!", "Чего?", "Я тут!", "Хи!"),
            "annoyed" to listOf("Хватит тыкать!", "Щекотно же!", "Ну всё, обиделся", "Эй, полегче!"),
            "pet" to listOf("Мрр…", "Ещё!", "Приятно ♥", "Хи-хи", "Лучший день!"),
            "drag" to listOf("Ааа!", "Куда мы?", "Поставь меня!"),
            "drop" to listOf("Фух!", "Тут нормально", "Новое место!"),
            "wake" to listOf("А? Что?", "Я не спал!", "*зевает*"),
            "jump" to listOf("Хоп!", "Йе!", "Ура!")
        )
    }

    private val dens = resources.displayMetrics.density
    private val handler = Handler(Looper.getMainLooper())
    private val slop = ViewConfiguration.get(context).scaledTouchSlop

    private val gw = 14
    private val gh = 10
    private val petW = gw * px
    private val petH = gh * px
    private val viewW = max(petW, (140 * dens).toInt())
    private val topPad = (48 * dens).toInt()
    private val viewH = topPad + petH + px

    private val body = Paint().apply { color = COLORS[colorIndex.coerceIn(0, COLORS.size - 1)] }
    private val eye = Paint().apply { color = 0xFF1A1A1A.toInt() }
    private val cheek = Paint().apply { color = 0xFFFF8FA3.toInt() }
    private val heartPaint = Paint().apply { color = 0xFFFF5C7A.toInt() }
    private val shadow = Paint().apply { color = 0xFF000000.toInt(); isAntiAlias = true }
    private val bubble = Paint().apply { color = 0xFFFFFFFF.toInt(); isAntiAlias = true }
    private val textPaint = Paint().apply {
        color = 0xFF1A1A1A.toInt()
        isAntiAlias = true
        textAlign = Paint.Align.CENTER
    }
    private val zPaint = Paint().apply {
        color = 0xFF8FA3BF.toInt()
        isAntiAlias = true
        isFakeBoldText = true
    }
    private val rect = RectF()
    private val tail = Path()

    private var mood = Mood.IDLE
    private var t = 0
    private var blink = 0
    private var nextBlink = 60
    private var hopH = 0f
    private var hopV = 0f
    private var speech: String? = null
    private var speechUntil = 0L
    private var lastActive = System.currentTimeMillis()
    private var nextPhrase = System.currentTimeMillis() + 6000
    private var nextWander = System.currentTimeMillis() + 8000
    private var walkTarget = 0
    private val particles = ArrayList<Particle>()
    private val taps = ArrayList<Long>()

    private var dragging = false
    private var petting = false
    private var downX = 0f
    private var downY = 0f
    private var startX = 0
    private var startY = 0
    private var lastX = 0f
    private var dir = 0
    private var strokes = 0

    private val gd = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDown(e: MotionEvent): Boolean = true

        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
            onTap()
            return true
        }

        override fun onDoubleTap(e: MotionEvent): Boolean {
            hop()
            say(pick("jump"))
            return true
        }

        override fun onLongPress(e: MotionEvent) {
            if (!dragging) {
                petting = true
                mood = Mood.PET
                say(pick("pet"))
                spawnHeart()
            }
        }
    })

    private val loop = object : Runnable {
        override fun run() {
            step()
            invalidate()
            handler.postDelayed(this, 50)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        say(pick("hello"), 3000)
        handler.post(loop)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        handler.removeCallbacksAndMessages(null)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(viewW, viewH)
    }

    // ---------- поведение ----------

    private fun pick(key: String): String = PHRASES.getValue(key).random()

    private fun say(text: String, ms: Long = 2500) {
        speech = text
        speechUntil = System.currentTimeMillis() + ms
    }

    private fun hop() {
        if (hopH == 0f) hopV = 5.5f * dens
    }

    private fun wake() {
        lastActive = System.currentTimeMillis()
        if (mood == Mood.SLEEP) {
            mood = Mood.IDLE
            say(pick("wake"))
        } else if (mood == Mood.WALK) {
            mood = Mood.IDLE
        }
    }

    private fun onTap() {
        val now = System.currentTimeMillis()
        taps.removeAll { now - it > 3000 }
        taps.add(now)
        if (taps.size >= 5) {
            say(pick("annoyed"))
            taps.clear()
        } else {
            say(pick("tap"))
        }
    }

    private fun spawnHeart() {
        particles.add(
            Particle(
                viewW / 2f + Random.nextInt(-petW / 3, petW / 3 + 1),
                topPad.toFloat() - hopH, -1.4f * dens, 28, true
            )
        )
    }

    private fun spawnZ() {
        particles.add(Particle(viewW / 2f + petW / 3f, topPad.toFloat(), -0.7f * dens, 45, false))
    }

    private fun startWalk() {
        val maxX = host.screenW() - viewW
        if (maxX <= 0) return
        walkTarget = Random.nextInt(0, maxX + 1)
        mood = Mood.WALK
    }

    private fun step() {
        t++
        val now = System.currentTimeMillis()

        if (speech != null && now > speechUntil) speech = null

        if (blink > 0) {
            blink--
        } else if (--nextBlink <= 0) {
            blink = 3
            nextBlink = Random.nextInt(40, 100)
        }

        if (hopH > 0f || hopV > 0f) {
            hopH += hopV
            hopV -= 0.9f * dens
            if (hopH <= 0f) {
                hopH = 0f
                hopV = 0f
            }
        }

        val it = particles.iterator()
        while (it.hasNext()) {
            val p = it.next()
            p.y += p.vy
            p.life--
            if (p.life <= 0) it.remove()
        }

        when (mood) {
            Mood.IDLE -> {
                if (now - lastActive > SLEEP_MS) {
                    mood = Mood.SLEEP
                } else {
                    if (now > nextPhrase) {
                        say(pick("idle"))
                        nextPhrase = now + Random.nextLong(9000, 18000)
                    }
                    if (now > nextWander) startWalk()
                }
            }
            Mood.SLEEP -> if (t % 25 == 0) spawnZ()
            Mood.PET -> if (t % 14 == 0) spawnHeart()
            Mood.WALK -> {
                val p = host.pos()
                val dx = walkTarget - p[0]
                val stepPx = max(1, (2.5f * dens).toInt())
                if (abs(dx) <= stepPx) {
                    host.move(walkTarget, p[1])
                    host.savePos()
                    mood = Mood.IDLE
                    nextWander = now + Random.nextLong(12000, 30000)
                } else {
                    host.move(p[0] + if (dx > 0) stepPx else -stepPx, p[1])
                }
            }
            Mood.DRAG -> {}
        }
    }

    // ---------- касания ----------

    private fun clampX(x: Float) = x.toInt().coerceIn(0, max(0, host.screenW() - viewW))
    private fun clampY(y: Float) = y.toInt().coerceIn(0, max(0, host.screenH() - viewH))

    override fun onTouchEvent(ev: MotionEvent): Boolean {
        gd.onTouchEvent(ev)
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                wake()
                downX = ev.rawX
                downY = ev.rawY
                lastX = ev.rawX
                val p = host.pos()
                startX = p[0]
                startY = p[1]
                dragging = false
                petting = false
                dir = 0
                strokes = 0
            }
            MotionEvent.ACTION_MOVE -> {
                if (petting) {
                    val dx = ev.rawX - lastX
                    val d = if (dx > 4 * dens) 1 else if (dx < -4 * dens) -1 else 0
                    if (d != 0) {
                        if (dir != 0 && d != dir) {
                            strokes++
                            if (strokes % 2 == 0) spawnHeart()
                        }
                        dir = d
                        lastX = ev.rawX
                    }
                } else {
                    if (!dragging &&
                        (abs(ev.rawX - downX) > slop || abs(ev.rawY - downY) > slop)
                    ) {
                        dragging = true
                        mood = Mood.DRAG
                        say(pick("drag"), 3000)
                    }
                    if (dragging) {
                        host.move(
                            clampX(startX + (ev.rawX - downX)),
                            clampY(startY + (ev.rawY - downY))
                        )
                    }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (dragging) {
                    host.savePos()
                    say(pick("drop"))
                    hop()
                }
                if (dragging || petting) mood = Mood.IDLE
                dragging = false
                petting = false
                lastActive = System.currentTimeMillis()
            }
        }
        return true
    }

    // ---------- рисование ----------

    override fun onDraw(c: Canvas) {
        val x0 = ((viewW - petW) / 2).toFloat()
        val groundY = (topPad + petH).toFloat()

        // тень
        val k = 1f - min(hopH / (20f * dens), 1f) * 0.6f
        shadow.alpha = (60 * k).toInt()
        c.drawOval(x0 + petW * 0.1f, groundY - px * 0.2f, x0 + petW * 0.9f, groundY + px * 0.8f, shadow)

        // питомец
        val bob = if (mood == Mood.SLEEP && (t / 15) % 2 == 1) px / 2f else 0f
        val y0 = topPad - hopH + bob
        val eyesShut = mood == Mood.SLEEP || mood == Mood.PET || blink > 0
        for (r in BODY.indices) {
            val row = BODY[r]
            for (col in row.indices) {
                val ch = row[col]
                if (ch == '.') continue
                val paint = if (ch == 'k' && !(eyesShut && r == 2)) eye else body
                cell(c, x0, y0, col, r, paint)
            }
        }
        if (mood == Mood.PET) {
            cell(c, x0, y0, 2, 3, cheek)
            cell(c, x0, y0, 11, 3, cheek)
        }
        val alt = (mood == Mood.WALK && (t / 4) % 2 == 1) || (mood == Mood.DRAG && (t / 3) % 2 == 1)
        val legs = if (alt) LEGS_B else LEGS_A
        for (r in 0 until 2) {
            for (col in legs.indices) {
                if (legs[col] == 'X') cell(c, x0, y0, col, 8 + r, body)
            }
        }

        // частицы
        for (p in particles) {
            if (p.heart) {
                heartPaint.alpha = min(255, p.life * 12)
                val s = px * 0.45f
                for (r in HEART.indices) for (col in HEART[r].indices) {
                    if (HEART[r][col] == 'X') {
                        c.drawRect(p.x + col * s, p.y + r * s, p.x + (col + 1) * s, p.y + (r + 1) * s, heartPaint)
                    }
                }
            } else {
                zPaint.alpha = min(255, p.life * 8)
                zPaint.textSize = (10f + (45 - p.life) * 0.15f) * dens
                c.drawText("z", p.x, p.y, zPaint)
            }
        }

        // реплика
        val s = speech
        if (s != null) {
            textPaint.textSize = 13f * dens
            while (textPaint.measureText(s) > viewW - 16 * dens && textPaint.textSize > 8 * dens) {
                textPaint.textSize = textPaint.textSize - 1f
            }
            val tw = textPaint.measureText(s)
            val padX = 8 * dens
            val padY = 6 * dens
            val h = textPaint.textSize + padY * 2
            val bottom = topPad - 6 * dens
            val top = bottom - h
            val left = (viewW - tw) / 2f - padX
            rect.set(left, top, left + tw + padX * 2, bottom)
            c.drawRoundRect(rect, 8 * dens, 8 * dens, bubble)
            val cx = viewW / 2f
            tail.reset()
            tail.moveTo(cx - 4 * dens, bottom - 1)
            tail.lineTo(cx + 4 * dens, bottom - 1)
            tail.lineTo(cx, bottom + 5 * dens)
            tail.close()
            c.drawPath(tail, bubble)
            c.drawText(s, cx, top + padY - textPaint.ascent(), textPaint)
        }
    }

    private fun cell(c: Canvas, x0: Float, y0: Float, col: Int, row: Int, p: Paint) {
        c.drawRect(x0 + col * px, y0 + row * px, x0 + (col + 1) * px, y0 + (row + 1) * px, p)
    }
}
