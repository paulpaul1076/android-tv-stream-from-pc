package com.example.lantv;

/**
 * Grid browser for the PC server's folder tree.
 */
@kotlin.Metadata(mv = {2, 5, 0}, k = 1, xi = 48, d1 = {"\u0000H\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\t\n\u0002\b\t\u0018\u0000 $2\u00020\u0001:\u0001$B\u0007\u00a2\u0006\u0004\b\u0002\u0010\u0003J\u0012\u0010\u0013\u001a\u00020\u00142\b\u0010\u0015\u001a\u0004\u0018\u00010\u0016H\u0014J\u0010\u0010\u0017\u001a\u00020\u00142\u0006\u0010\u0018\u001a\u00020\u000eH\u0002J \u0010\u0019\u001a\u00020\u00142\u0006\u0010\u0018\u001a\u00020\u000e2\u0006\u0010\u001a\u001a\u00020\u00052\u0006\u0010\u001b\u001a\u00020\u001cH\u0002J \u0010\u001d\u001a\u00020\u00142\u0006\u0010\u0018\u001a\u00020\u000e2\u0006\u0010\u001a\u001a\u00020\u00052\u0006\u0010\u001e\u001a\u00020\u001cH\u0002J\u0010\u0010\u001f\u001a\u00020\u00142\u0006\u0010 \u001a\u00020\u0005H\u0002J\b\u0010!\u001a\u00020\u0014H\u0016J\b\u0010\"\u001a\u00020\u0014H\u0014J\u0010\u0010#\u001a\u00020\u00052\u0006\u0010 \u001a\u00020\u0005H\u0002R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0005X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0005X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0005X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\nX\u0082.\u00a2\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u000e0\rX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082.\u00a2\u0006\u0002\n\u0000\u00a8\u0006%"}, d2 = {"Lcom/example/lantv/BrowseActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "<init>", "()V", "baseUrl", "", "host", "serverName", "currentRel", "titleView", "Landroid/widget/TextView;", "emptyView", "entries", "", "Lcom/example/lantv/MediaEntry;", "scope", "Lkotlinx/coroutines/CoroutineScope;", "adapter", "Lcom/example/lantv/MediaAdapter;", "onCreate", "", "savedInstanceState", "Landroid/os/Bundle;", "onEntry", "entry", "showPlaybackOptions", "movieId", "savedPositionMs", "", "launchMovie", "startAtMs", "navigateTo", "rel", "onBackPressed", "onDestroy", "encodeRel", "Companion", "lan-movie-tv:app_debug"})
public final class BrowseActivity extends androidx.appcompat.app.AppCompatActivity {
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String EXTRA_HOST = "host";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String EXTRA_PORT = "port";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String EXTRA_NAME = "name";
    private static final int DEFAULT_PORT = 8765;
    private java.lang.String baseUrl;
    private java.lang.String host;
    private java.lang.String serverName;
    @org.jetbrains.annotations.NotNull()
    private java.lang.String currentRel = "";
    private android.widget.TextView titleView;
    private android.widget.TextView emptyView;
    @org.jetbrains.annotations.NotNull()
    private final java.util.List<com.example.lantv.MediaEntry> entries = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.CoroutineScope scope = null;
    private com.example.lantv.MediaAdapter adapter;
    @org.jetbrains.annotations.NotNull()
    public static final com.example.lantv.BrowseActivity.Companion Companion = null;
    
    public BrowseActivity() {
        super();
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    private final void onEntry(com.example.lantv.MediaEntry entry) {
    }
    
    /**
     * Offers "Continue" (resuming from the saved position) when the movie was
     * partially watched; otherwise only "Play from beginning".
     */
    private final void showPlaybackOptions(com.example.lantv.MediaEntry entry, java.lang.String movieId, long savedPositionMs) {
    }
    
    private final void launchMovie(com.example.lantv.MediaEntry entry, java.lang.String movieId, long startAtMs) {
    }
    
    private final void navigateTo(java.lang.String rel) {
    }
    
    @java.lang.Override()
    @kotlin.Suppress(names = {"DEPRECATION"})
    public void onBackPressed() {
    }
    
    @java.lang.Override()
    protected void onDestroy() {
    }
    
    private final java.lang.String encodeRel(java.lang.String rel) {
        return null;
    }
    
    @kotlin.Metadata(mv = {2, 5, 0}, k = 1, xi = 48, d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002\u00a2\u0006\u0004\b\u0002\u0010\u0003R\u000e\u0010\u0004\u001a\u00020\u0005X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0005X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0005X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\n"}, d2 = {"Lcom/example/lantv/BrowseActivity$Companion;", "", "<init>", "()V", "EXTRA_HOST", "", "EXTRA_PORT", "EXTRA_NAME", "DEFAULT_PORT", "", "lan-movie-tv:app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
    }
}