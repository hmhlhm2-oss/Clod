package com.example.clawdpet

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

// Отдельный экран с журналом: работает в своём процессе и открывается,
// даже если сам питомец не запускается
class LogActivity : Activity() {
    private lateinit var tv: TextView
    private var text = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val d = resources.displayMetrics.density
        val p = (12 * d).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF111111.toInt())
            setPadding(p, p * 2, p, p)
        }
        val crash = intent.getBooleanExtra("crash", false)
        root.addView(TextView(this).apply {
            this.text = if (crash) "Приложение вылетело. Лог ниже: скопируйте и пришлите" else "Clawd — журнал"
            textSize = 16f
            setTextColor(if (crash) 0xFFFF8A80.toInt() else 0xFFD97757.toInt())
        })
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        fun btn(label: String, action: () -> Unit) {
            row.addView(Button(this).apply {
                this.text = label
                textSize = 11f
                setOnClickListener { action() }
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }
        btn("Обновить") { refresh() }
        btn("Копировать") {
            val cm = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("log", text.takeLast(150000)))
            Toast.makeText(this, "Скопировано", Toast.LENGTH_SHORT).show()
        }
        btn("Поделиться") {
            val i = Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, text.takeLast(100000))
            startActivity(Intent.createChooser(i, "Отправить лог"))
        }
        btn("Очистить") {
            AppLog.clear(this)
            refresh()
        }
        root.addView(row)
        tv = TextView(this).apply {
            textSize = 11f
            typeface = Typeface.MONOSPACE
            setTextColor(0xFFDDDDDD.toInt())
            setTextIsSelectable(true)
            this.text = "Загрузка…"
        }
        root.addView(ScrollView(this).apply { addView(tv) },
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
        refresh()
    }

    private fun refresh() {
        tv.text = "Загрузка…"
        Thread {
            val t = try { build() } catch (e: Throwable) { "Не удалось собрать лог: " + e }
            runOnUiThread {
                text = t
                tv.text = t
            }
        }.start()
    }

    private fun build(): String {
        val sb = StringBuilder()
        sb.append("=== ДИАГНОСТИКА ===\n")
        try {
            val ver = packageManager.getPackageInfo(packageName, 0).versionName
            sb.append("Версия приложения: ").append(ver).append("\n")
        } catch (_: Throwable) {
        }
        sb.append("Android ").append(Build.VERSION.RELEASE).append(" (API ").append(Build.VERSION.SDK_INT)
            .append("), ").append(Build.MANUFACTURER).append(" ").append(Build.MODEL).append("\n")
        try {
            sb.append("Разрешение «Поверх других приложений»: ").append(Settings.canDrawOverlays(this)).append("\n")
        } catch (_: Throwable) {
        }
        if (Build.VERSION.SDK_INT >= 33) {
            val ok = checkSelfPermission("android.permission.POST_NOTIFICATIONS") == PackageManager.PERMISSION_GRANTED
            sb.append("Разрешение на уведомления: ").append(ok).append("\n")
        }
        try {
            val pm = getSystemService(PowerManager::class.java)
            sb.append("Без ограничений батареи: ").append(pm.isIgnoringBatteryOptimizations(packageName)).append("\n")
        } catch (_: Throwable) {
        }
        sb.append("\n=== ЖУРНАЛ ПРИЛОЖЕНИЯ ===\n")
        val own = AppLog.read(this)
        sb.append(if (own.isBlank()) "(пусто: приложение, возможно, даже не дошло до запуска)\n" else own)
        sb.append("\n=== СИСТЕМНЫЙ ЖУРНАЛ: ВЫЛЕТЫ ===\n")
        sb.append(logcat("-b", "crash", "-d", "-v", "time"))
        sb.append("\n=== СИСТЕМНЫЙ ЖУРНАЛ: ПОСЛЕДНИЕ СОБЫТИЯ ===\n")
        sb.append(logcat("-d", "-v", "time", "-t", "300"))
        return sb.toString()
    }

    private fun logcat(vararg args: String): String = try {
        val cmd = ArrayList<String>()
        cmd.add("logcat")
        cmd.addAll(args)
        val pr = ProcessBuilder(cmd).redirectErrorStream(true).start()
        val out = pr.inputStream.bufferedReader().readText()
        pr.waitFor()
        if (out.isBlank()) "(пусто)\n" else out
    } catch (e: Throwable) {
        "(не удалось прочитать системный журнал: " + e.message + ")\n"
    }
}
