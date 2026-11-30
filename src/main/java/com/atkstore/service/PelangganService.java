package com.atkstore.service;

import com.atkstore.database.DatabaseConnection;
import com.atkstore.model.Pelanggan;
import com.atkstore.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Layanan pengelolaan data pelanggan oleh Admin.
 */
public class PelangganService {

    public List<Pelanggan> findAll() throws SQLException {
        return search("");
    }

    public List<Pelanggan> search(String keyword) throws SQLException {
        List<Pelanggan> list = new ArrayList<>();
        String filter = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String sql = "SELECT p.id_pelanggan, p.id_user, p.nama_pelanggan, p.no_telepon, "
                + "u.username, u.password "
                + "FROM pelanggan p "
                + "JOIN users u ON p.id_user = u.id_user "
                + "WHERE p.nama_pelanggan LIKE ? OR u.username LIKE ? OR IFNULL(p.no_telepon, '') LIKE ? "
                + "ORDER BY p.id_pelanggan ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, filter);
            ps.setString(2, filter);
            ps.setString(3, filter);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Pelanggan(
                            rs.getInt("id_pelanggan"),
                            rs.getInt("id_user"),
                            rs.getString("nama_pelanggan"),
                            rs.getString("no_telepon"),
                            rs.getString("username"),
                            rs.getString("password")
                    ));
                }
            }
        }
        return list;
    }

    public void updatePelanggan(Pelanggan pelanggan, String newPlainPassword) throws SQLException {
        if (pelanggan.getNamaPelanggan() == null || pelanggan.getNamaPelanggan().isBlank()) {
            throw new IllegalArgumentException("Nama pelanggan tidak boleh kosong.");
        }
        if (pelanggan.getUsername() == null || pelanggan.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username tidak boleh kosong.");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                boolean updatePass = newPlainPassword != null && !newPlainPassword.isBlank();
                String userSql = updatePass
                        ? "UPDATE users SET nama = ?, username = ?, password = ? WHERE id_user = ?"
                        : "UPDATE users SET nama = ?, username = ? WHERE id_user = ?";

                try (PreparedStatement userPs = conn.prepareStatement(userSql)) {
                    userPs.setString(1, pelanggan.getNamaPelanggan().trim());
                    userPs.setString(2, pelanggan.getUsername().trim());
                    if (updatePass) {
                        userPs.setString(3, PasswordUtil.hashPassword(newPlainPassword));
                        userPs.setInt(4, pelanggan.getIdUser());
                    } else {
                        userPs.setInt(3, pelanggan.getIdUser());
                    }
                    userPs.executeUpdate();
                }

                String pelSql = "UPDATE pelanggan SET nama_pelanggan = ?, no_telepon = ? WHERE id_pelanggan = ?";
                try (PreparedStatement pelPs = conn.prepareStatement(pelSql)) {
                    pelPs.setString(1, pelanggan.getNamaPelanggan().trim());
                    pelPs.setString(2, pelanggan.getNoTelepon() != null ? pelanggan.getNoTelepon().trim() : null);
                    pelPs.setInt(3, pelanggan.getIdPelanggan());
                    pelPs.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                if (e.getErrorCode() == 1062) {
                    throw new IllegalArgumentException("Username sudah digunakan akun lain.");
                }
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void deletePelanggan(int idUser) throws SQLException {
        String sql = "DELETE FROM users WHERE id_user = ? AND role = 'Pelanggan'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new IllegalStateException("Pelanggan tidak dapat dihapus karena memiliki riwayat transaksi.");
            }
            throw e;
        }
    }

    public int countPelanggan() throws SQLException {
        String sql = "SELECT COUNT(*) FROM pelanggan";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
