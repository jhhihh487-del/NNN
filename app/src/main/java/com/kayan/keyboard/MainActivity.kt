package com.kayan.keyboard

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.provider.Settings
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 28)
            setBackgroundColor(0xFFF4F6FA.toInt())
        }
        val title = TextView(this).apply {
            text = "لوحة مفاتيح VIP"
            textSize = 26f
            setTextColor(0xFF087CF0.toInt())
        }
        val desc = TextView(this).apply {
            text = "فعّل لوحة مفاتيح VIP من إعدادات النظام، ثم اخترها من قائمة لوحات الإدخال."
            textSize = 16f
            setPadding(0, 18, 0, 24)
        }
        val enable = Button(this).apply {
            text = "تفعيل لوحة المفاتيح"
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        }
        val choose = Button(this).apply {
            text = "اختيار VIP للكتابة"
            setOnClickListener {
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showInputMethodPicker()
            }
        }
        val shortcuts = Button(this).apply {
            text = "إدارة الاختصارات"
            setOnClickListener { startActivity(Intent(this@MainActivity, ShortcutsActivity::class.java)) }
        }
        val settings = Button(this).apply {
            text = "إعدادات لوحة المفاتيح"
            setOnClickListener { startActivity(Intent(this@MainActivity, SettingsActivity::class.java)) }
        }
        val vip = Button(this).apply {
            text = "اجعلها VIP"
            setOnClickListener { startActivity(Intent(this@MainActivity, VipActivity::class.java)) }
        }
        layout.addView(title); layout.addView(desc); layout.addView(enable)
        layout.addView(choose); layout.addView(shortcuts); layout.addView(settings); layout.addView(vip)
        setContentView(layout)
    }
}
