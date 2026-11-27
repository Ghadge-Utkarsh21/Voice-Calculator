package com.talkcalc.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

class HistoryRepository(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("talkcalc_history_prefs", Context.MODE_PRIVATE)
    private val PREF_KEY_HISTORY = "history_json"

    private val _history = MutableStateFlow<List<HistoryItem>>(emptyList())
    val history: StateFlow<List<HistoryItem>> = _history.asStateFlow()

    init {
        loadHistory()
    }

    private fun loadHistory() {
        val jsonStr = prefs.getString(PREF_KEY_HISTORY, null)
        if (jsonStr.isNullOrEmpty()) {
            _history.value = emptyList()
            return
        }

        try {
            val jsonArray = JSONArray(jsonStr)
            val list = mutableListOf<HistoryItem>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    HistoryItem(
                        id = obj.optString("id"),
                        expression = obj.optString("expression"),
                        result = obj.optString("result"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
            _history.value = list
        } catch (_: Exception) {
            _history.value = emptyList()
        }
    }

    private fun saveHistory(list: List<HistoryItem>) {
        _history.value = list
        val jsonArray = JSONArray()
        for (item in list.take(100)) { // limit to 100 items
            val obj = JSONObject().apply {
                put("id", item.id)
                put("expression", item.expression)
                put("result", item.result)
                put("timestamp", item.timestamp)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString(PREF_KEY_HISTORY, jsonArray.toString()).apply()
    }

    fun addHistory(item: HistoryItem) {
        val current = _history.value.toMutableList()
        current.add(0, item) // newest first
        saveHistory(current)
    }

    fun deleteItem(id: String) {
        val current = _history.value.filter { it.id != id }
        saveHistory(current)
    }

    fun clearAll() {
        saveHistory(emptyList())
    }
}
