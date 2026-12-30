package com.sweep.app.data

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject

/** Wrapper over SharedPreferences for the few things we persist locally. */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("sweep_prefs", Context.MODE_PRIVATE)

    var darkMode: Boolean
        get() = prefs.getBoolean(KEY_DARK, false)
        set(value) = prefs.edit().putBoolean(KEY_DARK, value).apply()

    var onboardingDone: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDED, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDED, value).apply()

    var sweptCount: Int
        get() = prefs.getInt(KEY_SWEPT_COUNT, 0)
        set(value) = prefs.edit().putInt(KEY_SWEPT_COUNT, value).apply()

    var sweptBytes: Long
        get() = prefs.getLong(KEY_SWEPT_BYTES, 0L)
        set(value) = prefs.edit().putLong(KEY_SWEPT_BYTES, value).apply()

    /** The bin. Persisted so it survives app restarts until items are restored or deleted. */
    fun saveTrashed(entries: List<MediaEntry>) {
        val arr = JSONArray()
        entries.forEach { e ->
            val o = JSONObject()
            o.put("id", e.id)
            o.put("uri", e.uri.toString())
            o.put("name", e.name)
            o.put("size", e.sizeBytes)
            o.put("date", e.dateAddedSec)
            o.put("type", e.type.name)
            arr.put(o)
        }
        prefs.edit().putString(KEY_TRASH, arr.toString()).apply()
    }

    fun loadTrashed(): List<MediaEntry> {
        val s = prefs.getString(KEY_TRASH, null) ?: return emptyList()
        return try {
            val arr = JSONArray(s)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                MediaEntry(
                    id = o.getLong("id"),
                    uri = Uri.parse(o.getString("uri")),
                    name = o.getString("name"),
                    sizeBytes = o.getLong("size"),
                    dateAddedSec = o.getLong("date"),
                    type = MediaType.valueOf(o.getString("type"))
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private companion object {
        const val KEY_DARK = "dark_mode"
        const val KEY_ONBOARDED = "onboarding_done"
        const val KEY_SWEPT_COUNT = "swept_count"
        const val KEY_SWEPT_BYTES = "swept_bytes"
        const val KEY_TRASH = "trash_list"
    }
}
