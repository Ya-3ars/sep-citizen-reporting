package de.hwg.sep.cityreports;

import java.sql.*;
import java.util.UUID;

final class DatabaseTestSupport {
    static final String URL =
            System.getenv()
                    .getOrDefault(
                            "TEST_DB_URL", "jdbc:postgresql://127.0.0.1:5432/cityreports_test");
    static final String USER = System.getenv().getOrDefault("TEST_DB_USER", "cityreports");
    static final String PASSWORD =
            System.getenv().getOrDefault("TEST_DB_PASSWORD", "cityreports-local");

    static String schema() {
        return "sep_test_" + UUID.randomUUID().toString().replace("-", "");
    }

    static Connection connection() throws SQLException {
        Connection c = DriverManager.getConnection(URL, USER, PASSWORD);
        try (var s = c.createStatement();
                var r = s.executeQuery("select current_database()")) {
            r.next();
            if (!r.getString(1).endsWith("_test")) {
                c.close();
                throw new SQLException("Integration tests require a database name ending in _test");
            }
        }
        return c;
    }

    static void create(String schema) throws SQLException {
        try (var c = connection();
                var s = c.createStatement()) {
            s.execute("CREATE SCHEMA " + schema);
        }
    }

    static void drop(String schema) throws SQLException {
        try (var c = connection();
                var s = c.createStatement()) {
            s.execute("DROP SCHEMA " + schema + " CASCADE");
        }
    }

    static String scopedUrl(String schema) {
        return URL + (URL.contains("?") ? "&" : "?") + "currentSchema=" + schema;
    }
}
