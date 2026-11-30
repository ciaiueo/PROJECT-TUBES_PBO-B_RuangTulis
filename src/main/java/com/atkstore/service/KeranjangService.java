package com.atkstore.service;

import com.atkstore.database.DatabaseConnection;
import com.atkstore.model.Barang;
import com.atkstore.model.DetailKeranjang;
import com.atkstore.model.Keranjang;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Layanan pengelolaan keranjang belanja (tabel `keranjang` dan `detail_keranjang`).
 */
public class KeranjangService {

    public Keranjang getOrCreateKeranjang(int idPelanggan) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            Keranjang keranjang = findKeranjangHeader(conn, idPelanggan);
            if (keranjang == null) {
                keranjang = createKeranjangHeader(conn, idPelanggan);
            }
            keranjang.setItems(loadDetails(conn, keranjang.getIdKeranjang()));
            return keranjang;
        }
    }

    public void tambahKeKeranjang(int idPelanggan, int idBarang, int jumlah) throws SQLException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah barang harus lebih dari nol.");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            Keranjang keranjang = findKeranjangHeader(conn, idPelanggan);
            if (keranjang == null) {
                keranjang = createKeranjangHeader(conn, idPelanggan);
            }

            int stokTersedia;
            String barangSql = "SELECT stok FROM barang WHERE id_barang = ?";
            try (PreparedStatement ps = conn.prepareStatement(barangSql)) {
                ps.setInt(1, idBarang);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Barang tidak ditemukan.");
                    }
                    stokTersedia = rs.getInt("stok");
                }
            }

            String cekSql = "SELECT id_detail_keranjang, jumlah FROM detail_keranjang WHERE id_keranjang = ? AND id_barang = ?";
            try (PreparedStatement cekPs = conn.prepareStatement(cekSql)) {
                cekPs.setInt(1, keranjang.getIdKeranjang());
                cekPs.setInt(2, idBarang);
                try (ResultSet rs = cekPs.executeQuery()) {
                    if (rs.next()) {
                        int idDetail = rs.getInt("id_detail_keranjang");
                        int jumlahBaru = rs.getInt("jumlah") + jumlah;
                        if (jumlahBaru > stokTersedia) {
                            throw new IllegalStateException("Stok tidak mencukupi. Maksimal tersedia: " + stokTersedia);
                        }
                        String updSql = "UPDATE detail_keranjang SET jumlah = ? WHERE id_detail_keranjang = ?";
                        try (PreparedStatement updPs = conn.prepareStatement(updSql)) {
                            updPs.setInt(1, jumlahBaru);
                            updPs.setInt(2, idDetail);
                            updPs.executeUpdate();
                        }
                    } else {
                        if (jumlah > stokTersedia) {
                            throw new IllegalStateException("Stok tidak mencukupi. Maksimal tersedia: " + stokTersedia);
                        }
                        String insSql = "INSERT INTO detail_keranjang (id_keranjang, id_barang, jumlah) VALUES (?, ?, ?)";
                        try (PreparedStatement insPs = conn.prepareStatement(insSql)) {
                            insPs.setInt(1, keranjang.getIdKeranjang());
                            insPs.setInt(2, idBarang);
                            insPs.setInt(3, jumlah);
                            insPs.executeUpdate();
                        }
                    }
                }
            }
        }
    }

    public void ubahJumlah(int idDetailKeranjang, int jumlahBaru) throws SQLException {
        if (jumlahBaru <= 0) {
            throw new IllegalArgumentException("Jumlah barang harus lebih dari nol.");
        }
        String cekSql = "SELECT b.stok, b.nama_barang FROM detail_keranjang dk "
                + "JOIN barang b ON dk.id_barang = b.id_barang "
                + "WHERE dk.id_detail_keranjang = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement cekPs = conn.prepareStatement(cekSql)) {
                cekPs.setInt(1, idDetailKeranjang);
                try (ResultSet rs = cekPs.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Item keranjang tidak ditemukan.");
                    }
                    int stok = rs.getInt("stok");
                    String nama = rs.getString("nama_barang");
                    if (jumlahBaru > stok) {
                        throw new IllegalStateException("Stok '" + nama + "' hanya tersisa " + stok + ".");
                    }
                }
            }
            String updSql = "UPDATE detail_keranjang SET jumlah = ? WHERE id_detail_keranjang = ?";
            try (PreparedStatement updPs = conn.prepareStatement(updSql)) {
                updPs.setInt(1, jumlahBaru);
                updPs.setInt(2, idDetailKeranjang);
                updPs.executeUpdate();
            }
        }
    }

    public void hapusItem(int idDetailKeranjang) throws SQLException {
        String sql = "DELETE FROM detail_keranjang WHERE id_detail_keranjang = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idDetailKeranjang);
            ps.executeUpdate();
        }
    }

    private Keranjang findKeranjangHeader(Connection conn, int idPelanggan) throws SQLException {
        String sql = "SELECT id_keranjang, id_pelanggan, tanggal_dibuat FROM keranjang WHERE id_pelanggan = ? ORDER BY id_keranjang DESC LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPelanggan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Timestamp ts = rs.getTimestamp("tanggal_dibuat");
                    LocalDateTime ldt = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
                    return new Keranjang(rs.getInt("id_keranjang"), rs.getInt("id_pelanggan"), ldt);
                }
            }
        }
        return null;
    }

    private Keranjang createKeranjangHeader(Connection conn, int idPelanggan) throws SQLException {
        String sql = "INSERT INTO keranjang (id_pelanggan) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idPelanggan);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return new Keranjang(keys.getInt(1), idPelanggan, LocalDateTime.now());
                }
            }
        }
        throw new SQLException("Gagal membuat keranjang baru.");
    }

    private List<DetailKeranjang> loadDetails(Connection conn, int idKeranjang) throws SQLException {
        List<DetailKeranjang> list = new ArrayList<>();
        String sql = "SELECT dk.id_detail_keranjang, dk.id_keranjang, dk.jumlah, "
                + "b.id_barang, b.nama_barang, b.harga, b.stok, b.gambar "
                + "FROM detail_keranjang dk "
                + "JOIN barang b ON dk.id_barang = b.id_barang "
                + "WHERE dk.id_keranjang = ? ORDER BY dk.id_detail_keranjang ASC";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKeranjang);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Barang barang = new Barang(
                            rs.getInt("id_barang"),
                            rs.getString("nama_barang"),
                            rs.getDouble("harga"),
                            rs.getInt("stok"),
                            rs.getString("gambar")
                    );
                    list.add(new DetailKeranjang(
                            rs.getInt("id_detail_keranjang"),
                            rs.getInt("id_keranjang"),
                            barang,
                            rs.getInt("jumlah")
                    ));
                }
            }
        }
        return list;
    }
}
