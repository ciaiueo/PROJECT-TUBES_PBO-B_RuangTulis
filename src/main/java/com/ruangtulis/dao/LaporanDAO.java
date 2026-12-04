package com.ruangtulis.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.ruangtulis.database.Database;

//Class LaporanDAO digunakan untuk mengambil data laporan penjualan.
public class LaporanDAO {

    //Menghitung total pendapatan dari transaksi yang sudah lunas.
    public double getTotalPendapatan() throws SQLException {

        String sql = """
                SELECT COALESCE(SUM(total), 0) AS total_pendapatan
                FROM transaksi
                WHERE status_pembayaran = 'Lunas'
                AND status_transaksi != 'Dibatalkan'
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {
            if (result.next()) {
                return result.getDouble("total_pendapatan");
            }
        }

        return 0;
    }

    //Menghitung jumlah seluruh transaksi.
    public int getJumlahTransaksi() throws SQLException {

        String sql = """
                SELECT COUNT(*) AS jumlah_transaksi
                FROM transaksi
                WHERE status_transaksi != 'Dibatalkan'
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {
            if (result.next()) {
                return result.getInt("jumlah_transaksi");
            }
        }

        return 0;
    }

    //Menghitung jumlah pelanggan yang terdaftar.
    public int getJumlahPelanggan() throws SQLException {

        String sql = """
                SELECT COUNT(*) AS jumlah_pelanggan
                FROM pelanggan
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {
            if (result.next()) {
                return result.getInt("jumlah_pelanggan");
            }
        }

        return 0;
    }

    //Menghitung jumlah barang yang tersedia.
    public int getJumlahBarang() throws SQLException {

        String sql = """
                SELECT COUNT(*) AS jumlah_barang
                FROM barang
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {
            if (result.next()) {
                return result.getInt("jumlah_barang");
            }
        }

        return 0;
    }

    //Mengambil daftar barang terlaris berdasarkan jumlah terjual.
    public List<String[]> getBarangTerlaris() throws SQLException {

        List<String[]> daftarBarang = new ArrayList<>();

        String sql = """
                SELECT
                    b.id_barang,
                    b.nama_barang,
                    SUM(dt.jumlah) AS total_terjual,
                    SUM(dt.subtotal) AS total_pendapatan
                FROM detail_transaksi dt
                JOIN transaksi t
                    ON dt.id_transaksi = t.id_transaksi
                JOIN barang b
                    ON dt.id_barang = b.id_barang
                WHERE t.status_pembayaran = 'Lunas'
                AND t.status_transaksi != 'Dibatalkan'
                GROUP BY b.id_barang, b.nama_barang
                ORDER BY total_terjual DESC
                LIMIT 5
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {
            while (result.next()) {
                daftarBarang.add(new String[] {
                    String.valueOf(result.getInt("id_barang")),
                    result.getString("nama_barang"),
                    String.valueOf(result.getInt("total_terjual")),
                    String.valueOf(
                        result.getDouble("total_pendapatan")
                    )
                });
            }
        }

        return daftarBarang;
    }

    //Mengambil laporan transaksi berdasarkan rentang tanggal.
    public List<String[]> getLaporanPeriode(
            String tanggalAwal,
            String tanggalAkhir) throws SQLException {

        List<String[]> daftarTransaksi = new ArrayList<>();

        String sql = """
                SELECT
                    t.id_transaksi,
                    t.tanggal,
                    p.nama_pelanggan,
                    t.metode_pembayaran,
                    t.total,
                    t.status_pembayaran,
                    t.status_transaksi
                FROM transaksi t
                JOIN pelanggan p
                    ON t.id_pelanggan = p.id_pelanggan
                WHERE DATE(t.tanggal) BETWEEN ? AND ?
                ORDER BY t.tanggal DESC
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, tanggalAwal);
            statement.setString(2, tanggalAkhir);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    daftarTransaksi.add(new String[] {
                        String.valueOf(
                            result.getInt("id_transaksi")
                        ),
                        String.valueOf(
                            result.getTimestamp("tanggal")
                        ),
                        result.getString("nama_pelanggan"),
                        result.getString("metode_pembayaran"),
                        String.valueOf(result.getDouble("total")),
                        result.getString("status_pembayaran"),
                        result.getString("status_transaksi")
                    });
                }
            }
        }

        return daftarTransaksi;
    }
}