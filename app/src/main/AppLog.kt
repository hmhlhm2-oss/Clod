package com.example.clawdpet

import android.content.Context
import android.os.Process
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Простой журнал: пишет в файл, который читает отдельный экран «Clawd Лог»
object AppLog {
    private const val FILE = "pet_log.txt"
    private const val MAX = 200000

    private fun file(ctx: Context) = File(ctx.applicationContext.filesDir, FILE)

    @Synchronized
    fun i(ctx: Context, msg: String) {
        try {
            val f = file(ctx)
            if (f.length() > MAX) f.writeText(f.readText().takeLast(MAX / 2))
            val ts = SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.US).format(Date())
            f.appendText(ts + " [" + Process.myPid() + "] " + msg + "\n")
            android.util.Log.i("ClawdLog", msg)
        } catch (_: Throwable) {
        }
    }

    fun e(ctx: Context, msg: String, t: Throwable) {
        i(ctx, "ОШИБКА: " + msg + "\n" + android.util.Log.getStackTraceString(t))
    }

    fun read(ctx: Context): String = try {
        file(ctx).readText()
    } catch (_: Throwable) {
        ""
    }

    fun clear(ctx: Context) {
        try {
            file(ctx).writeText("")
        } catch (_: Throwable) {
        }
    }
}
