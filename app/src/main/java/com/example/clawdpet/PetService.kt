package com.example.clawdpet

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.graphics.drawable.Icon
import android.os.Build
import android.os.IBinder
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.View
import android.view.MotionEvent
import android.view.WindowManager

class PetService : Service(), PetHost {

    companion object {
        @Volatile
        var running = false
        const val ACTION_FEED = "com.example.clawdpet.FEED"
    }

    private lateinit var wm: WindowManager
    private lateinit var lp: WindowManager.LayoutParams
    private lateinit var cp: WindowManager.LayoutParams
    private var catcher: View? = null
    private lateinit var sp: WindowManager.LayoutParams
    private var spriteView: SpriteView? = null
    private var sprL = 0
    private var sprT = 0
    private var bubbleView: BubbleView? = null
    private var hitL = 0
    private var hitT = 0
    private var view: PetView? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        AppLog.i(this, "PetService.onStartCommand, action=" + intent?.action)
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        startFg()
        if (intent?.action == ACTION_FEED && view != null) {
            view?.feed()
            return START_STICKY
        }
        try {
            showPet()
            running = true
        } catch (e: Throwable) {
            AppLog.e(this, "showPet() упал, служба остановлена", e)
            running = false
            try {
                startActivity(
                    Intent(this, LogActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        .putExtra("crash", true)
                )
            } catch (_: Throwable) {
            }
            stopSelf()
        }
        return START_STICKY
    }

    private fun startFg() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel("pet", "Питомец", NotificationManager.IMPORTANCE_MIN)
        )
        val pi = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        val feedPi = PendingIntent.getService(
            this, 1,
            Intent(this, PetService::class.java).setAction(ACTION_FEED),
            PendingIntent.FLAG_IMMUTABLE
        )
        val feedAction = Notification.Action.Builder(
            Icon.createWithResource(this, android.R.drawable.ic_menu_add),
            "Покормить",
            feedPi
        ).build()
        val n = Notification.Builder(this, "pet")
            .setContentTitle("Питомец живёт на экране")
            .setContentText("Нажми, чтобы открыть настройки")
            .setSmallIcon(android.R.drawable.star_on)
            .setContentIntent(pi)
            .setOngoing(true)
            .addAction(feedAction)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1, n)
        }
    }

    private fun showPet() {
        removePet()
        val prefs = getSharedPreferences("pet", MODE_PRIVATE)
        val dens = resources.displayMetrics.density
        val sizes = floatArrayOf(3f, 4f, 5f)
        AppLog.i(this, "PetService.showPet: персонаж=" + prefs.getInt("character", 0) + ", цвет=" + prefs.getInt("color", 0))
        val spr = Sprites.create(prefs.getInt("character", 0), prefs.getInt("color", 0))
        val px = (sizes[prefs.getInt("size", 1).coerceIn(0, 2)] * dens * spr.scale).toInt().coerceAtLeast(2)
        val gravityOn = prefs.getInt("gravity", 0) == 0
        val v = PetView(this, px, spr, gravityOn, this)
        lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        )
        lp.gravity = Gravity.TOP or Gravity.START
        lp.x = prefs.getInt("x", 100)
        lp.y = prefs.getInt("y", 500)
        wm.addView(v, lp)
        view = v

        // маленькое окно ловит касания только на модели, всё остальное проходит сквозь
        val cv = View(this)
        cp = WindowManager.LayoutParams(
            1, 1,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        )
        cp.gravity = Gravity.TOP or Gravity.START
        cp.x = lp.x
        cp.y = lp.y
        cv.setOnTouchListener { _, e ->
            val m = MotionEvent.obtain(e)
            m.offsetLocation(hitL.toFloat(), hitT.toFloat())
            view?.onTouchEvent(m)
            m.recycle()
            true
        }
        wm.addView(cv, cp)
        catcher = cv

        // окно со спрайтом: непрозрачное, размером с модель, единственное ловит касания
        val sv = SpriteView(this, v)
        sp = WindowManager.LayoutParams(
            1, 1,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        )
        sp.gravity = Gravity.TOP or Gravity.START
        sp.x = lp.x
        sp.y = lp.y
        sv.setOnTouchListener { _, e ->
            val m = MotionEvent.obtain(e)
            m.offsetLocation(sprL.toFloat(), sprT.toFloat())
            view?.onTouchEvent(m)
            m.recycle()
            true
        }
        wm.addView(sv, sp)
        spriteView = sv

        // облачко с репликой: полноэкранное окно, не принимающее касания
        val bv = BubbleView(this)
        val bp = WindowManager.LayoutParams(
            screenW(), screenH(),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        )
        bp.gravity = Gravity.TOP or Gravity.START
        bp.x = 0
        bp.y = 0
        wm.addView(bv, bp)
        bubbleView = bv
        AppLog.i(this, "PetService.showPet: питомец показан")
    }

    private fun removePet() {
        view?.let {
            try { wm.removeView(it) } catch (_: Exception) {}
        }
        view = null
        catcher?.let {
            try { wm.removeView(it) } catch (_: Exception) {}
        }
        catcher = null
        spriteView?.let {
            try { wm.removeView(it) } catch (_: Exception) {}
        }
        spriteView = null
        bubbleView?.let {
            try { wm.removeView(it) } catch (_: Exception) {}
        }
        bubbleView = null
    }

    override fun onDestroy() {
        AppLog.i(this, "PetService.onDestroy")
        removePet()
        running = false
        super.onDestroy()
    }

    // --- PetHost ---
    override fun pos(): IntArray = intArrayOf(lp.x, lp.y)

    override fun move(x: Int, y: Int) {
        lp.x = x
        lp.y = y
        view?.let {
            try { wm.updateViewLayout(it, lp) } catch (_: Exception) {}
        }
        catcher?.let {
            if (cp.width > 1) {
                cp.x = lp.x + hitL
                cp.y = lp.y + hitT
                try { wm.updateViewLayout(it, cp) } catch (_: Exception) {}
            }
        }
        spriteView?.let {
            sp.x = lp.x + sprL
            sp.y = lp.y + sprT
            try { wm.updateViewLayout(it, sp) } catch (_: Exception) {}
        }
    }

    override fun setSprite(l: Int, t: Int, w: Int, h: Int) {
        sprL = l
        sprT = t
        spriteView?.let {
            sp.width = w
            sp.height = h
            sp.x = lp.x + l
            sp.y = lp.y + t
            try { wm.updateViewLayout(it, sp) } catch (_: Exception) {}
        }
    }

    override fun redrawSprite() {
        spriteView?.invalidate()
    }

    override fun setHit(l: Int, t: Int, r: Int, b: Int) {
        hitL = l
        hitT = t
        catcher?.let {
            cp.width = r - l
            cp.height = b - t
            if (r - l <= 1) {
                cp.x = -5000
                cp.y = -5000
            } else {
                cp.x = lp.x + l
                cp.y = lp.y + t
            }
            try { wm.updateViewLayout(it, cp) } catch (_: Exception) {}
        }
    }

    override fun showBubble(text: String?, ax: Float, top: Float, bottom: Float) {
        bubbleView?.update(text, lp.x + ax, lp.y + top, lp.y + bottom)
    }

    // Реальный размер экрана вместе с системными полосами (под жестовую полосу тоже).
    // Пересчитывается при каждом вызове с небольшим кэшем, поэтому подхватывает поворот экрана.
    private var sizeAt = 0L
    private var sizeW = 0
    private var sizeH = 0

    @Suppress("DEPRECATION")
    private fun refreshSize() {
        val now = System.currentTimeMillis()
        if (sizeW > 0 && now - sizeAt < 400) return
        var w = resources.displayMetrics.widthPixels
        var h = resources.displayMetrics.heightPixels
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                val b = wm.maximumWindowMetrics.bounds
                w = b.width()
                h = b.height()
            } else {
                val dm = DisplayMetrics()
                wm.defaultDisplay.getRealMetrics(dm)
                w = dm.widthPixels
                h = dm.heightPixels
            }
        } catch (_: Throwable) {
        }
        sizeW = w
        sizeH = h
        sizeAt = now
    }

    override fun screenW(): Int {
        refreshSize()
        return sizeW
    }

    override fun screenH(): Int {
        refreshSize()
        return sizeH
    }

    // сколько снизу занимает система (жестовая полоса или кнопки); обычный «пол» питомца стоит выше этого
    override fun navInset(): Int {
        refreshSize()
        return maxOf(0, sizeH - resources.displayMetrics.heightPixels)
    }

    override fun savePos() {
        getSharedPreferences("pet", MODE_PRIVATE).edit()
            .putInt("x", lp.x).putInt("y", lp.y).apply()
    }
}
