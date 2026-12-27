package com.example.lantv.db

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.appendPlaceholders
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlin.text.StringBuilder

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class PlaybackProgressDao_Impl(
  __db: RoomDatabase,
) : PlaybackProgressDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfPlaybackProgress: EntityInsertAdapter<PlaybackProgress>
  init {
    this.__db = __db
    this.__insertAdapterOfPlaybackProgress = object : EntityInsertAdapter<PlaybackProgress>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `playback_progress` (`movie_id`,`position_ms`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: PlaybackProgress) {
        statement.bindText(1, entity.movieId)
        statement.bindLong(2, entity.positionMs)
      }
    }
  }

  public override suspend fun save(progress: PlaybackProgress): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfPlaybackProgress.insert(_connection, progress)
  }

  public override suspend fun getPosition(movieId: String): Long? {
    val _sql: String = "SELECT position_ms FROM playback_progress WHERE movie_id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, movieId)
        val _result: Long?
        if (_stmt.step()) {
          if (_stmt.isNull(0)) {
            _result = null
          } else {
            _result = _stmt.getLong(0)
          }
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getIdsStartingWith(prefix: String, prefixEnd: String): List<String> {
    val _sql: String = "SELECT movie_id FROM playback_progress WHERE movie_id >= ? AND movie_id < ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, prefix)
        _argIndex = 2
        _stmt.bindText(_argIndex, prefixEnd)
        val _result: MutableList<String> = mutableListOf()
        while (_stmt.step()) {
          val _item: String
          _item = _stmt.getText(0)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun delete(movieId: String) {
    val _sql: String = "DELETE FROM playback_progress WHERE movie_id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, movieId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteByIds(ids: List<String>) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("DELETE FROM playback_progress WHERE movie_id IN (")
    val _inputSize: Int = ids.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        for (_item: String in ids) {
          _stmt.bindText(_argIndex, _item)
          _argIndex++
        }
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
