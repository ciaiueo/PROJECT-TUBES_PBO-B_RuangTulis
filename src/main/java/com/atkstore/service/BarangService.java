package com.atkstore.service;

import com.atkstore.database.DatabaseConnection;
import com.atkstore.model.Barang;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Layanan CRUD dan manajemen stok untuk entitas Barang.
 */
public class BarangService {

    public List<Barang> findAll() throws SQLException {
        return searchByName("");
    }

    public List<Barang> searchByName(String keyword) throws SQLException {
        List<Barang> list = new ArrayList<>();
        String filter = keyword == null ? "" : keyword.trim();
        String sql = "SELECT id_barang, nama_barang, harga, stok, gambar FROM barang "
                + "WHERE nama_barang LIKE ? ORDER BY id_barang ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + filter + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Barang findById(int idBarang) throws SQLException {
        String sql = "SELECT id_barang, nama_barang, harga, stok, gambar FROM barang WHERE id_barang = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBarang);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public Barang insert(Barang barang) throws SQLException {
        validate(barang);
        String sql = "INSERT INTO barang (nama_barang, harga, stok, gambar) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, barang.getNamaBarang().trim());
            ps.setDouble(2, barang.getHarga());
            ps.setInt(3, barang.getStok());
            ps.setString(4, barang.getGambar());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    barang.setIdBarang(keys.getInt(1));
                }
            }
        }
        return barang;
    }

    public void update(Barang barang) throws SQLException {
        validate(barang);
        String sql = "UPDATE barang SET nama_barang = ?, harga = ?, stok = ?, gambar = ? WHERE id_barang = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, barang.getNamaBarang().trim());
            ps.setDouble(2, barang.getHarga());
            ps.setInt(3, barang.getStok());
            ps.setString(4, barang.getGambar());
            ps.setInt(5, barang.getIdBarang());
            ps.executeUpdate();
        }
    }

    public void updateStok(int idBarang, int stokBaru) throws SQLException {
        if (stokBaru < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        String sql = "UPDATE barang SET stok = ? WHERE id_barang = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stokBaru);
            ps.setInt(2, idBarang);
            ps.executeUpdate();
        }
    }

    public void delete(int idBarang) throws SQLException {
        String sql = "DELETE FROM barang WHERE id_barang = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBarang);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new IllegalStateException("Barang tidak dapat dihapus karena sudah tercatat dalam transaksi atau keranjang.");
            }
            throw e;
        }
    }

    private void validate(Barang barang) {
        if (barang == null) {
            throw new IllegalArgumentException("Data barang tidak valid.");
        }
        if (barang.getNamaBarang() == null || barang.getNamaBarang().isBlank()) {
            throw new IllegalArgumentException("Nama barang tidak boleh kosong.");
        }
        if (barang.getHarga() < 0) {
            throw new IllegalArgumentException("Harga barang tidak boleh negatif.");
        }
        if (barang.getStok() < 0) {
            throw new IllegalArgumentException("Stok barang tidak boleh negatif.");
        }
    }

    private Barang mapRow(ResultSet rs) throws SQLException {
        return new Barang(
                rs.getInt("id_barang"),
                rs.getString("nama_barang"),
                rs.getDouble("harga"),
                rs.getInt("stok"),
                rs.getString("gambar")
        );
    }
}
