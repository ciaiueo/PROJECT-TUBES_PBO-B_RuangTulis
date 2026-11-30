package com.atkstore.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Class khusus untuk mengelola koneksi JDBC ke database MySQL atk_store.
 */
public final class DatabaseConnection {

    private DatabaseConnection() {
    }

    /**
     * Membuka koneksi baru ke database MySQL menggunakan konfigurasi di DatabaseConfig.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                DatabaseConfig.JDBC_URL,
                DatabaseConfig.USERNAME,
                DatabaseConfig.PASSWORD
        );
    }

    /**
     * Menguji apakah koneksi ke database berhasil dibuat.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
