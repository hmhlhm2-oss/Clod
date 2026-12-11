package com.example.clawdpet

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo

// Видит только название открытого приложения (и заголовок чата в Телеграме).
// Ничего не сохраняет в файлы и никуда не отправляет.
class PetAccessibilityService : AccessibilityService() {
    private val h = Handler(Looper.getMainLooper())

    private fun isTelegram(p: String) =
        p.startsWith("org.telegram") || p == "org.thunderdog.challegram" || p.contains("nekogram")

    override fun onServiceConnected() {
        super.onServiceConnected()
        ScreenBus.service = this
        AppLog.i(this, "PetAccessibilityService: подключена")
    }

    override fun onUnbind(intent: Intent?): Boolean {
        ScreenBus.service = null
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        ScreenBus.service = null
        super.onDestroy()
    }

    override fun onInterrupt() {}

    override fun onAccessibilityEvent(e: AccessibilityEvent?) {
        val ev = e ?: return
        if (ev.eventType == AccessibilityEvent.TYPE_WINDOWS_CHANGED) {
            // окна поменялись (переключение приложений, «недавние»): через паузу смотрим, какое приложение сверху
            h.removeCallbacks(scanWindows)
            h.postDelayed(scanWindows, 250)
            return
        }
        val pkg = ev.packageName?.toString() ?: return
        val tg = isTelegram(pkg)
        if (ev.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED && !tg) return
        if (ev.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            if (pkg == "com.android.systemui") return
            // своё приложение считаем открытым только когда виден наш экран (а не оверлей питомца)
            if (pkg == packageName && ev.className?.toString()?.contains("Activity") != true) return
            ScreenBus.update(pkg, null)
        }
        if (tg) {
            h.removeCallbacks(readTitle)
            h.postDelayed(readTitle, 1200)
        }
    }

    private var lastLogged = ""

    // Верхнее приложение берём из списка окон: так видно и возврат из «недавних», когда нового события окна нет
    private val scanWindows = Runnable {
        try {
            var top: String? = null
            for (w in windows) {
                if (w.type != AccessibilityWindowInfo.TYPE_APPLICATION) continue
                val p = w.root?.packageName?.toString() ?: continue
                if (w.isActive) {
                    top = p
                    break
                }
                if (top == null && w.isFocused) top = p
            }
            val t = top ?: return@Runnable
            if (t == "com.android.systemui") return@Runnable
            ScreenBus.update(t, null)
            if (t != lastLogged) {
                lastLogged = t
                AppLog.i(this, "экран: " + t)    // только название пакета, без содержимого
            }
            if (isTelegram(t)) {
                h.removeCallbacks(readTitle)
                h.postDelayed(readTitle, 1200)
            }
        } catch (_: Throwable) {
        }
    }

    private val readTitle = Runnable {
        try {
            val root = rootInActiveWindow ?: return@Runnable
            val rpkg = root.packageName?.toString() ?: return@Runnable
            if (!isTelegram(rpkg)) return@Runnable
            val limit = (150 * resources.displayMetrics.density).toInt()
            ScreenBus.update(rpkg, findTitle(root, limit, 0))
        } catch (_: Throwable) {
        }
    }

    private fun findTitle(n: AccessibilityNodeInfo?, limit: Int, depth: Int): String? {
        if (n == null || depth > 12) return null
        val t = n.text?.toString()?.trim()
        if (!t.isNullOrEmpty() && t.length in 2..32 && n.isVisibleToUser) {
            val r = Rect()
            n.getBoundsInScreen(r)
            if (r.top < limit && r.bottom > 0 && t.lowercase() !in IGNORE) return t
        }
        for (i in 0 until n.childCount) {
            val c = findTitle(n.getChild(i), limit, depth + 1)
            if (c != null) return c
        }
        return null
    }

    companion object {
        private val IGNORE = setOf(
            "telegram", "поиск", "search", "назад", "back", "меню", "menu", "ещё", "more",
            "чаты", "chats", "все", "all", "личные", "в сети", "online", "печатает…"
        )
    }
}
