package core;

import util.SqlRegistry;
import java.sql.Connection;
import java.util.List;
import java.util.Map;

public class TransactionScope {
    private final Connection activeConn;
    private final SqlRegistry registry;

    public TransactionScope(Connection conn, SqlRegistry reg) {
        this.activeConn = conn;
        this.registry = reg;
    }

    public List<Map<String, Object>> execute(String key, Object... args) throws Exception {
        return DbComponent.executeInternal(activeConn, registry.lookup(key), args);
    }
}