package com.example.lantv

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/** Landing screen: manages saved servers (with aliases), discovers LAN servers via UDP, and allows manual entry. */
class ConnectActivity : AppCompatActivity() {

    private val discovered = mutableListOf<ServerInfo>()
    private val saved = mutableListOf<ServerInfo>()
    private val rows = mutableListOf<ServerRow>()
    private lateinit var statusText: TextView
    private lateinit var adapter: ServerAdapter
    private var discovery: DiscoveryHelper? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_connect)
        statusText = findViewById(R.id.status)
        val list = findViewById<RecyclerView>(R.id.list)
        list.layoutManager = LinearLayoutManager(this)

        adapter = ServerAdapter(rows) { row ->
            when (row) {
                is ServerRow.Saved -> showSavedOptions(row.server)
                is ServerRow.Discovered -> connect(row.server)
                is ServerRow.Manual -> showAddServerDialog()
            }
        }
        list.adapter = adapter

        saved.addAll(Prefs.loadSaved(this))
        rebuild()

        val helper = DiscoveryHelper(applicationContext)
        discovery = helper
        helper.start { server ->
            // Discovery callbacks arrive on Dispatchers.IO — hop to the main thread.
            runOnUiThread {
                if (discovered.none { it.host == server.host && it.port == server.port }) {
                    discovered.add(server)
                    rebuild()
                }
            }
        }
    }

    private fun rebuild() {
        rows.removeAll { it is ServerRow.Saved || it is ServerRow.Discovered }
        // The manual entry row is permanent — make sure it exists exactly once, last.
        if (rows.none { it is ServerRow.Manual }) rows.add(ServerRow.Manual)
        // Saved servers come first (most recent first), then freshly discovered ones
        // that are not already saved, then the manual entry row.
        val insertAt = rows.indexOfFirst { it is ServerRow.Manual }
        val newRows = saved.map<ServerInfo, ServerRow> { ServerRow.Saved(it) } +
            discovered.filter { d -> saved.none { it.host == d.host } }
                .map<ServerInfo, ServerRow> { ServerRow.Discovered(it) }
        rows.addAll(insertAt, newRows)
        adapter.notifyDataSetChanged()
        statusText.text = when (discovered.size) {
            0 -> ""
            1 -> getString(R.string.server_found, discovered[0].name, discovered[0].host)
            else -> getString(R.string.n_servers, discovered.size)
        }
    }

    override fun onDestroy() {
        discovery?.stop()
        super.onDestroy()
    }

    /** Options for a saved server: open it or remove it from the list. */
    private fun showSavedOptions(server: ServerInfo) {
        val options = arrayOf(getString(R.string.open), getString(R.string.remove))
        AlertDialog.Builder(this)
            .setTitle(server.name)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> connect(server)
                    1 -> confirmRemove(server)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun confirmRemove(server: ServerInfo) {
        AlertDialog.Builder(this)
            .setMessage(R.string.confirm_remove)
            .setPositiveButton(R.string.yes) { _, _ -> removeSaved(server) }
            .setNegativeButton(R.string.no, null)
            .show()
    }

    private fun removeSaved(server: ServerInfo) {
        saved.removeAll { it.host == server.host }
        Prefs.saveSaved(this, saved)
        rebuild()
        Toast.makeText(this, getString(R.string.server_removed, server.name), Toast.LENGTH_SHORT).show()
    }

    private fun connect(server: ServerInfo) {
        rememberServer(server)
        startActivity(Intent(this, BrowseActivity::class.java).apply {
            putExtra(BrowseActivity.EXTRA_HOST, server.host)
            putExtra(BrowseActivity.EXTRA_PORT, server.port)
            putExtra(BrowseActivity.EXTRA_NAME, server.name)
        })
    }

    /** Adds the server to the saved list (or moves it to the top if already there) and persists it. */
    private fun rememberServer(server: ServerInfo) {
        val index = saved.indexOfFirst { it.host == server.host }
        if (index >= 0) {
            // Already saved: keep the user's alias (if any) and refresh the port.
            val old = saved.removeAt(index)
            val name = if (old.name != old.host) old.name else server.name
            saved.add(0, ServerInfo(name = name, host = server.host, port = server.port))
        } else {
            saved.add(0, server)
        }
        Prefs.saveSaved(this, saved)
        rebuild()
    }

    /** Two-field dialog: address + optional alias. Wrapped in a ScrollView and resizes
     *  above the soft keyboard instead of being overlapped by it. */
    private fun showAddServerDialog() {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_add_server, null)
        val hostField = view.findViewById<EditText>(R.id.field_host)
        val aliasField = view.findViewById<EditText>(R.id.field_alias)
        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.enter_server_title)
            .setView(view)
            .setPositiveButton(R.string.connect) { _, _ ->
                val (host, port) = parseAddress(hostField.text.toString())
                if (host == null) {
                    statusText.text = getString(R.string.load_error, hostField.text.toString())
                } else {
                    val alias = aliasField.text.toString().trim().ifEmpty { host }
                    connect(ServerInfo(name = alias, host = host, port = port))
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .create()
        dialog.show()
        // Push the dialog up when the soft keyboard appears instead of hiding behind it.
        dialog.window?.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
                WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
        )
        hostField.requestFocus()
    }

    /** Accepts "1.2.3.4", "1.2.3.4:8765", "http://1.2.3.4:8765/". Returns (host, port) or (null, 8765). */
    private fun parseAddress(text: String): Pair<String?, Int> {
        val t = text.trim().removePrefix("https://").removePrefix("http://").trimEnd('/')
        if (t.isEmpty()) return null to 8765
        val host = t.substringBefore(":")
        val portText = t.substringAfter(":", "")
        if (host.isEmpty()) return null to 8765
        val port = if (portText.isEmpty()) 8765 else portText.toIntOrNull() ?: return null to 8765
        if (port !in 1..65535) return null to 8765
        return host to port
    }
}

/** One row on the connect screen. */
sealed class ServerRow {
    class Saved(val server: ServerInfo) : ServerRow()
    class Discovered(val server: ServerInfo) : ServerRow()
    object Manual : ServerRow()
}

/** Simple focusable list adapter for [ServerRow]s. */
class ServerAdapter(
    private val rows: List<ServerRow>,
    private val onClick: (ServerRow) -> Unit
) : RecyclerView.Adapter<ServerAdapter.VH>() {

    class VH(val textView: TextView) : RecyclerView.ViewHolder(textView)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_server, parent, false) as TextView
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val row = rows[position]
        holder.textView.text = when (row) {
            // Saved rows show only the alias — the user asked for aliases, not IPs.
            is ServerRow.Saved -> row.server.name
            is ServerRow.Discovered -> "${row.server.name} — ${row.server.host}:${row.server.port}"
            is ServerRow.Manual -> holder.textView.context.getString(R.string.manual_entry)
        }
        holder.textView.setOnClickListener { onClick(row) }
    }

    override fun getItemCount(): Int = rows.size
}