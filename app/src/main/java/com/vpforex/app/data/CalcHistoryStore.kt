package com.vpforex.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class CalcHistoryItem(
    val expression: String,
    val result: String
)

class CalcHistoryStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("vpforex_calc", Context.MODE_PRIVATE)

    fun load(): List<CalcHistoryItem> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                CalcHistoryItem(obj.getString("expr"), obj.getString("res"))
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun save(items: List<CalcHistoryItem>) {
        val arr = JSONArray()
        items.take(30).forEach { item ->
            arr.put(JSONObject().apply {
                put("expr", item.expression)
                put("res", item.result)
            })
        }
        prefs.edit().putString(KEY_HISTORY, arr.toString()).apply()
    }

    fun clear() {
        prefs.edit().remove(KEY_HISTORY).apply()
    }

    companion object {
        private const val KEY_HISTORY = "calc_history"
    }
}
