package com.kayan.keyboard

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*

class ThemesActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFFE6E7E9.toInt())
        }
        val bar = TextView(this).apply {
            text = "الثيمات"
            textSize = 25f
            gravity = Gravity.CENTER_VERTICAL or Gravity.END
            setPadding(20, 18, 20, 18)
            setTextColor(Color.WHITE)
            setBackgroundColor(ThemeStore.current(this@ThemesActivity).accent)
        }
        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 12, 12, 24)
        }
        root.addView(bar)
        root.addView(ScrollView(this).apply { addView(list) }, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)

        ThemeStore.themes.forEach { theme ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(12, 12, 12, 12)
                background = GradientDrawable().apply {
                    setColor(Color.WHITE); cornerRadius = 18f
                }
            }
            val preview = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(8, 14, 8, 14)
                background = GradientDrawable().apply {
                    setColor(theme.background); cornerRadius = 12f
                }
            }
            val suggestions = TextView(this).apply {
                text = "اقتراحات     مرحباً     شكراً"
                gravity = Gravity.CENTER
                textSize = 15f
                setTextColor(Color.WHITE)
                setPadding(8, 8, 8, 8)
                background = GradientDrawable().apply { setColor(theme.accent); cornerRadius = 8f }
            }
            preview.addView(suggestions, LinearLayout.LayoutParams(-1, -2))
            val keys = TextView(this).apply {
                text = " ق   و   ي   ر   ت   ب   ا   س   "
                gravity = Gravity.CENTER
                textSize = 20f
                setTextColor(theme.text)
                setPadding(6, 18, 6, 18)
                background = GradientDrawable().apply { setColor(theme.key); cornerRadius = 8f }
            }
            preview.addView(keys, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 6 })
            val label = TextView(this).apply {
                text = theme.name + if (ThemeStore.current(this@ThemesActivity).id == theme.id) "   ✓ مُفعّل" else ""
                textSize = 18f
                setTextColor(0xFF30343B.toInt())
                setPadding(8, 12, 8, 4)
            }
            val apply = Button(this).apply {
                text = "تطبيق الثيم"
                setOnClickListener {
                    ThemeStore.select(this@ThemesActivity, theme.id)
                    Toast.makeText(this@ThemesActivity, "تم اختيار ${theme.name}. أعد فتح لوحة المفاتيح لتحديثها.", Toast.LENGTH_LONG).show()
                    recreate()
                }
            }
            card.addView(preview); card.addView(label); card.addView(apply)
            list.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 14 })
        }
    }
}
