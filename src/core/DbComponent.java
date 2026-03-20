package core;

import providers.DatabaseProvider;
import util.SqlRegistry;
import java.sql.*;
import java.util.*;
import java.util.function.Consumer;

// Implementa el esquema base solicitado: query() y transaction()
public class DbComponent<P extends DatabaseProvider> {
    private final ConnectionPool resourcePool;
    private final SqlRegistry sqlRegistry;

    // El constructor recibe todos los datos de conexión directamente (Requisito 4)
    public DbComponent(P provider, String host, int port, String db, String user, String pass, int size, String sqlFile) {
        this.sqlRegistry = new SqlRegistry(sqlFile);
        this.resourcePool = new ConnectionPool(provider, host, port, db, user, pass, size);
    }

    // Ejecuta de la lista de queries predefinidas (Requisito 3)
    public List<Map<String, Object>> query(String key, Object... params) {
        Connection conn = resourcePool.acquire(); // Solicita conexión (Requisito 1)
        try {
            return executeInternal(conn, sqlRegistry.lookup(key), params);
        } catch (Exception e) {
            throw new RuntimeException("Fallo en ejecución: " + key, e);
        } finally {
            resourcePool.release(conn); // Devuelve conexión (Requisito 1)
        }
    }

    // Comienza una transacción (Requisito Esquema Base)
    public void transaction(Consumer<TransactionScope> action) {
        Connection conn = resourcePool.acquire();
        try {
            conn.setAutoCommit(false);
            action.accept(new TransactionScope(conn, sqlRegistry));
            conn.commit();
        } catch (Exception ex) {
            try { conn.rollback(); } catch (SQLException ignore) {}
            throw new RuntimeException("Transacción revertida", ex);
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException ignore) {}
            resourcePool.release(conn);
        }
    }

    // Método privado/protegido para no permitir SQL crudo públicamente (Requisito 3)
    protected static List<Map<String, Object>> executeInternal(Connection c, String sql, Object[] args) throws Exception {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]);
            if (!ps.execute()) return Collections.emptyList();
            try (ResultSet rs = ps.getResultSet()) {
                ResultSetMetaData rsmd = rs.getMetaData();
                int cols = rsmd.getColumnCount();
                List<Map<String, Object>> dataset = new ArrayList<>();
                while (rs.next()) {
                    Map<String, Object> record = new LinkedHashMap<>();
                    for (int i = 1; i <= cols; i++) record.put(rsmd.getColumnLabel(i), rs.getObject(i));
                    dataset.add(record);
                }
                return dataset;
            }
        }
    }
}