package com.example.lantv;

/**
 * Landing screen: manages saved servers (with aliases), discovers LAN servers via UDP, and allows manual entry.
 */
@kotlin.Metadata(mv = {2, 5, 0}, k = 1, xi = 48, d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\n\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\u0010\b\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u0007\u00a2\u0006\u0004\b\u0002\u0010\u0003J\u0012\u0010\u0010\u001a\u00020\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u0013H\u0014J\b\u0010\u0014\u001a\u00020\u0011H\u0002J\b\u0010\u0015\u001a\u00020\u0011H\u0014J\u0010\u0010\u0016\u001a\u00020\u00112\u0006\u0010\u0017\u001a\u00020\u0006H\u0002J\u0010\u0010\u0018\u001a\u00020\u00112\u0006\u0010\u0017\u001a\u00020\u0006H\u0002J\u0010\u0010\u0019\u001a\u00020\u00112\u0006\u0010\u0017\u001a\u00020\u0006H\u0002J\u0010\u0010\u001a\u001a\u00020\u00112\u0006\u0010\u0017\u001a\u00020\u0006H\u0002J\u0010\u0010\u001b\u001a\u00020\u00112\u0006\u0010\u0017\u001a\u00020\u0006H\u0002J\b\u0010\u001c\u001a\u00020\u0011H\u0002J\u001e\u0010\u001d\u001a\u0010\u0012\u0006\u0012\u0004\u0018\u00010\u001f\u0012\u0004\u0012\u00020 0\u001e2\u0006\u0010!\u001a\u00020\u001fH\u0002R\u0014\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\b\u0012\u0004\u0012\u00020\t0\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082.\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u000fX\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006\""}, d2 = {"Lcom/example/lantv/ConnectActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "<init>", "()V", "discovered", "", "Lcom/example/lantv/ServerInfo;", "saved", "rows", "Lcom/example/lantv/ServerRow;", "statusText", "Landroid/widget/TextView;", "adapter", "Lcom/example/lantv/ServerAdapter;", "discovery", "Lcom/example/lantv/DiscoveryHelper;", "onCreate", "", "savedInstanceState", "Landroid/os/Bundle;", "rebuild", "onDestroy", "showSavedOptions", "server", "confirmRemove", "removeSaved", "connect", "rememberServer", "showAddServerDialog", "parseAddress", "Lkotlin/Pair;", "", "", "text", "lan-movie-tv:app_debug"})
public final class ConnectActivity extends androidx.appcompat.app.AppCompatActivity {
    @org.jetbrains.annotations.NotNull()
    private final java.util.List<com.example.lantv.ServerInfo> discovered = null;
    @org.jetbrains.annotations.NotNull()
    private final java.util.List<com.example.lantv.ServerInfo> saved = null;
    @org.jetbrains.annotations.NotNull()
    private final java.util.List<com.example.lantv.ServerRow> rows = null;
    private android.widget.TextView statusText;
    private com.example.lantv.ServerAdapter adapter;
    @org.jetbrains.annotations.Nullable()
    private com.example.lantv.DiscoveryHelper discovery;
    
    public ConnectActivity() {
        super();
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    private final void rebuild() {
    }
    
    @java.lang.Override()
    protected void onDestroy() {
    }
    
    /**
     * Options for a saved server: open it or remove it from the list.
     */
    private final void showSavedOptions(com.example.lantv.ServerInfo server) {
    }
    
    private final void confirmRemove(com.example.lantv.ServerInfo server) {
    }
    
    private final void removeSaved(com.example.lantv.ServerInfo server) {
    }
    
    private final void connect(com.example.lantv.ServerInfo server) {
    }
    
    /**
     * Adds the server to the saved list (or moves it to the top if already there) and persists it.
     */
    private final void rememberServer(com.example.lantv.ServerInfo server) {
    }
    
    /**
     * Two-field dialog: address + optional alias. Wrapped in a ScrollView and resizes
     * above the soft keyboard instead of being overlapped by it.
     */
    private final void showAddServerDialog() {
    }
    
    /**
     * Accepts "1.2.3.4", "1.2.3.4:8765", "http://1.2.3.4:8765/". Returns (host, port) or (null, 8765).
     */
    private final kotlin.Pair<java.lang.String, java.lang.Integer> parseAddress(java.lang.String text) {
        return null;
    }
}