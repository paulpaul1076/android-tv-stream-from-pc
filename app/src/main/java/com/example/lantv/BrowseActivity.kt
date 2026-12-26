package com.example.lantv

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lantv.db.AppDatabase
import com.example.lantv.db.PlaybackProgress
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Grid browser for the PC server's folder tree. */
class BrowseActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_HOST = "host"
        const val EXTRA_PORT = "port"
        const val EXTRA_NAME = "name"
        private const val DEFAULT_PORT = 8765
    }

    private lateinit var baseUrl: String
    private lateinit var host: String
    private lateinit var serverName: String
    private var currentRel = ""

    private lateinit var titleView: TextView
    private lateinit var emptyView: TextView
    private val entries = mutableListOf<MediaEntry>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var adapter: MediaAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_browse)

        val hostExtra = intent.getStringExtra(EXTRA_HOST)
        if (hostExtra == null) { finish(); return }
        host = hostExtra
        val port = intent.getIntExtra(EXTRA_PORT, DEFAULT_PORT)
        baseUrl = "http://$host:$port"
        serverName = intent.getStringExtra(EXTRA_NAME) ?: host

        titleView = findViewById(R.id.title)
        emptyView = findViewById(R.id.empty)
        val list = findViewById<RecyclerView>(R.id.list)
        list.layoutManager = GridLayoutManager(this, 4)
        adapter = MediaAdapter(entries) { entry -> onEntry(entry) }
        list.adapter = adapter

        titleView.text = getString(R.string.browsing, serverName)
        navigateTo("")
    }

    private fun onEntry(entry: MediaEntry) {
        if (entry.isDir) {
            navigateTo(entry.path)
        } else {
            // Stable per-movie identifier: which server + the movie's relative path.
            val movieId = "$host:${entry.path}"
            // DB lookup is async so the UI thread is never blocked.
            scope.launch {
                val positionMs = withContext(Dispatchers.IO) {
                    AppDatabase.get(this@BrowseActivity).playbackProgressDao().getPosition(movieId)
                }
                showPlaybackOptions(entry, movieId, positionMs ?: 0L)
            }
        }
    }

    /** Deletes playback-progress rows for movies that no longer exist on the server:
     *  direct children of the folder just listed that are missing from it, plus rows
     *  whose parent subfolder was deleted. Called after every successful listing, so
     *  cleanup happens as soon as the affected folder is browsed. */
    private fun pruneStaleProgress(rel: String, listed: List<MediaEntry>) {
        val prefix = if (rel.isEmpty()) "$host:" else "$host:$rel/"
        // Range end = prefix with its last char incremented: everything in the
        // half-open range [prefix, prefixEnd) starts with `prefix`.
        val prefixEnd = prefix.dropLast(1) + (prefix.last().code + 1).toChar()
        val currentIds = listed.filter { !it.isDir }.map { "$host:${it.path}" }.toSet()
        val dirNames = listed.filter { it.isDir }
            .map { it.path.removePrefix(rel).trimStart('/') }
            .toSet()
        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val dao = AppDatabase.get(this@BrowseActivity).playbackProgressDao()
                    val stale = dao.getIdsStartingWith(prefix, prefixEnd).filter { id ->
                        val rest = id.removePrefix(prefix)
                        if (rest.contains('/')) {
                            // Row belongs to a subfolder of this one: keep it only if
                            // that subfolder still exists at this level.
                            rest.substringBefore('/') in dirNames
                        } else {
                            id !in currentIds
                        }
                    }
                    stale.forEach { dao.delete(it) }
                }
            } catch (e: Exception) {
                // Cleanup is best-effort; never block browsing on it.
            }
        }
    }

    /** Offers "Continue" (resuming from the saved position) when the movie was
     *  partially watched; otherwise only "Play from beginning". */
    private fun showPlaybackOptions(entry: MediaEntry, movieId: String, savedPositionMs: Long) {
        val options = if (savedPositionMs > 0) {
            arrayOf(getString(R.string.play_continue), getString(R.string.play_from_beginning))
        } else {
            arrayOf(getString(R.string.play_from_beginning))
        }
        AlertDialog.Builder(this)
            .setTitle(entry.name)
            .setItems(options) { _, which ->
                if (savedPositionMs > 0 && which == 0) {
                    launchMovie(entry, movieId, savedPositionMs)
                } else {
                    // "Play from beginning": reset the saved position to 0.
                    scope.launch {
                        withContext(Dispatchers.IO) {
                            AppDatabase.get(this@BrowseActivity).playbackProgressDao()
                                .save(PlaybackProgress(movieId, 0L))
                        }
                    }
                    launchMovie(entry, movieId, 0L)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun launchMovie(entry: MediaEntry, movieId: String, startAtMs: Long) {
        val url = "$baseUrl/media/${encodeRel(entry.path)}"
        startActivity(Intent(this, PlayerActivity::class.java).apply {
            putExtra(PlayerActivity.EXTRA_URL, url)
            putExtra(PlayerActivity.EXTRA_TITLE, entry.name)
            putExtra(PlayerActivity.EXTRA_MOVIE_ID, movieId)
            putExtra(PlayerActivity.EXTRA_START_POSITION_MS, startAtMs)
        })
    }

    private fun navigateTo(rel: String) {
        currentRel = rel
        titleView.text = getString(
            R.string.browsing,
            if (rel.isEmpty()) serverName else "$serverName — $rel"
        )
        scope.launch {
            try {
                val result = withContext(Dispatchers.IO) { ApiClient.browse(baseUrl, rel) }
                entries.clear()
                entries.addAll(result)
                // Drop progress records for movies of this folder that no longer exist.
                pruneStaleProgress(rel, entries)
                adapter.notifyDataSetChanged()
                emptyView.visibility = if (entries.isEmpty()) TextView.VISIBLE else TextView.GONE
                findViewById<RecyclerView>(R.id.list).post {
                    findViewById<RecyclerView>(R.id.list).focusSearch(android.view.View.FOCUS_DOWN)
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@BrowseActivity,
                    getString(R.string.load_error, e.message ?: "unknown error"),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (currentRel.isEmpty()) {
            super.onBackPressed()
        } else {
            navigateTo(currentRel.substringBeforeLast("/", ""))
        }
    }

    override fun onDestroy() {
        scope.coroutineContext[kotlinx.coroutines.Job]?.cancel()
        super.onDestroy()
    }

    // Path segments must use percent-encoding (space -> %20), NOT form encoding.
    // java.net.URLEncoder is for query strings: it maps space to "+", which is a
    // literal character in a URL path and makes the server 404 on files with spaces.
    private fun encodeRel(rel: String): String =
        rel.split("/").filter { it.isNotEmpty() }
            .joinToString("/") { android.net.Uri.encode(it, null) }
}