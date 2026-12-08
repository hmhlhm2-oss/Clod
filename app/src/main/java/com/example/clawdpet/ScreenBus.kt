package com.example.clawdpet

import android.accessibilityservice.AccessibilityService

// Общая «доска»: служба доступа пишет сюда, какое приложение открыто, питомец читает
object ScreenBus {
    @Volatile var pkg: String = ""
    @Volatile var title: String? = null
    @Volatile var changedAt: Long = 0L
    @Volatile var service: PetAccessibilityService? = null

    fun enabled(): Boolean = service != null

    @Synchronized
    fun update(p: String, t: String?) {
        val pkgChanged = p != pkg
        val titleChanged = t != null && t != title
        if (pkgChanged) title = null
        if (t != null) title = t
        pkg = p
        if (pkgChanged || titleChanged) changedAt = System.currentTimeMillis()
    }

    // «Закрыть» = свернуть приложение на главный экран
    fun closeApp(): Boolean = try {
        service?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME) ?: false
    } catch (_: Throwable) {
        false
    }
}
