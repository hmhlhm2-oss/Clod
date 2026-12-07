package com.example.clawdpet

import android.app.Application
import android.content.Intent
import android.os.Build
import android.os.Process
import kotlin.system.exitProcess

// Ловит любой вылет, записывает его в журнал и открывает экран «Clawd Лог»
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        val proc = if (Build.VERSION.SDK_INT >= 28) (Application.getProcessName() ?: "") else ""
        AppLog.i(
            this,
            "App.onCreate, процесс=" + proc + ", Android " + Build.VERSION.RELEASE +
                " (API " + Build.VERSION.SDK_INT + "), " + Build.MANUFACTURER + " " + Build.MODEL
        )
        if (proc.endsWith(":log")) return
        val old = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            try {
                AppLog.e(this, "вылет в потоке " + t.name, e)
                startActivity(
                    Intent(this, LogActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        .putExtra("crash", true)
                )
            } catch (_: Throwable) {
            }
            try {
                old?.uncaughtException(t, e)
            } catch (_: Throwable) {
            }
            Process.killProcess(Process.myPid())
            exitProcess(10)
        }
    }
}
