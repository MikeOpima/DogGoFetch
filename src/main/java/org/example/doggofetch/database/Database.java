package org.example.doggofetch.database;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.example.doggofetch.database.DBConst.*;

/**
 * Database Class
 * feb2026 - katkoe
 * Nov 2026 - a failed connection is no longer cached (C9); config read line by line
 * so passwords with spaces work; connection can be tested before saving.
 */
public class Database {
    public static final String CONFIG_FILE = "config.txt";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL driver not found on the module path");
        }
    }

    private static Database instance;
    private final Connection connection;

    private Database(String dbName, String user, String pass) throws SQLException {
        connection = open(dbName, user, pass);
        System.out.println("Created Connection");
        createTables();
    }

    private static Connection open(String dbName, String user, String pass) throws SQLException {
        return DriverManager.getConnection(
                "jdbc:mysql://localhost/" + dbName + "?serverTimezone=UTC", user, pass);
    }

    /** Try credentials without saving them or creating the shared instance. */
    public static void testConnection(String dbName, String user, String pass) throws SQLException {
        try (Connection ignored = open(dbName, user, pass)) {
            // opened and closed successfully
        }
    }

    /** Write config.txt (overwrites, one value per line: name, user, password). */
    public static void saveConfig(String dbName, String user, String pass) throws IOException {
        Files.write(Paths.get(CONFIG_FILE), List.of(dbName, user, pass));
    }

    public static boolean configExists() {
        return Files.isRegularFile(Paths.get(CONFIG_FILE));
    }

    /** Execute the DDL; every statement uses IF NOT EXISTS, order respects foreign keys. */
    private void createTables() throws SQLException {
        String[] ddl = {
                CREATE_TABLE_INVENTORY,
                CREATE_TABLE_SUPPLIER,
                CREATE_TABLE_CATEGORY,
                CREATE_TABLE_PRODUCTS,
                CREATE_TABLE_USER,
                CREATE_TABLE_ORDER
        };
        try (Statement st = connection.createStatement()) {
            for (String sql : ddl) {
                st.execute(sql.trim().replaceAll(";$", ""));
            }
        }
        ensureUniqueSkus();
    }

    /**
     * Databases created before Dec 2026 have no unique rule on Product.Sku. Add it once.
     * If the data already has duplicate SKUs the rule can't be added; the app keeps working,
     * the forms still refuse new duplicates, and a message says which SKUs to fix.
     */
    private void ensureUniqueSkus() {
        String dupes = "SELECT " + PRODUCT_COLUMN_SKU + " FROM " + TABLE_PRODUCT
                + " WHERE " + PRODUCT_COLUMN_SKU + " IS NOT NULL GROUP BY " + PRODUCT_COLUMN_SKU
                + " HAVING COUNT(*) > 1";
        try (Statement st = connection.createStatement(); java.sql.ResultSet rs = st.executeQuery(dupes)) {
            StringBuilder found = new StringBuilder();
            while (rs.next()) found.append(found.length() == 0 ? "" : ", ").append(rs.getInt(1));
            if (found.length() > 0) {
                System.err.println("Duplicate SKUs found (" + found + "). Give each product its own SKU, "
                        + "then restart to turn on the unique-SKU rule.");
                return;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return;
        }
        try (Statement st = connection.createStatement()) {
            st.execute("ALTER TABLE " + TABLE_PRODUCT + " ADD CONSTRAINT " + PRODUCT_SKU_UNIQUE
                    + " UNIQUE (" + PRODUCT_COLUMN_SKU + ")");
            System.out.println("Unique-SKU rule added to the Product table.");
        } catch (SQLException alreadyThere) {
            // the constraint already exists (new databases get it in CREATE TABLE) - nothing to do
        }
    }

    public Connection getConnection() {
        return connection;
    }

    /** For automated tests: use the given connection (e.g. an in-memory database) and create the tables. */
    public static synchronized void useConnectionForTests(Connection testConnection) throws SQLException {
        instance = new Database(testConnection);
    }

    private Database(Connection existing) throws SQLException {
        connection = existing;
        createTables();
    }

    /**
     * Returns the shared connection. If it cannot connect it throws and nothing is cached,
     * so the user can fix the config and try again instead of getting NullPointerExceptions.
     */
    public static synchronized Database getInstance() {
        if (instance == null) {
            Path config = Paths.get(CONFIG_FILE);
            try {
                List<String> lines = Files.readAllLines(config);
                if (lines.size() < 3) {
                    throw new IllegalStateException(CONFIG_FILE + " must have 3 lines: database, user, password");
                }
                instance = new Database(lines.get(0).trim(), lines.get(1).trim(), lines.get(2));
            } catch (IOException e) {
                throw new IllegalStateException("Could not read " + CONFIG_FILE, e);
            } catch (SQLException e) {
                throw new IllegalStateException("Could not connect to database: " + e.getMessage(), e);
            }
        }
        return instance;
    }
}
