package com.kayan.keyboard

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Shortcut(val trigger: String, val replacement: String)

object ShortcutStore {
    private const val PREFS = "kayan_preferences"
    private const val KEY = "shortcuts"

    private fun defaults() = mutableListOf(
        Shortcut("شكرا", "شكراً جزيلاً لك"),
        Shortcut("سلام", "السلام عليكم ورحمة الله وبركاته"),
        Shortcut("brb", "Be right back")
    )

    fun all(context: Context): MutableList<Shortcut> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
        if (raw.isNullOrBlank()) return defaults().also { save(context, it) }
        return try {
            val arr = JSONArray(raw)
            MutableList(arr.length()) { i ->
                val item = arr.optJSONObject(i) ?: JSONObject()
                Shortcut(item.optString("trigger").trim(), item.optString("replacement"))
            }.filter { it.trigger.isNotBlank() && it.replacement.isNotEmpty() }.toMutableList()
        } catch (_: Exception) {
            defaults().also { save(context, it) }
        }
    }

    fun save(context: Context, items: List<Shortcut>) {
        val arr = JSONArray()
        val seen = HashSet<String>()
        items.forEach { item ->
            val trigger = item.trigger.trim()
            if (trigger.isNotEmpty() && item.replacement.isNotEmpty() && seen.add(trigger)) {
                arr.put(JSONObject().put("trigger", trigger).put("replacement", item.replacement))
            }
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, arr.toString()).apply()
    }

    fun expand(context: Context, token: String): String? {
        if (token.isBlank()) return null
        return all(context).firstOrNull { it.trigger == token }?.replacement
    }
}
