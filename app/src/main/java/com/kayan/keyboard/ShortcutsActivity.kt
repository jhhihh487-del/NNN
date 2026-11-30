package com.kayan.keyboard

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.view.ViewGroup
import android.widget.*

class ShortcutsActivity : Activity() {
    private lateinit var list: LinearLayout
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 24, 20, 20)
            setBackgroundColor(0xFFF4F6FA.toInt())
        }
        val title = TextView(this).apply {
            text = "اختصاراتي"
            textSize = 25f
            setTextColor(0xFF087CF0.toInt())
        }
        val add = Button(this).apply {
            text = "＋ إضافة اختصار"
            setOnClickListener { addShortcut() }
        }
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        outer.addView(title); outer.addView(add)
        outer.addView(ScrollView(this).apply { addView(list) },
            LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(outer)
        render()
    }

    private fun addShortcut(existing: Shortcut? = null) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(12, 8, 12, 8) }
        val trigger = EditText(this).apply { hint = "الاختصار مثل: شكرًا"; setText(existing?.trigger ?: "") }
        val replacement = EditText(this).apply {
            hint = "النص الكامل الذي سيتم إدراجه"
            setText(existing?.replacement ?: "")
            minLines = 2
        }
        box.addView(trigger); box.addView(replacement)
        AlertDialog.Builder(this).setTitle(if (existing == null) "اختصار جديد" else "تعديل الاختصار")
            .setView(box)
            .setPositiveButton("حفظ") { _, _ ->
                val t = trigger.text.toString().trim()
                val r = replacement.text.toString()
                if (t.isNotEmpty() && r.isNotEmpty()) {
                    val items = ShortcutStore.all(this)
                    if (existing != null) items.remove(existing)
                    items.removeAll { it.trigger == t }
                    items.add(0, Shortcut(t, r))
                    ShortcutStore.save(this, items)
                    render()
                }
            }.setNegativeButton("إلغاء", null).show()
    }

    private fun render() {
        list.removeAllViews()
        ShortcutStore.all(this).forEach { item ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(14, 12, 14, 12)
                setBackgroundColor(Color.WHITE)
            }
            row.addView(TextView(this).apply {
                text = item.trigger
                textSize = 18f
                setTextColor(0xFF087CF0.toInt())
            })
            row.addView(TextView(this).apply { text = item.replacement; textSize = 15f })
            val actions = LinearLayout(this)
            actions.addView(Button(this).apply { text = "تعديل"; setOnClickListener { addShortcut(item) } })
            actions.addView(Button(this).apply {
                text = "حذف"
                setOnClickListener {
                    val items = ShortcutStore.all(this@ShortcutsActivity)
                    items.remove(item); ShortcutStore.save(this@ShortcutsActivity, items); render()
                }
            })
            row.addView(actions)
            val lp = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 10 }
            list.addView(row, lp)
        }
    }
}
