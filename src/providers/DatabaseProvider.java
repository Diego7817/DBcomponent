package providers;

import java.sql.Connection;
import java.sql.SQLException;

public interface DatabaseProvider {
   
    Connection open(String host, int port, String database, String user, String pass) throws SQLException;
}