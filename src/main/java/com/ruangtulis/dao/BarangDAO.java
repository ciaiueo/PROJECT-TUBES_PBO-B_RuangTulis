package com.ruangtulis.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.ruangtulis.database.Database;
import com.ruangtulis.model.Barang;

//Class BarangDAO digunakan untuk mengelola data barang di database.
public class BarangDAO {

    //Mengambil seluruh data barang dari database.
    public List<Barang> getSemuaBarang() throws SQLException {

        List<Barang> daftarBarang = new ArrayList<>();

        String sql = """
                SELECT id_barang, nama_barang, harga, stok, gambar
                FROM barang
                ORDER BY id_barang ASC
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {
            while (result.next()) {
                Barang barang = new Barang(
                    result.getInt("id_barang"),
                    result.getString("nama_barang"),
                    result.getDouble("harga"),
                    result.getInt("stok"),
                    result.getString("gambar")
                );

                daftarBarang.add(barang);
            }
        }

        return daftarBarang;
    }

    //Mencari satu barang berdasarkan ID.
    public Barang cariBerdasarkanId(int idBarang) throws SQLException {

        String sql = """
                SELECT id_barang, nama_barang, harga, stok, gambar
                FROM barang
                WHERE id_barang = ?
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, idBarang);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new Barang(
                        result.getInt("id_barang"),
                        result.getString("nama_barang"),
                        result.getDouble("harga"),
                        result.getInt("stok"),
                        result.getString("gambar")
                    );
                }
            }
        }

        return null;
    }

    //Menambahkan barang baru ke database.
    public boolean tambahBarang(Barang barang) throws SQLException {

        String sql = """
                INSERT INTO barang (nama_barang, harga, stok, gambar)
                VALUES (?, ?, ?, ?)
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, barang.getNamaBarang());
            statement.setDouble(2, barang.getHarga());
            statement.setInt(3, barang.getStok());
            statement.setString(4, barang.getGambar());

            return statement.executeUpdate() > 0;
        }
    }

    //Memperbarui data barang berdasarkan ID.
    public boolean updateBarang(Barang barang) throws SQLException {

        String sql = """
                UPDATE barang
                SET nama_barang = ?, harga = ?, stok = ?, gambar = ?
                WHERE id_barang = ?
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, barang.getNamaBarang());
            statement.setDouble(2, barang.getHarga());
            statement.setInt(3, barang.getStok());
            statement.setString(4, barang.getGambar());
            statement.setInt(5, barang.getIdBarang());

            return statement.executeUpdate() > 0;
        }
    }

    //Menghapus barang berdasarkan ID.
    public boolean hapusBarang(int idBarang) throws SQLException {

        String sql = """
                DELETE FROM barang
                WHERE id_barang = ?
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, idBarang);

            return statement.executeUpdate() > 0;
        }
    }
}