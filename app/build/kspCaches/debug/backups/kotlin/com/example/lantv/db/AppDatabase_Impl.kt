package com.example.lantv.db

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AppDatabase_Impl : AppDatabase() {
  private val _playbackProgressDao: Lazy<PlaybackProgressDao> = lazy {
    PlaybackProgressDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1, "31b64e0cb0e56b7e5be61f484b16cba2", "3f77c5b761382bd1861a2e02ae07797f") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `playback_progress` (`movie_id` TEXT NOT NULL, `position_ms` INTEGER NOT NULL, PRIMARY KEY(`movie_id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '31b64e0cb0e56b7e5be61f484b16cba2')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `playback_progress`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection): RoomOpenDelegate.ValidationResult {
        val _columnsPlaybackProgress: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsPlaybackProgress.put("movie_id", TableInfo.Column("movie_id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPlaybackProgress.put("position_ms", TableInfo.Column("position_ms", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysPlaybackProgress: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesPlaybackProgress: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoPlaybackProgress: TableInfo = TableInfo("playback_progress", _columnsPlaybackProgress, _foreignKeysPlaybackProgress, _indicesPlaybackProgress)
        val _existingPlaybackProgress: TableInfo = read(connection, "playback_progress")
        if (!_infoPlaybackProgress.equals(_existingPlaybackProgress)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |playback_progress(com.example.lantv.db.PlaybackProgress).
              | Expected:
              |""".trimMargin() + _infoPlaybackProgress + """
              |
              | Found:
              |""".trimMargin() + _existingPlaybackProgress)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "playback_progress")
  }

  public override fun clearAllTables() {
    super.performClear(false, "playback_progress")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(PlaybackProgressDao::class, PlaybackProgressDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>): List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun playbackProgressDao(): PlaybackProgressDao = _playbackProgressDao.value
}
