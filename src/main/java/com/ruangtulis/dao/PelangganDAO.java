package com.ruangtulis.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.ruangtulis.database.Database;

//Class PelangganDAO digunakan untuk mengelola data pelanggan.
public class PelangganDAO {

    //Mengambil seluruh data pelanggan beserta username-nya.
    public List<String[]> getSemuaPelanggan() throws SQLException {

        List<String[]> daftarPelanggan = new ArrayList<>();

        String sql = """
                SELECT
                    p.id_pelanggan,
                    p.id_user,
                    p.nama_pelanggan,
                    p.no_telepon,
                    u.username
                FROM pelanggan p
                JOIN users u ON p.id_user = u.id_user
                ORDER BY p.id_pelanggan ASC
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {
            while (result.next()) {
                String[] data = {
                    String.valueOf(result.getInt("id_pelanggan")),
                    String.valueOf(result.getInt("id_user")),
                    result.getString("nama_pelanggan"),
                    result.getString("no_telepon"),
                    result.getString("username")
                };

                daftarPelanggan.add(data);
            }
        }

        return daftarPelanggan;
    }

    //Mencari data pelanggan berdasarkan ID pelanggan.
    public String[] cariBerdasarkanId(int idPelanggan)
            throws SQLException {

        String sql = """
                SELECT
                    p.id_pelanggan,
                    p.id_user,
                    p.nama_pelanggan,
                    p.no_telepon,
                    u.username
                FROM pelanggan p
                JOIN users u ON p.id_user = u.id_user
                WHERE p.id_pelanggan = ?
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, idPelanggan);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new String[] {
                        String.valueOf(result.getInt("id_pelanggan")),
                        String.valueOf(result.getInt("id_user")),
                        result.getString("nama_pelanggan"),
                        result.getString("no_telepon"),
                        result.getString("username")
                    };
                }
            }
        }

        return null;
    }

    //Memperbarui nama dan nomor telepon pelanggan.
    public boolean updatePelanggan(
            int idPelanggan,
            String namaPelanggan,
            String noTelepon) throws SQLException {

        String sql = """
                UPDATE pelanggan
                SET nama_pelanggan = ?, no_telepon = ?
                WHERE id_pelanggan = ?
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, namaPelanggan);
            statement.setString(2, noTelepon);
            statement.setInt(3, idPelanggan);

            return statement.executeUpdate() > 0;
        }
    }
}