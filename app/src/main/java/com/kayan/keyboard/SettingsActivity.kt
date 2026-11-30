package com.kayan.keyboard

import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class SettingsActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("kayan_settings", Context.MODE_PRIVATE) }
    private lateinit var body: LinearLayout
    private val blue = 0xFF087CF0.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFFF0F2F3.toInt())
        }
        val header = TextView(this).apply {
            text = "الإعدادات"
            textSize = 24f
            gravity = Gravity.CENTER_VERTICAL or Gravity.END
            setTextColor(Color.WHITE)
            setPadding(20, 18, 20, 18)
            setBackgroundColor(blue)
        }
        body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 8, 16, 24)
        }
        root.addView(header)
        root.addView(ScrollView(this).apply { addView(body) }, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        buildSettings()
    }

    private fun buildSettings() {
        body.removeAllViews()
        section("التخصيص")
        action("اختيار الثيمات") { startActivity(Intent(this, ThemesActivity::class.java)) }
        action("اجعلها VIP — الخطوط والألوان") { startActivity(Intent(this, VipActivity::class.java)) }

        section("لوحة المفاتيح")
        toggle("إظهار صف الأرقام", "number_row", true)
        toggle("عرض شريط الاقتراحات السريعة", "suggestions", true)
        toggle("إظهار زر تبديل اللغة", "language_key", true)
        toggle("إظهار أزرار الفاصلة والنقطة", "punctuation", true)
        info("اللغات المدعومة في هذا الإصدار: العربية والإنجليزية. التبديل يتم من زر اللغة داخل لوحة المفاتيح.")

        section("الاختصارات")
        action("إدارة الاختصارات الشخصية") { startActivity(Intent(this, ShortcutsActivity::class.java)) }
        info("اكتب الاختصار المحفوظ ثم اضغط مسافة أو علامة ترقيم ليتم استبداله بالنص الكامل.")

        section("حول التطبيق")
        info("لوحة مفاتيح VIP\nالإصدار 1.2.0\nالحزمة: com.kayan.keyboard")

        section("إعادة الضبط")
        action("إعادة ضبط إعدادات لوحة المفاتيح") {
            prefs.edit().clear().apply()
            Toast.makeText(this, "تمت إعادة ضبط الإعدادات", Toast.LENGTH_SHORT).show()
            buildSettings()
        }
    }

    private fun section(title: String) {
        body.addView(TextView(this).apply {
            text = title; textSize = 19f; setTextColor(blue); setPadding(0, 20, 0, 8)
        })
    }

    private fun toggle(label: String, key: String, default: Boolean) {
        body.addView(Switch(this).apply {
            text = label; textSize = 15f; setTextColor(0xFF30363B.toInt())
            isChecked = prefs.getBoolean(key, default)
            setPadding(4, 8, 4, 8)
            setOnCheckedChangeListener { _, checked -> prefs.edit().putBoolean(key, checked).apply() }
        })
        body.addView(separator())
    }

    private fun action(label: String, callback: () -> Unit) {
        body.addView(TextView(this).apply {
            text = "›   $label"; textSize = 16f; setTextColor(0xFF343A40.toInt())
            setPadding(8, 15, 8, 15); setOnClickListener { callback() }
        })
        body.addView(separator())
    }

    private fun info(value: String) {
        body.addView(TextView(this).apply {
            text = value; textSize = 14f; setTextColor(0xFF777777.toInt()); setPadding(8, 10, 8, 10)
        })
    }

    private fun separator() = android.view.View(this).apply {
        setBackgroundColor(0xFFD8DDE1.toInt()); layoutParams = LinearLayout.LayoutParams(-1, 1)
    }
}
