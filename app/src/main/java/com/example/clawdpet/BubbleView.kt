package com.example.clawdpet

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.View
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

// Облачко с репликой: отдельное окно на весь экран, не принимает касания.
// Не обрезается краями окна питомца и всегда остаётся внутри экрана.
class BubbleView(ctx: Context) : View(ctx) {
    private val dens = resources.displayMetrics.density
    private val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() }
    private val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF1A1A1A.toInt()
        textAlign = Paint.Align.CENTER
    }
    private val rect = RectF()
    private val tail = Path()
    private var text: String? = null
    private var ax = 0f
    private var ayTop = 0f
    private var ayBottom = 0f

    fun update(t: String?, x: Float, top: Float, bottom: Float) {
        if (t == text && abs(x - ax) < 0.5f && abs(top - ayTop) < 0.5f && abs(bottom - ayBottom) < 0.5f) return
        text = t
        ax = x
        ayTop = top
        ayBottom = bottom
        invalidate()
    }

    override fun onDraw(c: Canvas) {
        val s = text ?: return
        val w = width.toFloat()
        val h = height.toFloat()
        val margin = 6 * dens
        val padX = 8 * dens
        val padY = 6 * dens
        val maxW = min(w - 2 * margin, 260 * dens) - 2 * padX
        var size = 13f * dens
        tp.textSize = size
        var lines = wrap(s, maxW)
        while (lines.size > 4 && size > 9f * dens) {
            size -= 1f
            tp.textSize = size
            lines = wrap(s, maxW)
        }
        val lh = tp.fontSpacing
        var tw = 0f
        for (l in lines) tw = max(tw, tp.measureText(l))
        val bw = tw + 2 * padX
        val bh = lines.size * lh + 2 * padY
        val left = (ax - bw / 2f).coerceIn(margin, max(margin, w - bw - margin))
        val tailH = 6 * dens
        var above = true
        var top = ayTop - 4 * dens - tailH - bh
        if (top < margin) {
            // наверху нет места: показываем облачко под питомцем
            above = false
            top = ayBottom + 4 * dens + tailH
        }
        top = top.coerceIn(margin, max(margin, h - bh - margin))
        rect.set(left, top, left + bw, top + bh)
        c.drawRoundRect(rect, 8 * dens, 8 * dens, bg)
        val tx = ax.coerceIn(left + 10 * dens, left + bw - 10 * dens)
        tail.reset()
        if (above) {
            tail.moveTo(tx - 4 * dens, top + bh - 1)
            tail.lineTo(tx + 4 * dens, top + bh - 1)
            tail.lineTo(tx, top + bh + tailH)
        } else {
            tail.moveTo(tx - 4 * dens, top + 1)
            tail.lineTo(tx + 4 * dens, top + 1)
            tail.lineTo(tx, top - tailH)
        }
        tail.close()
        c.drawPath(tail, bg)
        var y = top + padY - tp.ascent()
        for (l in lines) {
            c.drawText(l, left + bw / 2f, y, tp)
            y += lh
        }
    }

    private fun wrap(text: String, maxW: Float): List<String> {
        val lines = ArrayList<String>()
        var cur = ""
        for (w in text.split(" ")) {
            val t = if (cur.isEmpty()) w else "$cur $w"
            if (tp.measureText(t) <= maxW) {
                cur = t
            } else {
                if (cur.isNotEmpty()) lines.add(cur)
                cur = w
                while (cur.length > 1 && tp.measureText(cur) > maxW) {
                    var k = cur.length - 1
                    while (k > 1 && tp.measureText(cur.substring(0, k)) > maxW) k--
                    lines.add(cur.substring(0, k))
                    cur = cur.substring(k)
                }
            }
        }
        if (cur.isNotEmpty()) lines.add(cur)
        return lines
    }
}
