package com.example.lantv

/** A discovered (or manually entered) PC server. */
data class ServerInfo(
    val name: String,
    val host: String,
    val port: Int
) {
    val baseUrl: String get() = "http://$host:$port"
    override fun toString(): String = "$name ($host:$port)"
}

/** One row in the browse grid: a folder or a media file. */
data class MediaEntry(
    val path: String,
    val name: String,
    val isDir: Boolean,
    val size: Long,
    val isMedia: Boolean
)