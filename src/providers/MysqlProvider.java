package providers;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MysqlProvider implements DatabaseProvider {
    @Override
    public Connection open(String host, int port, String database, String user, String pass) throws SQLException {
        String url = "jdbc:mysql://" + host + ":" + port + "/" + database;
        return DriverManager.getConnection(url, user, pass);
    }
}