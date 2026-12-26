package com.example.lantv

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Persists the user's list of saved servers (each with an optional alias). */
object Prefs {
    private const val FILE = "lan_movie_tv"
    private const val KEY_SAVED = "saved_servers"
    private const val KEY_LEGACY_HOST = "host"
    private const val KEY_LEGACY_PORT = "port"
    private const val KEY_LEGACY_NAME = "name"

    /** All servers the user has ever connected to, most recent first. */
    fun loadSaved(ctx: Context): MutableList<ServerInfo> {
        val prefs = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_SAVED, null)
        if (raw == null) {
            // Migration: older builds stored a single "last used" server under
            // host/port/name keys — fold it into the new list once.
            val host = prefs.getString(KEY_LEGACY_HOST, null)
            if (host != null) {
                val legacy = mutableListOf(
                    ServerInfo(
                        name = prefs.getString(KEY_LEGACY_NAME, host) ?: host,
                        host = host,
                        port = prefs.getInt(KEY_LEGACY_PORT, 8765)
                    )
                )
                saveSaved(ctx, legacy)
                return legacy
            }
            return mutableListOf()
        }
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<ServerInfo>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val host = o.optString("host", "")
                if (host.isEmpty()) continue
                list.add(
                    ServerInfo(
                        name = o.optString("name", host).ifEmpty { host },
                        host = host,
                        port = o.optInt("port", 8765)
                    )
                )
            }
            list
        } catch (e: Exception) {
            mutableListOf()
        }
    }

    fun saveSaved(ctx: Context, servers: List<ServerInfo>) {
        val arr = JSONArray()
        for (s in servers) {
            arr.put(
                JSONObject().apply {
                    put("name", s.name)
                    put("host", s.host)
                    put("port", s.port)
                }
            )
        }
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
            .putString(KEY_SAVED, arr.toString())
            .apply()
    }
}