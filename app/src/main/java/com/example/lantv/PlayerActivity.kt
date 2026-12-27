package com.example.lantv

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.lantv.db.AppDatabase
import com.example.lantv.db.PlaybackProgress
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Streams and plays a movie from the PC server using Media3 ExoPlayer. */
class PlayerActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_URL = "url"
        const val EXTRA_TITLE = "title"
        const val EXTRA_MOVIE_ID = "movie_id"
        const val EXTRA_START_POSITION_MS = "start_position_ms"
        private const val SAVE_INTERVAL_MS = 1000L
    }

    private var player: ExoPlayer? = null
    private var movieId: String? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val saveHandler = Handler(Looper.getMainLooper())

    /** Fires every second during playback and writes the current position to the
     *  DB. Started/stopped via [onIsPlayingChanged] and [onPause]; the runnable
     *  reposts itself only while it is scheduled. */
    private val saveTick = object : Runnable {
        override fun run() {
            val p = player
            val id = movieId
            if (p != null && id != null && p.isPlaying) {
                val pos = p.currentPosition
                scope.launch {
                    withContext(Dispatchers.IO) {
                        AppDatabase.get(this@PlayerActivity).playbackProgressDao()
                            .save(PlaybackProgress(id, pos))
                    }
                }
            }
            saveHandler.postDelayed(this, SAVE_INTERVAL_MS)
        }
    }

    /** Schedules the save tick unless it is already scheduled (no duplicates). */
    private fun startSaveTick() {
        if (!saveHandler.hasCallbacks(saveTick)) {
            saveHandler.postDelayed(saveTick, SAVE_INTERVAL_MS)
        }
    }

    private fun stopSaveTick() {
        saveHandler.removeCallbacks(saveTick)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val url = intent.getStringExtra(EXTRA_URL)
        if (url == null) { finish(); return }
        val title = intent.getStringExtra(EXTRA_TITLE) ?: getString(R.string.app_name)
        movieId = intent.getStringExtra(EXTRA_MOVIE_ID)
        val startPositionMs = intent.getLongExtra(EXTRA_START_POSITION_MS, 0L)
        setTitle(title)

        val exo = ExoPlayer.Builder(this).build()
        player = exo
        findViewById<PlayerView>(R.id.player_view).apply {
            setPlayer(exo)
            useController = true
        }
        exo.addListener(object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                Toast.makeText(
                    this@PlayerActivity,
                    getString(R.string.playback_error, error.errorCodeName),
                    Toast.LENGTH_LONG
                ).show()
            }

            override fun onPlaybackStateChanged(@Player.State playbackState: Int) {
                // Playback completed successfully: reset the saved position to 0.
                if (playbackState == Player.STATE_ENDED) {
                    savePosition(0L)
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                // Run the 1-second position-saving timer only while actually
                // playing; stop it on pause, buffering end, or completion.
                if (isPlaying) startSaveTick() else stopSaveTick()
            }
        })
        exo.setMediaItem(MediaItem.fromUri(url))
        exo.prepare()
        exo.playWhenReady = true
        if (startPositionMs > 0) exo.seekTo(startPositionMs)
        // The save tick is started by onIsPlayingChanged once playback begins.
    }

    private fun savePosition(positionMs: Long) {
        val id = movieId ?: return
        scope.launch {
            withContext(Dispatchers.IO) {
                AppDatabase.get(this@PlayerActivity).playbackProgressDao()
                    .save(PlaybackProgress(id, positionMs))
            }
        }
    }

    override fun onPause() {
        // Pause whenever the activity loses foreground focus, whatever caused it.
        // ExoPlayer is NOT released here: it stays prepared and the user must
        // press Play to resume. The position is persisted so progress survives.
        // STATE_ENDED is special: currentPosition equals the duration there, and
        // the completed state means position 0 (same as the playback listener).
        val p = player
        if (p != null) {
            savePosition(if (p.playbackState == Player.STATE_ENDED) 0L else p.currentPosition)
            p.pause()
        }
        stopSaveTick()
        super.onPause()
    }

    override fun onDestroy() {
        stopSaveTick()
        player?.release()
        player = null
        super.onDestroy()
    }
}