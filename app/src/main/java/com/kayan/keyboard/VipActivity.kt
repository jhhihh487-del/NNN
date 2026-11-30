package com.kayan.keyboard

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*

class VipActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("kayan_vip", MODE_PRIVATE) }
    private val fontNames = listOf(
        "افتراضي", "نسخ", "سيريف", "عريض", "خفيف", "أحادي المسافة"
    )
    private val fontValues = listOf("default", "sans", "serif", "bold", "light", "mono")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFFF1F2F4.toInt())
        }
        val header = TextView(this).apply {
            text = "اجعلها VIP"
            textSize = 25f
            gravity = Gravity.CENTER_VERTICAL or Gravity.END
            setPadding(20, 18, 20, 18)
            setTextColor(Color.WHITE)
            setBackgroundColor(0xFF087CF0.toInt())
        }
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 12, 16, 24)
        }
        root.addView(header)
        root.addView(ScrollView(this).apply { addView(body) }, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)

        body.addView(sectionTitle("الخطوط العربية"))
        val spinner = Spinner(this)
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, fontNames)
        val selected = prefs.getString("font", "default")
        spinner.setSelection(fontValues.indexOf(selected).coerceAtLeast(0))
        body.addView(spinner)
        val preview = TextView(this).apply {
            text = "لوحة مفاتيح اجعلها VIP — مرحباً بك"
            textSize = 22f
            gravity = Gravity.CENTER
            setPadding(12, 22, 12, 22)
            setTextColor(0xFF20242A.toInt())
            background = rounded(Color.WHITE)
        }
        body.addView(preview, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 10 })
        fun applyFont(value: String) {
            preview.typeface = when (value) {
                "serif" -> Typeface.create("serif", Typeface.NORMAL)
                "bold" -> Typeface.create("sans-serif", Typeface.BOLD)
                "light" -> Typeface.create("sans-serif-light", Typeface.NORMAL)
                "mono" -> Typeface.create("monospace", Typeface.NORMAL)
                else -> Typeface.create("sans-serif", Typeface.NORMAL)
            }
        }
        applyFont(selected ?: "default")
        spinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                val value = fontValues[position]
                prefs.edit().putString("font", value).apply()
                applyFont(value)
            }
        }

        body.addView(sectionTitle("ألوان VIP"))
        val colors = listOf(
            "أزرق" to 0xFF087CF0.toInt(), "بنفسجي" to 0xFF8E35C8.toInt(),
            "وردي" to 0xFFE91E63.toInt(), "أخضر" to 0xFF42B653.toInt(),
            "برتقالي" to 0xFFFFA51F.toInt(), "داكن" to 0xFF30343B.toInt()
        )
        colors.forEach { (name, color) ->
            val item = TextView(this).apply {
                text = "●   $name"
                textSize = 18f
                setTextColor(color)
                setPadding(14, 14, 14, 14)
                background = rounded(Color.WHITE)
                setOnClickListener {
                    prefs.edit().putInt("accent", color).apply()
                    Toast.makeText(this@VipActivity, "تم اختيار لون $name", Toast.LENGTH_SHORT).show()
                }
            }
            body.addView(item, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 7 })
        }

        body.addView(sectionTitle("خيارات إضافية"))
        listOf("تأثيرات المفاتيح", "خلفية مخصصة", "شكل حواف المفاتيح", "حجم الحروف").forEach { label ->
            body.addView(TextView(this).apply {
                text = "›   $label"
                textSize = 17f
                setTextColor(0xFF30343B.toInt())
                setPadding(12, 15, 12, 15)
                background = rounded(Color.WHITE)
            }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 6 })
        }
    }

    private fun sectionTitle(value: String) = TextView(this).apply {
        text = value
        textSize = 20f
        setTextColor(0xFF087CF0.toInt())
        setPadding(2, 20, 2, 8)
    }

    private fun rounded(color: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = 14f
    }
}
