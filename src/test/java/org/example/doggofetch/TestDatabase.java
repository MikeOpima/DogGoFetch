package org.example.doggofetch;

import org.example.doggofetch.database.Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.UUID;

/**
 * Gives each test a fresh, empty in-memory H2 database (MySQL compatibility mode) with
 * the app's tables created by the real Database code, so tests never need a MySQL server.
 */
public final class TestDatabase {
    private TestDatabase() {}

    public static Connection fresh() throws SQLException {
        String url = "jdbc:h2:mem:doggo_" + UUID.randomUUID()
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;NON_KEYWORDS=USER;DB_CLOSE_DELAY=-1";
        Connection connection = DriverManager.getConnection(url, "sa", "");
        Database.useConnectionForTests(connection);
        return connection;
    }
}
