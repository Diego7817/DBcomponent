package core;

import providers.DatabaseProvider;
import java.sql.Connection;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ConnectionPool {
    private final BlockingQueue<Connection> connections;

    public ConnectionPool(DatabaseProvider provider, String host, int port, String db, String user, String pass, int capacity) {
        this.connections = new LinkedBlockingQueue<>(capacity);
        try {
            for (int i = 0; i < capacity; i++) {
                connections.add(provider.open(host, port, db, user, pass));
            }
        } catch (Exception e) {
            throw new RuntimeException("Fallo al crear el pool interno", e);
        }
    }

    public Connection acquire() {
        Connection c = connections.poll();
        if (c == null) throw new IllegalStateException("Pool vacío: no hay conexiones disponibles.");
        return c;
    }

    public void release(Connection c) {
        if (c != null) connections.offer(c);
    }
}