package com.example.fifa26schedular.data.local

import android.content.Context
import androidx.core.content.edit

class SearchHistoryRepository(context: Context) {

    private val prefs = context.getSharedPreferences("search_history", Context.MODE_PRIVATE)

    fun getHistory(): List<String> {
        val raw = prefs.getString(KEY, "") ?: ""
        return if (raw.isEmpty()) emptyList() else raw.split(DELIMITER).filter { it.isNotBlank() }
    }

    fun add(query: String) {
        val list = getHistory().toMutableList()
        list.remove(query)
        list.add(0, query)
        save(list.take(MAX_ITEMS))
    }

    fun remove(query: String) {
        save(getHistory().filter { it != query })
    }

    fun clearAll() {
        prefs.edit { remove(KEY) }
    }

    private fun save(list: List<String>) {
        prefs.edit { putString(KEY, list.joinToString(DELIMITER)) }
    }

    companion object {
        private const val KEY = "history"
        private const val DELIMITER = "|"
        private const val MAX_ITEMS = 10
    }
}
