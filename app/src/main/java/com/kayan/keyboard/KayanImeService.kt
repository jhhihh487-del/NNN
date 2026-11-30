package com.kayan.keyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.text.InputType
import android.widget.*

class KayanImeService : InputMethodService() {
    private var arabic = true
    private var toolsOpen = false
    private var numbersOpen = false
    private var symbolsOpen = false
    private lateinit var content: LinearLayout
    private lateinit var keyboardRoot: LinearLayout

    private val theme get() = ThemeStore.current(this)
    private val prefs get() = getSharedPreferences("kayan_settings", MODE_PRIVATE)
    private val vipPrefs get() = getSharedPreferences("kayan_vip", MODE_PRIVATE)
    private val accent: Int get() = vipPrefs.getInt("accent", theme.accent)
    private val keyBackground: Int get() = theme.key
    private val keyText: Int get() = theme.text

    override fun onCreateInputView(): View {
        keyboardRoot = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(4), dp(4), dp(4))
            setBackgroundColor(theme.background)
        }
        val toolbar = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(accent)
        }
        listOf("↑", "شكراً", "تم", "شو", "☰").forEachIndexed { index, label ->
            val item = TextView(this).apply {
                text = label
                textSize = if (index == 4) 27f else 16f
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                setPadding(dp(5), dp(9), dp(5), dp(9))
                setOnClickListener {
                    when (index) {
                        4 -> { toolsOpen = !toolsOpen; renderBody() }
                        1, 2, 3 -> commitWithShortcut(label)
                        else -> requestHideSelf(0)
                    }
                }
            }
            toolbar.addView(item, LinearLayout.LayoutParams(0, -2, 1f))
        }
        keyboardRoot.addView(toolbar)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        keyboardRoot.addView(content, LinearLayout.LayoutParams(-1, -2))
        renderBody()
        return keyboardRoot
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        if (::content.isInitialized) renderBody()
    }

    private fun renderBody() {
        if (!::content.isInitialized) return
        content.removeAllViews()
        if (::keyboardRoot.isInitialized) keyboardRoot.setBackgroundColor(theme.background)
        if (toolsOpen) {
            val names = listOf(
                "الإعدادات", "تحويلات", "الآلة الحاسبة", "الاختصارات",
                "الأشكال", "بحث", "ذاكرة النصوص", "إيموجي",
                "صندوق الرسائل", "رسم الرموز", "صورة متحركة", "إيجاد صور",
                "الثيمات", "اجعلها VIP"
            )
            val icons = listOf("⚙️", "🔄", "🧮", "📋", "🧩", "🔍", "📄", "😊", "💬", "✳", "GIF", "😍", "🎨", "VIP")
            val grid = GridLayout(this).apply { columnCount = 4; setPadding(dp(2), dp(6), dp(2), dp(6)) }
            names.forEachIndexed { index, name ->
                val card = TextView(this).apply {
                    text = "${icons[index]}\n$name"
                    textSize = 11f
                    gravity = Gravity.CENTER
                    setTextColor(theme.text)
                    setPadding(dp(3), dp(9), dp(3), dp(9))
                    background = rounded(keyBackground, 12)
                    setOnClickListener {
                        when (index) {
                            0 -> openScreen(SettingsActivity::class.java)
                            3 -> openScreen(ShortcutsActivity::class.java)
                            7 -> currentInputConnection?.commitText("😊", 1)
                            12 -> openScreen(ThemesActivity::class.java)
                            13 -> openScreen(VipActivity::class.java)
                            else -> Toast.makeText(this@KayanImeService, "$name غير مفعّلة في هذا الإصدار", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                val params = GridLayout.LayoutParams().apply {
                    width = 0
                    height = dp(72)
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(dp(3), dp(3), dp(3), dp(3))
                }
                grid.addView(card, params)
            }
            content.addView(grid)
            content.addView(button("العودة إلى لوحة المفاتيح", accent) {
                toolsOpen = false
                renderBody()
            }, LinearLayout.LayoutParams(-1, dp(42)))
            return
        }

        if (!isSensitiveInput() && prefs.getBoolean("suggestions", true)) {
            val suggestions = LinearLayout(this).apply {
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundColor(accent)
            }
            listOf("مرحباً", "شكراً", "كيف حالك؟").forEach { phrase ->
                suggestions.addView(
                    textButton(phrase, accent, Color.WHITE) { commitWithShortcut(phrase) },
                    LinearLayout.LayoutParams(0, dp(36), 1f)
                )
            }
            content.addView(suggestions)
        }

        if (prefs.getBoolean("number_row", true) && !numbersOpen && !symbolsOpen) {
            addKeyRow(listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"), dp(35))
        }

        val rows = when {
            numbersOpen -> listOf(
                listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
                listOf("@", "#", "\$", "%", "&", "-", "+", "(", ")", "/")
            )
            symbolsOpen -> listOf(
                listOf("!", "\"", "'", ":", ";", "/", "?", "\\", "*"),
                listOf("~", "`", "|", "•", "√", "π", "÷", "×", "¶")
            )
            arabic -> listOf(
                listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج", "د"),
                listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك"),
                listOf("ظ", "ط", "ذ", "ز", "ر", "و", "ى", "ة")
            )
            else -> listOf(
                listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
                listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
                listOf("z", "x", "c", "v", "b", "n", "m")
            )
        }
        rows.forEach { addKeyRow(it, dp(46)) }

        val bottom = LinearLayout(this).apply { gravity = Gravity.CENTER }
        bottom.addView(button(if (numbersOpen || symbolsOpen) "ABC" else "?123", accent) {
            if (numbersOpen || symbolsOpen) {
                numbersOpen = false
                symbolsOpen = false
            } else {
                numbersOpen = true
                symbolsOpen = false
            }
            renderBody()
        }, LinearLayout.LayoutParams(0, dp(46), 1.1f))

        if (numbersOpen || symbolsOpen) {
            bottom.addView(button(if (symbolsOpen) "123" else "=/<", accent) {
                symbolsOpen = !symbolsOpen
                numbersOpen = !symbolsOpen
                renderBody()
            }, LinearLayout.LayoutParams(0, dp(46), .9f))
        }

        val selectedLanguages = prefs.getString("selected_languages", "العربية,English (US)")
            .orEmpty().split(',').map { it.trim() }.filter { it.isNotEmpty() }
        if (prefs.getBoolean("language_key", true) && selectedLanguages.size > 1) {
            bottom.addView(button(if (arabic) "عربي" else "EN", keyBackground, keyText) {
                arabic = !arabic
                numbersOpen = false
                symbolsOpen = false
                renderBody()
            }, LinearLayout.LayoutParams(0, dp(46), 1.0f))
        }

        if (prefs.getBoolean("punctuation", true)) {
            bottom.addView(button(",", keyBackground, keyText) { commitWithShortcut(",") },
                LinearLayout.LayoutParams(0, dp(46), .65f))
        }
        bottom.addView(button("مسافة", keyBackground, keyText) { commitWithShortcut(" ") },
            LinearLayout.LayoutParams(0, dp(46), 2.8f))
        if (prefs.getBoolean("punctuation", true)) {
            bottom.addView(button(".", keyBackground, keyText) { commitWithShortcut(".") },
                LinearLayout.LayoutParams(0, dp(46), .65f))
        }
        bottom.addView(button("⌫", accent) { deletePreviousCharacter() },
            LinearLayout.LayoutParams(0, dp(46), .9f))
        bottom.addView(button("↵", accent) { performEnter() },
            LinearLayout.LayoutParams(0, dp(46), .85f))
        content.addView(bottom)
    }

    private fun addKeyRow(keys: List<String>, height: Int) {
        val line = LinearLayout(this).apply { gravity = Gravity.CENTER }
        keys.forEach { key ->
            line.addView(keyView(key) { commitWithShortcut(key) },
                LinearLayout.LayoutParams(0, height, 1f).apply {
                    setMargins(dp(2), dp(2), dp(2), dp(2))
                })
        }
        content.addView(line)
    }

    private fun commitWithShortcut(value: String) {
        val connection = currentInputConnection ?: return
        if (value == " " || value == "." || value == "," || value == "!" || value == "?") {
            val before = connection.getTextBeforeCursor(120, 0)?.toString().orEmpty()
            val token = before.takeLastWhile { !it.isWhitespace() && it !in ".,!؟?؛،:" }
            val replacement = if (!isSensitiveInput() && token.isNotEmpty()) ShortcutStore.expand(this, token) else null
            if (replacement != null) {
                connection.deleteSurroundingText(token.length, 0)
                connection.commitText(replacement + value, 1)
            } else {
                connection.commitText(value, 1)
            }
            return
        }
        connection.commitText(value, 1)
    }

    private fun isSensitiveInput(): Boolean {
        val type = currentInputEditorInfo?.inputType ?: return false
        val inputClass = type and InputType.TYPE_MASK_CLASS
        val variation = type and InputType.TYPE_MASK_VARIATION
        return (inputClass == InputType.TYPE_CLASS_TEXT && variation in setOf(
            InputType.TYPE_TEXT_VARIATION_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
        )) || (inputClass == InputType.TYPE_CLASS_NUMBER &&
            variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD)
    }

    private fun deletePreviousCharacter() {
        val connection = currentInputConnection ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            connection.deleteSurroundingTextInCodePoints(1, 0)
        } else {
            connection.deleteSurroundingText(1, 0)
        }
    }

    private fun performEnter() {
        val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
            ?: EditorInfo.IME_ACTION_NONE
        if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            currentInputConnection?.performEditorAction(action)
        } else {
            currentInputConnection?.commitText("\n", 1)
        }
    }

    private fun keyView(label: String, action: () -> Unit): TextView {
        val fontName = vipPrefs.getString("font", "default")
        val typeface = when (fontName) {
            "serif" -> Typeface.create("serif", Typeface.NORMAL)
            "bold" -> Typeface.create("sans-serif", Typeface.BOLD)
            "light" -> Typeface.create("sans-serif-light", Typeface.NORMAL)
            "mono" -> Typeface.create("monospace", Typeface.NORMAL)
            else -> Typeface.create("sans-serif", Typeface.NORMAL)
        }
        return TextView(this).apply {
            text = label
            textSize = 21f
            gravity = Gravity.CENTER
            this.typeface = typeface
            setTextColor(keyText)
            background = rounded(keyBackground, 7)
            setOnClickListener { action() }
        }
    }

    private fun button(label: String, color: Int, textColor: Int = Color.WHITE, action: () -> Unit): TextView =
        textButton(label, color, textColor, action)

    private fun textButton(label: String, color: Int, textColor: Int, action: () -> Unit): TextView =
        TextView(this).apply {
            text = label
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(textColor)
            background = rounded(color, 8)
            setOnClickListener { action() }
        }

    private fun openScreen(clazz: Class<*>) {
        toolsOpen = false
        requestHideSelf(0)
        startActivity(android.content.Intent(this, clazz).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun rounded(color: Int, radiusDp: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radiusDp).toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
