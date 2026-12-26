package com.example.lantv.db;

@kotlin.Metadata(mv = {2, 5, 0}, k = 1, xi = 48, d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\bg\u0018\u00002\u00020\u0001J&\u0010\u0002\u001a\u0004\u0018\u00010\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\u00a7@b\f\b\u0007\u0012\b\b\b\u0012\u0004\b\b(\t\u00a2\u0006\u0002\u0010\u0006J$\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\rH\u00a7@b\f\b\u000f\u0012\b\b\u0010\u0012\u0004\b\u0003\u0010\u0002\u00a2\u0006\u0002\u0010\u000e\u00ca\u0001\u0002\b\u0012\u00a8\u0006\u0011\u00c0\u0006\u0003"}, d2 = {"Lcom/example/lantv/db/PlaybackProgressDao;", "", "getPosition", "", "movieId", "", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "Landroidx/room/Query;", "value", "SELECT position_ms FROM playback_progress WHERE movie_id = :movieId", "save", "", "progress", "Lcom/example/lantv/db/PlaybackProgress;", "(Lcom/example/lantv/db/PlaybackProgress;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "Landroidx/room/Insert;", "onConflict", "lan-movie-tv:app_debug", "Landroidx/room/Dao;"})
@androidx.room.Dao()
public abstract interface PlaybackProgressDao {
    
    @androidx.room.Query(value = "SELECT position_ms FROM playback_progress WHERE movie_id = :movieId")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getPosition(@org.jetbrains.annotations.NotNull()
    java.lang.String movieId, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Long> $completion);
    
    @androidx.room.Insert(onConflict = 1)
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object save(@org.jetbrains.annotations.NotNull()
    com.example.lantv.db.PlaybackProgress progress, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
}