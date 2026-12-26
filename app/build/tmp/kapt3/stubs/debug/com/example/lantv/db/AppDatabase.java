package com.example.lantv.db;

@kotlin.Metadata(mv = {2, 5, 0}, k = 1, xi = 48, d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\'\u0018\u0000 \u00062\u00020\u0001:\u0001\u0006B\u0007\u00a2\u0006\u0004\b\u0002\u0010\u0003J\b\u0010\u0004\u001a\u00020\u0005H&\u00ca\u0001$\b\b\u0012\f\b\t\u0012\b\b\fJ\u0004\b\t0\n\u0012\b\b\u000b\u0012\u0004\b\u0003\u0010\u0002\u0012\b\b\f\u0012\u0004\b\u0007\u0010\u0000\u00a8\u0006\u0007"}, d2 = {"Lcom/example/lantv/db/AppDatabase;", "Landroidx/room/RoomDatabase;", "<init>", "()V", "playbackProgressDao", "Lcom/example/lantv/db/PlaybackProgressDao;", "Companion", "lan-movie-tv:app_debug", "Landroidx/room/Database;", "entities", "Lcom/example/lantv/db/PlaybackProgress;", "version", "exportSchema"})
@androidx.room.Database(entities = {com.example.lantv.db.PlaybackProgress.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends androidx.room.RoomDatabase {
    @kotlin.jvm.Volatile()
    @org.jetbrains.annotations.Nullable()
    private static volatile com.example.lantv.db.AppDatabase instance;
    @org.jetbrains.annotations.NotNull()
    public static final com.example.lantv.db.AppDatabase.Companion Companion = null;
    
    public AppDatabase() {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public abstract com.example.lantv.db.PlaybackProgressDao playbackProgressDao();
    
    @kotlin.Metadata(mv = {2, 5, 0}, k = 1, xi = 48, d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002\u00a2\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\u0006\u001a\u00020\u00052\u0006\u0010\u0007\u001a\u00020\bR\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006\t"}, d2 = {"Lcom/example/lantv/db/AppDatabase$Companion;", "", "<init>", "()V", "instance", "Lcom/example/lantv/db/AppDatabase;", "get", "context", "Landroid/content/Context;", "lan-movie-tv:app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.example.lantv.db.AppDatabase get(@org.jetbrains.annotations.NotNull()
        android.content.Context context) {
            return null;
        }
    }
}