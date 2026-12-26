package com.example.lantv;

/**
 * Tiny blocking HTTP client for the PC server's JSON API. Call from a background thread.
 */
@kotlin.Metadata(mv = {2, 5, 0}, k = 1, xi = 48, d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u00c6\u0002\u0018\u00002\u00020\u0001B\t\b\u0002\u00a2\u0006\u0004\b\u0002\u0010\u0003J\u001c\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b2\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\u000bJ\u000e\u0010\r\u001a\u00020\u000e2\u0006\u0010\n\u001a\u00020\u000bJ\u0010\u0010\u000f\u001a\u00020\u000e2\u0006\u0010\u0010\u001a\u00020\u0011H\u0002R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0005X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0012"}, d2 = {"Lcom/example/lantv/ApiClient;", "", "<init>", "()V", "CONNECT_TIMEOUT_MS", "", "READ_TIMEOUT_MS", "browse", "", "Lcom/example/lantv/MediaEntry;", "baseUrl", "", "relPath", "ping", "Lorg/json/JSONObject;", "get", "url", "Ljava/net/URL;", "lan-movie-tv:app_debug"})
public final class ApiClient {
    private static final int CONNECT_TIMEOUT_MS = 4000;
    private static final int READ_TIMEOUT_MS = 8000;
    @org.jetbrains.annotations.NotNull()
    public static final com.example.lantv.ApiClient INSTANCE = null;
    
    private ApiClient() {
        super();
    }
    
    /**
     * Folder listing for the server at [baseUrl]; [relPath] is "/"-joined relative to the served root.
     */
    @kotlin.jvm.Throws(exceptionClasses = {java.io.IOException.class})
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.example.lantv.MediaEntry> browse(@org.jetbrains.annotations.NotNull()
    java.lang.String baseUrl, @org.jetbrains.annotations.NotNull()
    java.lang.String relPath) throws java.io.IOException {
        return null;
    }
    
    /**
     * Connectivity/name check; throws IOException when the server is unreachable.
     */
    @kotlin.jvm.Throws(exceptionClasses = {java.io.IOException.class})
    @org.jetbrains.annotations.NotNull()
    public final org.json.JSONObject ping(@org.jetbrains.annotations.NotNull()
    java.lang.String baseUrl) throws java.io.IOException {
        return null;
    }
    
    private final org.json.JSONObject get(java.net.URL url) {
        return null;
    }
}