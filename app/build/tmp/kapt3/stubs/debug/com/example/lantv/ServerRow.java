package com.example.lantv;

/**
 * One row on the connect screen.
 */
@kotlin.Metadata(mv = {2, 5, 0}, k = 1, xi = 48, d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\b6\u0018\u00002\u00020\u0001:\u0003\u0004\u0005\u0006B\t\b\u0004\u00a2\u0006\u0004\b\u0002\u0010\u0003\u0082\u0001\u0003\u0007\b\t\u00a8\u0006\n"}, d2 = {"Lcom/example/lantv/ServerRow;", "", "<init>", "()V", "Saved", "Discovered", "Manual", "Lcom/example/lantv/ServerRow$Discovered;", "Lcom/example/lantv/ServerRow$Manual;", "Lcom/example/lantv/ServerRow$Saved;", "lan-movie-tv:app_debug"})
public abstract class ServerRow {
    
    private ServerRow() {
        super();
    }
    
    @kotlin.Metadata(mv = {2, 5, 0}, k = 1, xi = 48, d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u00002\u00020\u0001B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0004\b\u0004\u0010\u0005R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0006\u0010\u0007\u00a8\u0006\b"}, d2 = {"Lcom/example/lantv/ServerRow$Discovered;", "Lcom/example/lantv/ServerRow;", "server", "Lcom/example/lantv/ServerInfo;", "<init>", "(Lcom/example/lantv/ServerInfo;)V", "getServer", "()Lcom/example/lantv/ServerInfo;", "lan-movie-tv:app_debug"})
    public static final class Discovered extends com.example.lantv.ServerRow {
        @org.jetbrains.annotations.NotNull()
        private final com.example.lantv.ServerInfo server = null;
        
        public Discovered(@org.jetbrains.annotations.NotNull()
        com.example.lantv.ServerInfo server) {
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.example.lantv.ServerInfo getServer() {
            return null;
        }
    }
    
    @kotlin.Metadata(mv = {2, 5, 0}, k = 1, xi = 48, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u00c6\u0002\u0018\u00002\u00020\u0001B\t\b\u0002\u00a2\u0006\u0004\b\u0002\u0010\u0003\u00a8\u0006\u0004"}, d2 = {"Lcom/example/lantv/ServerRow$Manual;", "Lcom/example/lantv/ServerRow;", "<init>", "()V", "lan-movie-tv:app_debug"})
    public static final class Manual extends com.example.lantv.ServerRow {
        @org.jetbrains.annotations.NotNull()
        public static final com.example.lantv.ServerRow.Manual INSTANCE = null;
        
        private Manual() {
        }
    }
    
    @kotlin.Metadata(mv = {2, 5, 0}, k = 1, xi = 48, d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u00002\u00020\u0001B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0004\b\u0004\u0010\u0005R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0006\u0010\u0007\u00a8\u0006\b"}, d2 = {"Lcom/example/lantv/ServerRow$Saved;", "Lcom/example/lantv/ServerRow;", "server", "Lcom/example/lantv/ServerInfo;", "<init>", "(Lcom/example/lantv/ServerInfo;)V", "getServer", "()Lcom/example/lantv/ServerInfo;", "lan-movie-tv:app_debug"})
    public static final class Saved extends com.example.lantv.ServerRow {
        @org.jetbrains.annotations.NotNull()
        private final com.example.lantv.ServerInfo server = null;
        
        public Saved(@org.jetbrains.annotations.NotNull()
        com.example.lantv.ServerInfo server) {
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.example.lantv.ServerInfo getServer() {
            return null;
        }
    }
}