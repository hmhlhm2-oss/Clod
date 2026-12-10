package com.example.clawdpet

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.text.InputType
import android.widget.EditText
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var toggle: Button
    private lateinit var a11yStatus: TextView
    private val handler = Handler(Looper.getMainLooper())
    private val rows = HashMap<String, List<Button>>()
    private var colorButtons: List<Button> = emptyList()
    private val timeRefresh = ArrayList<() -> Unit>()
    private val customOpen = HashMap<String, Boolean>()

    private fun prefs() = getSharedPreferences("pet", MODE_PRIVATE)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppLog.i(this, "MainActivity.onCreate")
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
        }
        val d = resources.displayMetrics.density
        fun dp(v: Int) = (v * d).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(48), dp(24), dp(24))
        }

        root.addView(TextView(this).apply {
            text = "Питомец"
            textSize = 32f
            setTextColor(0xFFD97757.toInt())
        })
        root.addView(TextView(this).apply {
            text = "Пиксельный питомец, который живёт поверх экрана"
            textSize = 15f
            setTextColor(0xFFCCCCCC.toInt())
            setPadding(0, 0, 0, dp(16))
        })

        status = TextView(this).apply {
            textSize = 16f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, dp(8), 0, dp(8))
        }
        root.addView(status)

        root.addView(Button(this).apply {
            text = "1. Дать разрешение «Поверх других окон»"
            setOnClickListener {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
            }
        })

        toggle = Button(this).apply {
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    Toast.makeText(this@MainActivity, "Сначала дай разрешение", Toast.LENGTH_SHORT).show()
                } else if (PetService.running) {
                    stopService(Intent(this@MainActivity, PetService::class.java))
                    handler.postDelayed({ refresh() }, 300)
                } else {
                    AppLog.i(this@MainActivity, "кнопка: запуск питомца")
                    startForegroundService(Intent(this@MainActivity, PetService::class.java))
                    handler.postDelayed({ refresh() }, 500)
                }
            }
        }
        root.addView(toggle)

        root.addView(Button(this).apply {
            text = "Покормить питомца"
            setOnClickListener {
                if (PetService.running) {
                    startForegroundService(
                        Intent(this@MainActivity, PetService::class.java).setAction(PetService.ACTION_FEED)
                    )
                } else {
                    Toast.makeText(this@MainActivity, "Сначала запусти питомца", Toast.LENGTH_SHORT).show()
                }
            }
        })

        addRow(root, "Персонаж", listOf("Clawd", "Шунька", "Енот"), "character", 0)
        addRow(root, "Размер", listOf("Маленький", "Средний", "Большой"), "size", 1)
        addRow(root, "Цвет", listOf("Claude", "Мятный", "Лавандовый"), "color", 0)
        colorButtons = rows["color:0"] ?: emptyList()
        addRow(root, "Гравитация", listOf("Включена", "Выключена"), "gravity", 0)
        addTimeRow(root, "Засыпает через", "t_sleep",
            listOf("30 сек", "1 мин", "2 мин", "5 мин", "10 мин", "Не спит"),
            listOf(30, 60, 120, 300, 600, 0), 60)
        addTimeRow(root, "Просит внимания через", "t_ask",
            listOf("Авто", "10 сек", "30 сек", "1 мин", "2 мин"),
            listOf(-1, 10, 30, 60, 120), -1)
        addTimeRow(root, "Обижается через", "t_neglect",
            listOf("Авто", "10 сек", "30 сек", "1 мин", "2 мин"),
            listOf(-1, 10, 30, 60, 120), -1)
        addTimeRow(root, "Реакции на приложения: пауза между реакциями", "t_react",
            listOf("Выкл", "10 сек", "30 сек", "1 мин", "2 мин", "5 мин"),
            listOf(0, 10, 30, 60, 120, 300), 120)
        addTimeRow(root, "Закрывать приложение, если игнорируешь", "t_close",
            listOf("Выкл", "1 мин", "2 мин", "5 мин", "10 мин", "20 мин", "30 мин"),
            listOf(0, 60, 120, 300, 600, 1200, 1800), 0)
        a11yStatus = TextView(this).apply {
            textSize = 14f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, dp(12), 0, dp(4))
        }
        root.addView(a11yStatus)
        root.addView(Button(this).apply {
            text = "Включить доступ к экрану"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        root.addView(TextView(this).apply {
            text = "Реакции и закрытие приложений работают через «Специальные возможности»: найдите «Питомец: доступ к экрану» и включите. Служба видит только название открытого приложения (в Телеграме ещё заголовок чата), ничего не сохраняет и никуда не отправляет. «Закрыть» просто сворачивает приложение на главный экран. На Android 13+ для приложений, установленных вручную, сначала откройте Настройки → Приложения → это приложение → ⋮ → «Разрешить ограниченные настройки»."
            textSize = 12f
            setTextColor(0xFF999999.toInt())
        })

        root.addView(TextView(this).apply {
            text = "\nТап — ткнуть (если он наелся, выплюнет кнопку)\nДвойной тап — прыжок\nУдержание и водить пальцем — погладить\nПеретаскивание — перенести, резкий бросок — полёт\nНаклоняй телефон — он съезжает, подбрось — прыгнет\nПотряси — закружится голова\nЕсли подбросить к верху экрана — повиснет на руках\nКормить можно кнопкой здесь или из шторки уведомлений\nКучку убирают тапом"
            textSize = 14f
            setTextColor(0xFF999999.toInt())
        })

        setContentView(ScrollView(this).apply {
            setBackgroundColor(0xFF1A1A1A.toInt())
            addView(root)
        })
    }

    private fun fmtSec(v: Int): String =
        if (v >= 60 && v % 60 == 0) (v / 60).toString() + " мин" else v.toString() + " с"

    // Ряд кнопок с готовыми значениями времени + кнопка «Установить своё время».
    // Поле ввода появляется под рядом только после нажатия на эту кнопку.
    private fun addTimeRow(root: LinearLayout, title: String, key: String, labels: List<String>, secs: List<Int>, def: Int) {
        val d = resources.displayMetrics.density
        root.addView(TextView(this).apply {
            text = title
            textSize = 14f
            setTextColor(0xFFCCCCCC.toInt())
            setPadding(0, (16 * d).toInt(), 0, 0)
        })
        val presets = labels.mapIndexed { i, name ->
            Button(this).apply {
                text = name
                isAllCaps = false
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                setOnClickListener {
                    customOpen[key] = false
                    prefs().edit().putInt(key, secs[i]).apply()
                    refresh()
                }
            }
        }
        val per = if (labels.size <= 4) labels.size else (labels.size + 1) / 2
        presets.chunked(per).forEach { chunk ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            chunk.forEach { line.addView(it) }
            root.addView(line)
        }
        val customBtn = Button(this).apply {
            text = "Установить своё время"
            isAllCaps = false
        }
        root.addView(customBtn)
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            visibility = View.GONE
        }
        val input = EditText(this).apply {
            hint = "секунд"
            setHintTextColor(0xFF666666.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            inputType = InputType.TYPE_CLASS_NUMBER
            setSingleLine()
        }
        val ok = Button(this).apply {
            text = "ОК"
        }
        box.addView(input, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        box.addView(ok)
        root.addView(box)
        customBtn.setOnClickListener {
            customOpen[key] = true
            refresh()
            input.requestFocus()
        }
        ok.setOnClickListener {
            val n = input.text.toString().trim().toIntOrNull()
            if (n != null && n > 0) {
                customOpen[key] = true
                prefs().edit().putInt(key, n).apply()
                Toast.makeText(this, "Готово: " + fmtSec(n), Toast.LENGTH_SHORT).show()
                refresh()
            } else {
                Toast.makeText(this, "Введите число секунд", Toast.LENGTH_SHORT).show()
            }
        }
        timeRefresh.add {
            val v = prefs().getInt(key, def)
            val idx = secs.indexOf(v)
            val isCustom = idx < 0
            val open = isCustom || customOpen[key] == true
            presets.forEachIndexed { i, b -> b.alpha = if (i == idx) 1f else 0.45f }
            customBtn.alpha = if (open) 1f else 0.45f
            customBtn.text = if (isCustom) "Своё время: " + fmtSec(v) else "Установить своё время"
            box.visibility = if (open) View.VISIBLE else View.GONE
            if (isCustom && input.text.isEmpty()) input.setText(v.toString())
        }
    }

    private fun addRow(root: LinearLayout, title: String, items: List<String>, key: String, def: Int) {
        root.addView(TextView(this).apply {
            text = title
            textSize = 14f
            setTextColor(0xFFCCCCCC.toInt())
            setPadding(0, (16 * resources.displayMetrics.density).toInt(), 0, 0)
        })
        val buttons = items.mapIndexed { i, name ->
            Button(this).apply {
                text = name
                isAllCaps = false
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                setOnClickListener {
                    prefs().edit().putInt(key, i).apply()
                    refresh()
                    if (PetService.running) {
                        startForegroundService(Intent(this@MainActivity, PetService::class.java))
                    }
                }
            }
        }
        // длинные ряды (5-7 кнопок) переносим на вторую строку
        val per = if (items.size <= 4) items.size else (items.size + 1) / 2
        buttons.chunked(per).forEach { chunk ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            chunk.forEach { line.addView(it) }
            root.addView(line)
        }
        rows[key + ":" + def] = buttons
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun a11yEnabled(): Boolean {
        val s = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        return s.contains(packageName) && s.contains("PetAccessibilityService")
    }

    private fun refresh() {
        a11yStatus.text = if (a11yEnabled()) "Доступ к экрану: включён" else "Доступ к экрану: выключен"
        status.text = when {
            !Settings.canDrawOverlays(this) -> "Нужно разрешение «Поверх других окон»"
            PetService.running -> "Питомец живёт на экране"
            else -> "Готово. Нажми «Запустить питомца»"
        }
        toggle.text = if (PetService.running) "Остановить питомца" else "2. Запустить питомца"
        // у каждого персонажа свои цвета: у Clawd три, у Шуньки два
        val colorNames = when (prefs().getInt("character", 0)) {
            1 -> listOf("Каштан", "Серебро")
            2 -> listOf("Серый", "Рыжий")
            else -> listOf("Claude", "Мятный", "Лавандовый")
        }
        colorButtons.forEachIndexed { i, b ->
            if (i < colorNames.size) {
                b.text = colorNames[i]
                b.visibility = View.VISIBLE
            } else {
                b.visibility = View.GONE
            }
        }
        timeRefresh.forEach { it() }
        for ((k, buttons) in rows) {
            val parts = k.split(":")
            val visible = buttons.count { it.visibility == View.VISIBLE }.coerceAtLeast(1)
            val sel = prefs().getInt(parts[0], parts[1].toInt()).coerceAtMost(visible - 1)
            buttons.forEachIndexed { i, b -> b.alpha = if (i == sel) 1f else 0.45f }
        }
    }
}
