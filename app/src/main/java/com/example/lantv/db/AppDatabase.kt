package com.example.lantv.db

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

/** Playback progress for one movie. [movieId] is the primary key, so there can
 *  never be duplicate rows for the same movie — saves just replace the row. */
@Entity(tableName = "playback_progress")
data class PlaybackProgress(
    @ColumnInfo(name = "movie_id") @PrimaryKey val movieId: String,
    @ColumnInfo(name = "position_ms") val positionMs: Long
)

@Dao
interface PlaybackProgressDao {
    @Query("SELECT position_ms FROM playback_progress WHERE movie_id = :movieId")
    suspend fun getPosition(movieId: String): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(progress: PlaybackProgress)

    @Query("DELETE FROM playback_progress WHERE movie_id = :movieId")
    suspend fun delete(movieId: String)

    /** Batch delete used by the library cleanup; kept in chunks by the caller
     *  to stay under SQLite's host-parameter limit. */
    @Query("DELETE FROM playback_progress WHERE movie_id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)

    /** All movie_ids in the half-open range [prefix, prefixEnd) — i.e. everything
     *  starting with [prefix]. Range scan avoids LIKE-wildcard escaping issues. */
    @Query("SELECT movie_id FROM playback_progress WHERE movie_id >= :prefix AND movie_id < :prefixEnd")
    suspend fun getIdsStartingWith(prefix: String, prefixEnd: String): List<String>
}

@Database(entities = [PlaybackProgress::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playbackProgressDao(): PlaybackProgressDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "playback.db"
            ).build().also { instance = it }
        }
    }
}