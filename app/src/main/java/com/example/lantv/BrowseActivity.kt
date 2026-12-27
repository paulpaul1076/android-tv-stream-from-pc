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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Grid browser for the PC server's folder tree. */
class BrowseActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_HOST = "host"
        const val EXTRA_PORT = "port"
        const val EXTRA_NAME = "name"
        private const val DEFAULT_PORT = 8765
        private const val CLEANUP_MAX_ATTEMPTS = 3
        private const val CLEANUP_RETRY_DELAY_MS = 500L
        private const val REFRESH_INTERVAL_MS = 10_000L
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
    private var refreshJob: Job? = null
    private var cleanupRunning = false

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

    /** Recursively enumerates every file under the server's library root and
     *  deletes DB rows for movies that no longer exist — including movies inside
     *  existing subfolders and rows whose whole folder was deleted.
     *
     *  All-or-nothing: nothing is deleted unless the *entire* scan succeeds (any
     *  unreadable folder aborts the attempt). Failed attempts are retried up to
     *  [CLEANUP_MAX_ATTEMPTS] times with a short delay; if all attempts fail,
     *  cleanup is silently abandoned.
     *
     *  [cleanupRunning] guarantees only one scan/cleanup happens at a time —
     *  including the one triggered by the initial root listing on connection. */
    private suspend fun runLibraryCleanup() {
        if (cleanupRunning) return
        cleanupRunning = true
        try {
            for (attempt in 1..CLEANUP_MAX_ATTEMPTS) {
                try {
                    val existingIds = withContext(Dispatchers.IO) { scanLibraryMovieIds() }
                    withContext(Dispatchers.IO) { deleteStaleProgress(existingIds) }
                    return // success — cleanup done
                } catch (e: CancellationException) {
                    throw e // activity destroyed — don't retry
                } catch (e: Exception) {
                    if (attempt == CLEANUP_MAX_ATTEMPTS) return // abandon silently
                    delay(CLEANUP_RETRY_DELAY_MS)
                }
            }
        } finally {
            cleanupRunning = false
        }
    }

    /** Fires on every resume of this activity: refreshes immediately, then repeats
     *  the full scan + cleanup + directory refresh every [REFRESH_INTERVAL_MS].
     *  Cycles are paced from their own start time; if a cycle overruns the
     *  interval, missed ticks are skipped (next cycle starts immediately) and
     *  scans can never overlap. Cancelled in onPause so nothing runs while
     *  PlayerActivity is foreground. */
    private fun startPeriodicRefresh() {
        if (refreshJob?.isActive == true) return
        refreshJob = scope.launch {
            while (isActive) {
                val cycleStart = System.nanoTime()
                runLibraryCleanup()
                refreshCurrentDirectory()
                val elapsedMs = (System.nanoTime() - cycleStart) / 1_000_000
                val remainingMs = REFRESH_INTERVAL_MS - elapsedMs
                if (remainingMs > 0) delay(remainingMs)
            }
        }
    }

    /** Re-fetches the folder currently on screen and swaps the grid contents,
     *  preserving the user's scroll/focus position. Suspends the caller, so it
     *  is cancelled together with the periodic loop in onPause. Fetch errors are
     *  ignored — the next cycle retries (and cleanup stays all-or-nothing).
     *  The response is discarded if the user navigated elsewhere meanwhile. */
    private suspend fun refreshCurrentDirectory() {
        val list = findViewById<RecyclerView>(R.id.list)
        val focusedPos = list.focusedPosition()
        val rel = currentRel // captured before the request; re-checked after
        val result = try {
            withContext(Dispatchers.IO) { ApiClient.browse(baseUrl, rel) }
        } catch (e: CancellationException) {
            throw e // cancellation must propagate, not be swallowed
        } catch (e: Exception) {
            return // keep showing the stale listing until the next cycle
        }
        if (rel != currentRel) return // navigated away while fetching — drop it
        entries.clear()
        entries.addAll(result)
        adapter.notifyDataSetChanged()
        emptyView.visibility = if (entries.isEmpty()) TextView.VISIBLE else TextView.GONE
        list.post { list.restoreFocus(focusedPos) }
    }

    /** BFS over the server's folder tree via the browse API. Throws on the first
     *  folder that cannot be listed, which aborts the whole cleanup attempt.
     *  Checks for cancellation between directory requests so a cancelled scan
     *  stops immediately instead of walking the remaining folders. */
    private suspend fun scanLibraryMovieIds(): Set<String> {
        val ids = mutableSetOf<String>()
        val pending = ArrayDeque<String>()
        pending.addLast("")
        while (pending.isNotEmpty()) {
            currentCoroutineContext().ensureActive()
            val rel = pending.removeFirst()
            for (entry in ApiClient.browse(baseUrl, rel)) {
                if (entry.isDir) pending.addLast(entry.path)
                else ids.add("$host:${entry.path}")
            }
        }
        return ids
    }

    /** Deletes every row for this host whose movie_id is not in [existingIds]. */
    private suspend fun deleteStaleProgress(existingIds: Set<String>) {
        val dao = AppDatabase.get(this@BrowseActivity).playbackProgressDao()
        val prefix = "$host:"
        // Range end = prefix with its last char incremented: the half-open range
        // [prefix, prefixEnd) covers exactly the IDs that start with `prefix`.
        val prefixEnd = prefix.dropLast(1) + (prefix.last().code + 1).toChar()
        val stale = dao.getIdsStartingWith(prefix, prefixEnd).filter { it !in existingIds }
        // Chunked to stay under SQLite's host-parameter limit (~999).
        stale.chunked(400).forEach { dao.deleteByIds(it) }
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
                // Library root browsed: drop records for movies that no longer exist.
                // runLibraryCleanup's overlap guard keeps this from duplicating the
                // periodic loop's first cycle.
                if (rel.isEmpty()) runLibraryCleanup()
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

    /** Adapter position of the currently focused grid item, or -1. Used to keep
     *  the user's place while periodic refreshes swap the listing underneath. */
    private fun RecyclerView.focusedPosition(): Int {
        for (i in 0 until childCount) {
            if (getChildAt(i).isFocused) return getChildAdapterPosition(getChildAt(i))
        }
        return -1
    }

    /** Re-focuses the grid item at [pos] after a refresh; if that item no longer
     *  exists, falls back to whatever focus the layout picks naturally. */
    private fun RecyclerView.restoreFocus(pos: Int) {
        if (pos < 0 || adapter == null || pos >= adapter!!.itemCount) return
        post {
            findViewHolderForAdapterPosition(pos)?.itemView?.requestFocus()
        }
    }

    override fun onResume() {
        super.onResume()
        startPeriodicRefresh()
    }

    override fun onPause() {
        refreshJob?.cancel()
        refreshJob = null
        super.onPause()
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