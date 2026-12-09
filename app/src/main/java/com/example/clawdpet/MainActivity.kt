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
        addRow(root, "Засыпает через", listOf("30 сек", "1 мин", "2 мин", "5 мин", "10 мин", "Не спит"), "sleepidx", 1)
        addRow(root, "Реакции на приложения", listOf("Выкл", "Редко", "Средне", "Часто", "Тест"), "react", 2)
        addRow(root, "Закрывать приложение, если игнорируешь", listOf("Выкл", "1 мин", "2 мин", "5 мин", "10 мин", "20 мин", "30 мин"), "closemin", 0)
        root.addView(TextView(this).apply {
            text = "Свои тайминги в секундах. Если поле заполнено, оно важнее кнопок выше. Пусто — по умолчанию."
            textSize = 14f
            setTextColor(0xFFCCCCCC.toInt())
            setPadding(0, dp(20), 0, dp(4))
        })
        val fields = listOf(
            "c_sleep" to "Засыпает через (сек)",
            "c_ask" to "Просит внимания через (сек)",
            "c_neglect" to "Обижается через (сек)",
            "c_close" to "Закрывает приложение через (сек)",
            "c_react" to "Пауза между реакциями на приложения (сек)"
        )
        val edits = HashMap<String, EditText>()
        for ((k, label) in fields) {
            root.addView(TextView(this).apply {
                text = label
                textSize = 13f
                setTextColor(0xFF999999.toInt())
                setPadding(0, dp(8), 0, 0)
            })
            val et = EditText(this).apply {
                hint = "по умолчанию"
                setHintTextColor(0xFF666666.toInt())
                setTextColor(0xFFFFFFFF.toInt())
                inputType = InputType.TYPE_CLASS_NUMBER
                setSingleLine()
                val v = prefs().getInt(k, 0)
                if (v > 0) setText(v.toString())
            }
            edits[k] = et
            root.addView(et)
        }
        root.addView(Button(this).apply {
            text = "Сохранить тайминги"
            setOnClickListener {
                val ed = prefs().edit()
                for ((k, et) in edits) {
                    val v = et.text.toString().trim().toIntOrNull()
                    if (v != null && v > 0) ed.putInt(k, v) else ed.remove(k)
                }
                ed.apply()
                Toast.makeText(this@MainActivity, "Тайминги сохранены", Toast.LENGTH_SHORT).show()
            }
        })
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
        for ((k, buttons) in rows) {
            val parts = k.split(":")
            val visible = buttons.count { it.visibility == View.VISIBLE }.coerceAtLeast(1)
            val sel = prefs().getInt(parts[0], parts[1].toInt()).coerceAtMost(visible - 1)
            buttons.forEachIndexed { i, b -> b.alpha = if (i == sel) 1f else 0.45f }
        }
    }
}
