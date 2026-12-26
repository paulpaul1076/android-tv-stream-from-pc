package com.example.lantv.db;

/**
 * Playback progress for one movie. [movieId] is the primary key, so there can
 * never be duplicate rows for the same movie — saves just replace the row.
 */
@kotlin.Metadata(mv = {2, 5, 0}, k = 1, xi = 48, d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\t\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0087\b\u0018\u00002\u00020\u0001B\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\u0004\b\u0006\u0010\u0007J\t\u0010\r\u001a\u00020\u0003H\u00c6\u0003J\t\u0010\u000e\u001a\u00020\u0005H\u00c6\u0003J\u001d\u0010\u000f\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0005H\u00c6\u0001J\u0014\u0010\u0010\u001a\u00020\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u0001H\u00d6\u0083\u0004J\n\u0010\u0013\u001a\u00020\u0014H\u00d6\u0081\u0004J\n\u0010\u0015\u001a\u00020\u0003H\u00d6\u0081\u0004R\u001b\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004\u0092\u0002\u0002\b\n\u00a2\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\f\u00ca\u0001\f\b\u0017\u0012\b\b\u0018\u0012\u0004\b\b(\u0019\u00a8\u0006\u0016"}, d2 = {"Lcom/example/lantv/db/PlaybackProgress;", "", "movieId", "", "positionMs", "", "<init>", "(Ljava/lang/String;J)V", "getMovieId", "()Ljava/lang/String;", "Landroidx/room/PrimaryKey;", "getPositionMs", "()J", "component1", "component2", "copy", "equals", "", "other", "hashCode", "", "toString", "lan-movie-tv:app_debug", "Landroidx/room/Entity;", "tableName", "playback_progress"})
@androidx.room.Entity(tableName = "playback_progress")
public final class PlaybackProgress {
    @androidx.room.PrimaryKey()
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String movieId = null;
    private final long positionMs = 0L;
    
    public PlaybackProgress(@org.jetbrains.annotations.NotNull()
    java.lang.String movieId, long positionMs) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getMovieId() {
        return null;
    }
    
    public final long getPositionMs() {
        return 0L;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String component1() {
        return null;
    }
    
    public final long component2() {
        return 0L;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.example.lantv.db.PlaybackProgress copy(@org.jetbrains.annotations.NotNull()
    java.lang.String movieId, long positionMs) {
        return null;
    }
    
    /**
     * Playback progress for one movie. [movieId] is the primary key, so there can
     * never be duplicate rows for the same movie — saves just replace the row.
     */
    @java.lang.Override()
    public boolean equals(@org.jetbrains.annotations.Nullable()
    java.lang.Object other) {
        return false;
    }
    
    /**
     * Playback progress for one movie. [movieId] is the primary key, so there can
     * never be duplicate rows for the same movie — saves just replace the row.
     */
    @java.lang.Override()
    public int hashCode() {
        return 0;
    }
    
    /**
     * Playback progress for one movie. [movieId] is the primary key, so there can
     * never be duplicate rows for the same movie — saves just replace the row.
     */
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public java.lang.String toString() {
        return null;
    }
}