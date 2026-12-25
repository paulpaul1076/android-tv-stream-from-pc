package com.example.lantv

import android.annotation.SuppressLint
import android.content.Context
import android.net.wifi.WifiManager
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.json.JSONObject
import kotlin.coroutines.coroutineContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

/**
 * Sends periodic UDP broadcast "DISCOVER" probes on :39391 and reports JSON replies
 * from any LAN Movie Server on the local network.
 */
class DiscoveryHelper(private val appContext: Context) {

    companion object {
        const val PORT = 39391
        private const val TAG = "DiscoveryHelper"
        private const val MAGIC = "DISCOVER"
        private const val PROBE_INTERVAL_MS = 3000L
    }

    @SuppressLint("WrongConstant")
    private val wifiLock: WifiManager.WifiLock? = run {
        val wm = appContext.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        wm?.createWifiLock(WifiManager.WIFI_MODE_FULL, "lan-movie-discovery")
    }

    @Volatile
    private var running = false
    private var scope: CoroutineScope? = null

    fun start(onFound: (ServerInfo) -> Unit) {
        if (running) return
        running = true
        val s = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope = s
        s.launch { sendLoop() }
        s.launch { receiveLoop(onFound) }
    }

    fun stop() {
        running = false
        scope?.cancel()
        scope = null
        wifiLock?.let { if (it.isHeld) it.release() }
    }

    private suspend fun sendLoop() {
        val data = MAGIC.toByteArray()
        val broadcastAddr = InetAddress.getByName("255.255.255.255")
        while (coroutineContext.isActive) {
            try {
                DatagramSocket().use { sock ->
                    sock.broadcast = true
                    sock.send(DatagramPacket(data, data.size, broadcastAddr, PORT))
                }
            } catch (e: Exception) {
                Log.w(TAG, "broadcast send failed", e)
                delay(1000)
            }
            delay(PROBE_INTERVAL_MS)
        }
    }

    private suspend fun receiveLoop(onFound: (ServerInfo) -> Unit) {
        wifiLock?.let { if (!it.isHeld) it.acquire() }
        val sock = DatagramSocket()
        sock.soTimeout = 1000
        try {
            while (coroutineContext.isActive) {
                try {
                    val buf = ByteArray(2048)
                    val packet = DatagramPacket(buf, buf.size)
                    sock.receive(packet)
                    val text = String(packet.data, packet.offset, packet.length, Charsets.UTF_8)
                    val obj = JSONObject(text)
                    if (obj.optString("type") == "lan-movie-server") {
                        val server = ServerInfo(
                            name = obj.optString("name", "Unknown server"),
                            host = obj.getString("host"),
                            port = obj.getInt("port")
                        )
                        onFound(server)
                    }
                } catch (_: Exception) {
                    // receive timeout or malformed packet — keep listening
                }
            }
        } finally {
            sock.close()
        }
    }
}