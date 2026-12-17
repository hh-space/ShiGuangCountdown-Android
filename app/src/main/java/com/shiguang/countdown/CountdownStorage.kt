package com.shiguang.countdown

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object CountdownStorage {
    private const val PREF_NAME = "shiguang_countdown_prefs"
    private const val KEY_EVENTS = "events_json"
    private const val KEY_FEATURED_ID = "featured_id"

    private val defaultEvents = listOf(
        CountdownEvent("ev-newyear-2027", "2027年元旦", "2027-01-01", "🎉", "indigo"),
        CountdownEvent("ev-spring-2027", "2027年春节", "2027-02-06", "🧧", "sunset"),
        CountdownEvent("ev-xmas-2026", "圣诞节", "2026-12-25", "🎄", "emerald"),
        CountdownEvent("ev-review-2026", "年度复盘总结", "2026-12-30", "🎯", "obsidian")
    )

    fun loadEvents(context: Context): MutableList<CountdownEvent> {
        val sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val raw = sp.getString(KEY_EVENTS, null) ?: return defaultEvents.toMutableList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<CountdownEvent>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    CountdownEvent(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        date = obj.getString("date"),
                        emoji = obj.optString("emoji", "🎉"),
                        theme = obj.optString("theme", "indigo")
                    )
                )
            }
            if (list.isEmpty()) defaultEvents.toMutableList() else list
        } catch (_: Exception) {
            defaultEvents.toMutableList()
        }
    }

    fun saveEvents(context: Context, events: List<CountdownEvent>) {
        val arr = JSONArray()
        events.forEach { ev ->
            val obj = JSONObject().apply {
                put("id", ev.id)
                put("title", ev.title)
                put("date", ev.date)
                put("emoji", ev.emoji)
                put("theme", ev.theme)
            }
            arr.put(obj)
        }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_EVENTS, arr.toString())
            .apply()
    }

    fun getFeaturedEvent(context: Context): CountdownEvent {
        val events = loadEvents(context)
        val sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val featuredId = sp.getString(KEY_FEATURED_ID, null)
        return events.find { it.id == featuredId } ?: events.first()
    }

    fun setFeaturedId(context: Context, id: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_FEATURED_ID, id)
            .apply()
    }
}
