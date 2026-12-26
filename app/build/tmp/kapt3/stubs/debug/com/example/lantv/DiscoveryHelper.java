package com.example.lantv;

/**
 * Sends periodic UDP broadcast "DISCOVER" probes on :39391 and reports JSON replies
 * from any LAN Movie Server on the local network.
 */
@kotlin.Metadata(mv = {2, 5, 0}, k = 1, xi = 48, d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\u0018\u0000 \u001a2\u00020\u0001:\u0001\u001aB\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0004\b\u0004\u0010\u0005J\u001a\u0010\u0010\u001a\u00020\u00112\u0012\u0010\u0012\u001a\u000e\u0012\u0004\u0012\u00020\u0014\u0012\u0004\u0012\u00020\u00110\u0013J\u0006\u0010\u0015\u001a\u00020\u0011J\u000e\u0010\u0016\u001a\u00020\u0011H\u0082@\u00a2\u0006\u0002\u0010\u0017J\"\u0010\u0018\u001a\u00020\u00112\u0012\u0010\u0012\u001a\u000e\u0012\u0004\u0012\u00020\u0014\u0012\u0004\u0012\u00020\u00110\u0013H\u0082@\u00a2\u0006\u0002\u0010\u0019R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R)\u0010\u0006\u001a\b\u0018\u00010\u0007R\u00020\b8\u0002X\u0083\u0004\u0092\u0002\u0010\b\t\u0012\f\b\n\u0012\b\b\fJ\u0004\b\b(\u000b\u00a2\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u000fX\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u001b"}, d2 = {"Lcom/example/lantv/DiscoveryHelper;", "", "appContext", "Landroid/content/Context;", "<init>", "(Landroid/content/Context;)V", "wifiLock", "Landroid/net/wifi/WifiManager$WifiLock;", "Landroid/net/wifi/WifiManager;", "Landroid/annotation/SuppressLint;", "value", "WrongConstant", "running", "", "scope", "Lkotlinx/coroutines/CoroutineScope;", "start", "", "onFound", "Lkotlin/Function1;", "Lcom/example/lantv/ServerInfo;", "stop", "sendLoop", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "receiveLoop", "(Lkotlin/jvm/functions/Function1;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "Companion", "lan-movie-tv:app_debug"})
public final class DiscoveryHelper {
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context appContext = null;
    public static final int PORT = 39391;
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String TAG = "DiscoveryHelper";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String MAGIC = "DISCOVER";
    private static final long PROBE_INTERVAL_MS = 3000L;
    @android.annotation.SuppressLint(value = {"WrongConstant"})
    @org.jetbrains.annotations.Nullable()
    private final android.net.wifi.WifiManager.WifiLock wifiLock = null;
    @kotlin.jvm.Volatile()
    private volatile boolean running = false;
    @org.jetbrains.annotations.Nullable()
    private kotlinx.coroutines.CoroutineScope scope;
    @org.jetbrains.annotations.NotNull()
    public static final com.example.lantv.DiscoveryHelper.Companion Companion = null;
    
    public DiscoveryHelper(@org.jetbrains.annotations.NotNull()
    android.content.Context appContext) {
        super();
    }
    
    public final void start(@org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super com.example.lantv.ServerInfo, kotlin.Unit> onFound) {
    }
    
    public final void stop() {
    }
    
    private final java.lang.Object sendLoop(kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    private final java.lang.Object receiveLoop(kotlin.jvm.functions.Function1<? super com.example.lantv.ServerInfo, kotlin.Unit> onFound, kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    @kotlin.Metadata(mv = {2, 5, 0}, k = 1, xi = 48, d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002\u00a2\u0006\u0004\b\u0002\u0010\u0003R\u000e\u0010\u0004\u001a\u00020\u0005X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0007X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000b"}, d2 = {"Lcom/example/lantv/DiscoveryHelper$Companion;", "", "<init>", "()V", "PORT", "", "TAG", "", "MAGIC", "PROBE_INTERVAL_MS", "", "lan-movie-tv:app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
    }
}