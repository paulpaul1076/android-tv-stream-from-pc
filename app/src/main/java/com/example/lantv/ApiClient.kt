package com.example.lantv

import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.net.URL

/** Tiny blocking HTTP client for the PC server's JSON API. Call from a background thread. */
object ApiClient {
    private const val CONNECT_TIMEOUT_MS = 4000
    private const val READ_TIMEOUT_MS = 8000

    /** Folder listing for the server at [baseUrl]; [relPath] is "/"-joined relative to the served root. */
    @Throws(IOException::class)
    fun browse(baseUrl: String, relPath: String): List<MediaEntry> {
        val encoded = relPath.split("/").filter { it.isNotEmpty() }
            .joinToString("/") { URLEncoder.encode(it, "UTF-8") }
        val json = get(URL("$baseUrl/api/browse?path=$encoded"))
        val out = ArrayList<MediaEntry>()
        val arr = json.optJSONArray("entries") ?: return out
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out.add(
                MediaEntry(
                    path = o.optString("path"),
                    name = o.optString("name"),
                    isDir = o.optBoolean("isDir"),
                    size = o.optLong("size"),
                    isMedia = o.optBoolean("isMedia")
                )
            )
        }
        // Server already sorts; enforce folders-first here too for stable TV focus order.
        out.sortWith(compareByDescending<MediaEntry> { it.isDir }.thenBy { it.name.lowercase() })
        return out
    }

    /** Connectivity/name check; throws IOException when the server is unreachable. */
    @Throws(IOException::class)
    fun ping(baseUrl: String): JSONObject = get(URL("$baseUrl/api/ping"))

    private fun get(url: URL): JSONObject {
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            requestMethod = "GET"
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) throw IOException("HTTP $code: ${conn.responseMessage}")
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            return JSONObject(text)
        } finally {
            conn.disconnect()
        }
    }
}