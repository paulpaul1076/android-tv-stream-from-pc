package com.example.lantv;

/**
 * Persists the user's list of saved servers (each with an optional alias).
 */
@kotlin.Metadata(mv = {2, 5, 0}, k = 1, xi = 48, d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010 \n\u0000\b\u00c6\u0002\u0018\u00002\u00020\u0001B\t\b\u0002\u00a2\u0006\u0004\b\u0002\u0010\u0003J\u0014\u0010\n\u001a\b\u0012\u0004\u0012\u00020\f0\u000b2\u0006\u0010\r\u001a\u00020\u000eJ\u001c\u0010\u000f\u001a\u00020\u00102\u0006\u0010\r\u001a\u00020\u000e2\f\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\f0\u0012R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0005X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0005X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0005X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0005X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0013"}, d2 = {"Lcom/example/lantv/Prefs;", "", "<init>", "()V", "FILE", "", "KEY_SAVED", "KEY_LEGACY_HOST", "KEY_LEGACY_PORT", "KEY_LEGACY_NAME", "loadSaved", "", "Lcom/example/lantv/ServerInfo;", "ctx", "Landroid/content/Context;", "saveSaved", "", "servers", "", "lan-movie-tv:app_debug"})
public final class Prefs {
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String FILE = "lan_movie_tv";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_SAVED = "saved_servers";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_LEGACY_HOST = "host";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_LEGACY_PORT = "port";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_LEGACY_NAME = "name";
    @org.jetbrains.annotations.NotNull()
    public static final com.example.lantv.Prefs INSTANCE = null;
    
    private Prefs() {
        super();
    }
    
    /**
     * All servers the user has ever connected to, most recent first.
     */
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.example.lantv.ServerInfo> loadSaved(@org.jetbrains.annotations.NotNull()
    android.content.Context ctx) {
        return null;
    }
    
    public final void saveSaved(@org.jetbrains.annotations.NotNull()
    android.content.Context ctx, @org.jetbrains.annotations.NotNull()
    java.util.List<com.example.lantv.ServerInfo> servers) {
    }
}