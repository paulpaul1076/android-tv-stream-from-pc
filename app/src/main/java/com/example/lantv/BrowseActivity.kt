package com.example.lantv

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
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

        val host = intent.getStringExtra(EXTRA_HOST)
        if (host == null) { finish(); return }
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
            val url = "$baseUrl/media/${encodeRel(entry.path)}"
            startActivity(Intent(this, PlayerActivity::class.java).apply {
                putExtra(PlayerActivity.EXTRA_URL, url)
                putExtra(PlayerActivity.EXTRA_TITLE, entry.name)
            })
        }
    }

    private fun navigateTo(rel: String) {
        currentRel = rel
        titleView.text = getString(
            R.string.browsing,
            "$serverName — ${if (rel.isEmpty()) getString(R.string.root) else rel}"
        )
        scope.launch {
            try {
                val result = withContext(Dispatchers.IO) { ApiClient.browse(baseUrl, rel) }
                entries.clear()
                entries.addAll(result)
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