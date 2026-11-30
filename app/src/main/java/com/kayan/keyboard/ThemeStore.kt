package com.kayan.keyboard

import android.content.Context

data class KayanTheme(
    val id: String,
    val name: String,
    val accent: Int,
    val key: Int,
    val background: Int,
    val text: Int
)

object ThemeStore {
    private const val PREFS = "kayan_theme"
    private const val KEY = "selected_theme"

    val themes = listOf(
        KayanTheme("blue", "أزرق كلاسيكي", 0xFF087CF0.toInt(), 0xFFFFFFFF.toInt(), 0xFFE2E4E8.toInt(), 0xFF20242A.toInt()),
        KayanTheme("orange", "برتقالي", 0xFFFFA51F.toInt(), 0xFFFFFFFF.toInt(), 0xFFECEFF1.toInt(), 0xFF292929.toInt()),
        KayanTheme("purple", "بنفسجي", 0xFF8E35C8.toInt(), 0xFFFFFFFF.toInt(), 0xFFE9E4EF.toInt(), 0xFF29232F.toInt()),
        KayanTheme("pink", "وردي", 0xFFE91E63.toInt(), 0xFFFFFFFF.toInt(), 0xFFF2E8ED.toInt(), 0xFF30252B.toInt()),
        KayanTheme("green", "أخضر", 0xFF42B653.toInt(), 0xFFFFFFFF.toInt(), 0xFFE8EFEA.toInt(), 0xFF253029.toInt()),
        KayanTheme("dark", "داكن", 0xFF30343B.toInt(), 0xFF424750.toInt(), 0xFF17191D.toInt(), 0xFFF4F4F4.toInt()),
        KayanTheme("red", "أحمر", 0xFFE94343.toInt(), 0xFFFFFFFF.toInt(), 0xFFF0E8E8.toInt(), 0xFF302424.toInt()),
        KayanTheme("teal", "فيروزي", 0xFF009E9A.toInt(), 0xFFFFFFFF.toInt(), 0xFFE5F0EF.toInt(), 0xFF20302F.toInt())
    )

    fun current(context: Context): KayanTheme {
        val id = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "blue")
        return themes.firstOrNull { it.id == id } ?: themes.first()
    }

    fun select(context: Context, id: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, id).apply()
    }
}
