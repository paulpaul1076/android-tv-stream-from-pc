package com.example.lantv

import android.content.Context

/** Remembers the last connected server so the TV can reconnect quickly. */
object Prefs {
    private const val FILE = "lan_movie_tv"
    private const val KEY_HOST = "host"
    private const val KEY_PORT = "port"
    private const val KEY_NAME = "name"

    fun saveServer(ctx: Context, server: ServerInfo) {
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
            .putString(KEY_HOST, server.host)
            .putInt(KEY_PORT, server.port)
            .putString(KEY_NAME, server.name)
            .apply()
    }

    fun loadServer(ctx: Context): ServerInfo? {
        val p = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        val host = p.getString(KEY_HOST, null) ?: return null
        return ServerInfo(
            name = p.getString(KEY_NAME, host) ?: host,
            host = host,
            port = p.getInt(KEY_PORT, 8765)
        )
    }
}