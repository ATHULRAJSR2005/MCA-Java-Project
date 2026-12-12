package com.courier.db;

import com.mysql.cj.jdbc.Driver;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DBConnection {
    private static final String DATABASE_NAME = "courier_tracking";
    private static final String DATABASE_URL =
            "jdbc:mysql://localhost:3306/" + DATABASE_NAME
                    + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String SERVER_URL =
            "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "1234";

    private static volatile boolean driverRegistered;
    private static volatile boolean initialized;

    private DBConnection() { }

    /** Register the driver explicitly from this web application's classloader. */
    private static void registerMySqlDriver() throws SQLException {
        if (driverRegistered) return;
        synchronized (DBConnection.class) {
            if (!driverRegistered) {
                DriverManager.registerDriver(new Driver());
                driverRegistered = true;
            }
        }
    }

    public static Connection getConnection() throws SQLException {
        registerMySqlDriver();
        initializeDatabaseIfNeeded();
        return DriverManager.getConnection(DATABASE_URL, DB_USER, DB_PASSWORD);
    }

    /** Creates the database and required tables automatically on first use. */
    private static void initializeDatabaseIfNeeded() throws SQLException {
        if (initialized) return;
        synchronized (DBConnection.class) {
            if (initialized) return;

            try (Connection serverConnection =
                         DriverManager.getConnection(SERVER_URL, DB_USER, DB_PASSWORD);
                 Statement statement = serverConnection.createStatement()) {
                statement.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DATABASE_NAME
                        + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            }

            try (Connection databaseConnection =
                         DriverManager.getConnection(DATABASE_URL, DB_USER, DB_PASSWORD);
                 Statement statement = databaseConnection.createStatement()) {
                statement.executeUpdate("CREATE TABLE IF NOT EXISTS users ("
                        + "username VARCHAR(20) PRIMARY KEY,"
                        + "password_hash VARCHAR(255) NOT NULL,"
                        + "role VARCHAR(20) NOT NULL)");
                statement.executeUpdate("CREATE TABLE IF NOT EXISTS couriers ("
                        + "tracking_id VARCHAR(9) PRIMARY KEY,"
                        + "sender_name VARCHAR(50) NOT NULL,"
                        + "sender_address VARCHAR(500) NOT NULL,"
                        + "receiver_name VARCHAR(50) NOT NULL,"
                        + "receiver_address VARCHAR(500) NOT NULL,"
                        + "package_weight DECIMAL(7,2) NOT NULL,"
                        + "status VARCHAR(30) NOT NULL DEFAULT 'Booked',"
                        + "owner_username VARCHAR(20) NOT NULL DEFAULT 'admin',"
                        + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                        + "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)");

                // Upgrade older project databases which had a couriers table without these columns.
                ensureColumn(databaseConnection, "couriers", "owner_username",
                        "VARCHAR(20) NOT NULL DEFAULT 'admin'");
                ensureColumn(databaseConnection, "couriers", "created_at",
                        "TIMESTAMP DEFAULT CURRENT_TIMESTAMP");
                ensureColumn(databaseConnection, "couriers", "updated_at",
                        "TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP");

                try (PreparedStatement findAdmin = databaseConnection.prepareStatement(
                        "SELECT username FROM users WHERE username=?")) {
                    findAdmin.setString(1, "admin");
                    try (ResultSet result = findAdmin.executeQuery()) {
                        if (!result.next()) {
                            try (PreparedStatement addAdmin = databaseConnection.prepareStatement(
                                    "INSERT INTO users(username,password_hash,role) VALUES(?,?,?)")) {
                                addAdmin.setString(1, "admin");
                                addAdmin.setString(2, PasswordUtil.hash("admin123"));
                                addAdmin.setString(3, "ADMIN");
                                addAdmin.executeUpdate();
                            }
                        }
                    }
                }
            }
            initialized = true;
        }
    }

    private static void ensureColumn(Connection connection, String table, String column,
                                     String definition) throws SQLException {
        boolean exists = false;
        try (ResultSet columns = connection.getMetaData().getColumns(
                connection.getCatalog(), null, table, column)) {
            exists = columns.next();
        }
        if (!exists) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("ALTER TABLE " + table + " ADD COLUMN "
                        + column + " " + definition);
            }
        }
    }
}
