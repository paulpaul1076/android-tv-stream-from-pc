package com.example.lantv

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/** Landing screen: discovers LAN servers via UDP broadcast and allows manual address entry. */
class ConnectActivity : AppCompatActivity() {

    private val discovered = mutableListOf<ServerInfo>()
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
                is ServerRow.Server -> connect(row.server)
                is ServerRow.LastUsed -> connect(row.server)
                is ServerRow.Manual -> showManualEntry()
            }
        }
        list.adapter = adapter

        Prefs.loadServer(this)?.let { rows.add(ServerRow.LastUsed(it)) }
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
        rows.removeAll { it is ServerRow.Server }
        rows.addAll(discovered.map { ServerRow.Server(it) })
        rows.add(ServerRow.Manual)
        adapter.notifyDataSetChanged()
        statusText.text = when (discovered.size) {
            0 -> getString(R.string.no_servers)
            1 -> getString(R.string.server_found, discovered[0].name, discovered[0].host)
            else -> getString(R.string.n_servers, discovered.size)
        }
    }

    override fun onDestroy() {
        discovery?.stop()
        super.onDestroy()
    }

    private fun connect(server: ServerInfo) {
        Prefs.saveServer(this, server)
        startActivity(Intent(this, BrowseActivity::class.java).apply {
            putExtra(BrowseActivity.EXTRA_HOST, server.host)
            putExtra(BrowseActivity.EXTRA_PORT, server.port)
            putExtra(BrowseActivity.EXTRA_NAME, server.name)
        })
    }

    private fun showManualEntry() {
        val input = EditText(this).apply {
            hint = getString(R.string.enter_server_hint)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            isSingleLine = true
            Prefs.loadServer(this@ConnectActivity)?.let { setText(it.host) }
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.enter_server_title)
            .setView(input)
            .setPositiveButton(R.string.connect) { _, _ ->
                val (host, port) = parseAddress(input.text.toString())
                if (host == null) {
                    statusText.text = getString(R.string.load_error, input.text.toString())
                } else {
                    connect(ServerInfo(name = host, host = host, port = port))
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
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
    class Server(val server: ServerInfo) : ServerRow()
    class LastUsed(val server: ServerInfo) : ServerRow()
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
            is ServerRow.Server -> "${row.server.name} — ${row.server.host}:${row.server.port}"
            is ServerRow.LastUsed -> "⟳ ${row.server.name} (${row.server.host}:${row.server.port})"
            is ServerRow.Manual -> holder.textView.context.getString(R.string.manual_entry)
        }
        holder.textView.setOnClickListener { onClick(row) }
    }

    override fun getItemCount(): Int = rows.size
}