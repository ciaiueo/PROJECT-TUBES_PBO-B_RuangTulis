package com.atkstore.service;

import com.atkstore.database.DatabaseConnection;
import com.atkstore.model.Admin;
import com.atkstore.model.Pelanggan;
import com.atkstore.model.User;
import com.atkstore.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Layanan autentikasi pengguna (Login & Registrasi Pelanggan).
 */
public class AuthService {

    public User login(String username, String password) throws SQLException {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username tidak boleh kosong.");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password tidak boleh kosong.");
        }

        String sql = "SELECT u.id_user, u.nama, u.username, u.password, u.role, "
                + "p.id_pelanggan, p.nama_pelanggan, p.no_telepon "
                + "FROM users u "
                + "LEFT JOIN pelanggan p ON u.id_user = p.id_user "
                + "WHERE u.username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Username atau password salah.");
                }

                String storedPassword = rs.getString("password");
                if (!PasswordUtil.verifyPassword(password, storedPassword)) {
                    throw new IllegalArgumentException("Username atau password salah.");
                }

                int idUser = rs.getInt("id_user");
                String nama = rs.getString("nama");
                String uname = rs.getString("username");
                String role = rs.getString("role");

                // Migrasi otomatis password plaintext contoh ke format hash SHA-256
                if (!PasswordUtil.isHashed(storedPassword)) {
                    upgradePasswordToHash(conn, idUser, password);
                }

                if ("Admin".equalsIgnoreCase(role)) {
                    return new Admin(idUser, nama, uname, storedPassword);
                } else {
                    int idPelanggan = rs.getInt("id_pelanggan");
                    String namaPelanggan = rs.getString("nama_pelanggan");
                    String noTelepon = rs.getString("no_telepon");
                    if (namaPelanggan == null) {
                        namaPelanggan = nama;
                    }
                    return new Pelanggan(idPelanggan, idUser, namaPelanggan, noTelepon, uname, storedPassword);
                }
            }
        }
    }

    public Pelanggan registerPelanggan(String nama, String username, String password, String noTelepon)
            throws SQLException {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama lengkap tidak boleh kosong.");
        }
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username tidak boleh kosong.");
        }
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Password minimal 4 karakter.");
        }

        String hashed = PasswordUtil.hashPassword(password);

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String checkSql = "SELECT COUNT(*) FROM users WHERE username = ?";
                try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                    checkPs.setString(1, username.trim());
                    try (ResultSet rs = checkPs.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            throw new IllegalArgumentException("Username sudah digunakan. Silakan pilih username lain.");
                        }
                    }
                }

                int idUser;
                String insertUserSql = "INSERT INTO users (nama, username, password, role) VALUES (?, ?, ?, 'Pelanggan')";
                try (PreparedStatement userPs = conn.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS)) {
                    userPs.setString(1, nama.trim());
                    userPs.setString(2, username.trim());
                    userPs.setString(3, hashed);
                    userPs.executeUpdate();
                    try (ResultSet keys = userPs.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Gagal membuat akun pengguna.");
                        }
                        idUser = keys.getInt(1);
                    }
                }

                int idPelanggan;
                String insertPelangganSql = "INSERT INTO pelanggan (id_user, nama_pelanggan, no_telepon) VALUES (?, ?, ?)";
                try (PreparedStatement pelPs = conn.prepareStatement(insertPelangganSql, Statement.RETURN_GENERATED_KEYS)) {
                    pelPs.setInt(1, idUser);
                    pelPs.setString(2, nama.trim());
                    pelPs.setString(3, noTelepon != null ? noTelepon.trim() : null);
                    pelPs.executeUpdate();
                    try (ResultSet keys = pelPs.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Gagal membuat data pelanggan.");
                        }
                        idPelanggan = keys.getInt(1);
                    }
                }

                conn.commit();
                return new Pelanggan(idPelanggan, idUser, nama.trim(), noTelepon, username.trim(), hashed);
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof SQLException sqlEx) {
                    throw sqlEx;
                }
                if (e instanceof IllegalArgumentException argEx) {
                    throw argEx;
                }
                throw new SQLException(e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private void upgradePasswordToHash(Connection conn, int idUser, String plainPassword) {
        String sql = "UPDATE users SET password = ? WHERE id_user = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hashPassword(plainPassword));
            ps.setInt(2, idUser);
            ps.executeUpdate();
        } catch (SQLException ignored) {
            // Tidak menggagalkan login jika upgrade hash gagal
        }
    }
}
