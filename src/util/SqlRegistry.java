package util;

import java.io.FileInputStream;
import java.util.Properties;

public class SqlRegistry {
    private final Properties storage = new Properties();

    public SqlRegistry(String path) {
        try (FileInputStream fis = new FileInputStream(path)) {
            storage.load(fis);
        } catch (Exception ex) {
            throw new RuntimeException("Error: No se encontró el archivo de definiciones SQL: " + path);
        }
    }

    public String lookup(String key) {
        String sql = storage.getProperty(key);
        if (sql == null) throw new RuntimeException("La sentencia '" + key + "' no existe en el archivo.");
        return sql;
    }
}