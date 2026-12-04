package com.ruangtulis.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.ruangtulis.database.Database;
import com.ruangtulis.model.Barang;
import com.ruangtulis.model.DetailKeranjang;
import com.ruangtulis.model.Keranjang;

//Class KeranjangDAO digunakan untuk mengelola data keranjang.
public class KeranjangDAO {

    //Mengambil keranjang milik pelanggan.
    public Keranjang getKeranjang(int idPelanggan) throws SQLException {

        String sqlKeranjang = """
                SELECT id_keranjang, id_pelanggan
                FROM keranjang
                WHERE id_pelanggan = ?
                ORDER BY id_keranjang DESC
                LIMIT 1
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(sqlKeranjang)
        ) {
            statement.setInt(1, idPelanggan);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    int idBaru = buatKeranjang(connection, idPelanggan);
                    if (idBaru <= 0) {
                        return null;
                    }
                    return new Keranjang(idBaru, idPelanggan);
                }

                int idKeranjang = result.getInt("id_keranjang");

                Keranjang keranjang = new Keranjang(
                    idKeranjang,
                    result.getInt("id_pelanggan")
                );

                ambilDetailKeranjang(connection, keranjang);

                return keranjang;
            }
        }
    }

    //Membuat keranjang baru jika pelanggan belum memiliki keranjang.
    private int buatKeranjang(Connection connection, int idPelanggan) throws SQLException {
        String sql = "INSERT INTO keranjang (id_pelanggan) VALUES (?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, idPelanggan);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 0;
    }

    //Mengambil daftar barang yang ada di dalam keranjang.
    private void ambilDetailKeranjang(
            Connection connection,
            Keranjang keranjang) throws SQLException {

        String sql = """
                SELECT
                    dk.id_detail_keranjang,
                    dk.jumlah,
                    b.id_barang,
                    b.nama_barang,
                    b.harga,
                    b.stok,
                    b.gambar
                FROM detail_keranjang dk
                JOIN barang b ON dk.id_barang = b.id_barang
                WHERE dk.id_keranjang = ?
                """;

        try (
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, keranjang.getIdKeranjang());

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {

                    Barang barang = new Barang(
                        result.getInt("id_barang"),
                        result.getString("nama_barang"),
                        result.getDouble("harga"),
                        result.getInt("stok"),
                        result.getString("gambar")
                    );

                    DetailKeranjang detail = new DetailKeranjang(
                        result.getInt("id_detail_keranjang"),
                        barang,
                        result.getInt("jumlah")
                    );

                    keranjang.getDaftarBarang().add(detail);
                }
            }
        }
    }

    //Menambahkan barang ke keranjang (menggabungkan jumlah jika barang sudah ada).
    public boolean tambahBarang(
            int idKeranjang,
            int idBarang,
            int jumlah) throws SQLException {

        String sqlCek = """
                SELECT id_detail_keranjang
                FROM detail_keranjang
                WHERE id_keranjang = ? AND id_barang = ?
                LIMIT 1
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement cekStmt = connection.prepareStatement(sqlCek)
        ) {
            cekStmt.setInt(1, idKeranjang);
            cekStmt.setInt(2, idBarang);

            try (ResultSet rs = cekStmt.executeQuery()) {
                if (rs.next()) {
                    int idDetail = rs.getInt("id_detail_keranjang");
                    String sqlUpdate = """
                            UPDATE detail_keranjang
                            SET jumlah = jumlah + ?
                            WHERE id_detail_keranjang = ?
                            """;
                    try (PreparedStatement updateStmt = connection.prepareStatement(sqlUpdate)) {
                        updateStmt.setInt(1, jumlah);
                        updateStmt.setInt(2, idDetail);
                        return updateStmt.executeUpdate() > 0;
                    }
                }
            }

            String sqlInsert = """
                    INSERT INTO detail_keranjang
                        (id_keranjang, id_barang, jumlah)
                    VALUES (?, ?, ?)
                    """;
            try (PreparedStatement insertStmt = connection.prepareStatement(sqlInsert)) {
                insertStmt.setInt(1, idKeranjang);
                insertStmt.setInt(2, idBarang);
                insertStmt.setInt(3, jumlah);
                return insertStmt.executeUpdate() > 0;
            }
        }
    }

    //Mengubah jumlah barang dalam keranjang.
    public boolean updateJumlah(
            int idDetailKeranjang,
            int jumlah) throws SQLException {

        String sql = """
                UPDATE detail_keranjang
                SET jumlah = ?
                WHERE id_detail_keranjang = ?
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, jumlah);
            statement.setInt(2, idDetailKeranjang);

            return statement.executeUpdate() > 0;
        }
    }

    //Menghapus barang dari keranjang.
    public boolean hapusBarang(int idDetailKeranjang)
            throws SQLException {

        String sql = """
                DELETE FROM detail_keranjang
                WHERE id_detail_keranjang = ?
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, idDetailKeranjang);

            return statement.executeUpdate() > 0;
        }
    }

    //Mengosongkan seluruh isi keranjang.
    public boolean kosongkanKeranjang(int idKeranjang)
            throws SQLException {

        String sql = """
                DELETE FROM detail_keranjang
                WHERE id_keranjang = ?
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, idKeranjang);

            return statement.executeUpdate() >= 0;
        }
    }
}