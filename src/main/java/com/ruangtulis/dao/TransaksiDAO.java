package com.ruangtulis.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.ruangtulis.database.Database;
import com.ruangtulis.model.DetailKeranjang;

//Class TransaksiDAO digunakan untuk mengelola transaksi penjualan.
public class TransaksiDAO {

    //Menyimpan transaksi beserta detail barang yang dibeli.
    public int simpanTransaksi(
            int idPelanggan,
            Integer idAdmin,
            String metodePembayaran,
            double uangDiterima,
            String buktiTransfer,
            List<DetailKeranjang> daftarBarang) throws SQLException {

        if (daftarBarang == null || daftarBarang.isEmpty()) {
            throw new SQLException("Keranjang masih kosong.");
        }

        if (!metodePembayaran.equals("Tunai")
                && !metodePembayaran.equals("Transfer")) {
            throw new SQLException("Metode pembayaran tidak valid.");
        }

        if (metodePembayaran.equals("Transfer")
                && (buktiTransfer == null || buktiTransfer.isBlank())) {
            throw new SQLException("Bukti transfer belum tersedia.");
        }

        String sqlTransaksi = """
                INSERT INTO transaksi (
                    id_admin,
                    id_pelanggan,
                    tanggal,
                    total,
                    metode_pembayaran,
                    status_pembayaran,
                    status_transaksi,
                    bukti_transfer,
                    bayar,
                    kembalian
                )
                VALUES (?, ?, NOW(), ?, ?, ?, 'Diproses', ?, ?, ?)
                """;

        String sqlDetail = """
                INSERT INTO detail_transaksi (
                    id_transaksi,
                    id_barang,
                    jumlah,
                    harga_satuan,
                    subtotal
                )
                VALUES (?, ?, ?, ?, ?)
                """;

        String sqlStok = """
                UPDATE barang
                SET stok = stok - ?
                WHERE id_barang = ? AND stok >= ?
                """;

        try (Connection connection = Database.getConnection()) {

            connection.setAutoCommit(false);

            try {
                double total = 0;

                //Memeriksa stok dan menghitung total belanja.
                for (DetailKeranjang detail : daftarBarang) {

                    if (detail.getJumlah() <= 0) {
                        throw new SQLException("Jumlah barang tidak valid.");
                    }

                    int idBarang = detail.getBarang().getIdBarang();

                    String sqlCekStok = """
                            SELECT harga, stok
                            FROM barang
                            WHERE id_barang = ?
                            FOR UPDATE
                            """;

                    try (PreparedStatement cek =
                            connection.prepareStatement(sqlCekStok)) {

                        cek.setInt(1, idBarang);

                        try (ResultSet result = cek.executeQuery()) {

                            if (!result.next()) {
                                throw new SQLException(
                                    "Barang tidak ditemukan."
                                );
                            }

                            double harga = result.getDouble("harga");
                            int stok = result.getInt("stok");

                            if (stok < detail.getJumlah()) {
                                throw new SQLException(
                                    "Stok barang tidak mencukupi."
                                );
                            }

                            total += harga * detail.getJumlah();
                        }
                    }
                }

                double bayar = 0;
                double kembalian = 0;
                String statusPembayaran;

                if (metodePembayaran.equals("Tunai")) {

                    if (uangDiterima < total) {
                        throw new SQLException(
                            "Uang pembayaran tidak mencukupi."
                        );
                    }

                    bayar = uangDiterima;
                    kembalian = uangDiterima - total;
                    statusPembayaran = "Lunas";

                } else {
                    statusPembayaran = "Menunggu";
                }

                //Menyimpan data utama transaksi.
                int idTransaksi;

                try (PreparedStatement statement =
                        connection.prepareStatement(
                            sqlTransaksi,
                            Statement.RETURN_GENERATED_KEYS
                        )) {

                    if (idAdmin == null) {
                        statement.setNull(1, Types.INTEGER);
                    } else {
                        statement.setInt(1, idAdmin);
                    }

                    statement.setInt(2, idPelanggan);
                    statement.setDouble(3, total);
                    statement.setString(4, metodePembayaran);
                    statement.setString(5, statusPembayaran);
                    statement.setString(6, buktiTransfer);
                    statement.setDouble(7, bayar);
                    statement.setDouble(8, kembalian);

                    statement.executeUpdate();

                    try (ResultSet keys =
                            statement.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                "ID transaksi gagal dibuat."
                            );
                        }

                        idTransaksi = keys.getInt(1);
                    }
                }

                //Menyimpan detail transaksi dan mengurangi stok.
                try (
                    PreparedStatement detailStatement =
                        connection.prepareStatement(sqlDetail);
                    PreparedStatement stokStatement =
                        connection.prepareStatement(sqlStok)
                ) {

                    for (DetailKeranjang detail : daftarBarang) {

                        int idBarang = detail.getBarang().getIdBarang();
                        int jumlah = detail.getJumlah();

                        double harga = 0;

                        String sqlHarga = """
                                SELECT harga
                                FROM barang
                                WHERE id_barang = ?
                                """;

                        try (PreparedStatement hargaStatement =
                                connection.prepareStatement(sqlHarga)) {

                            hargaStatement.setInt(1, idBarang);

                            try (ResultSet result =
                                    hargaStatement.executeQuery()) {

                                if (result.next()) {
                                    harga = result.getDouble("harga");
                                }
                            }
                        }

                        double subtotal = harga * jumlah;

                        detailStatement.setInt(1, idTransaksi);
                        detailStatement.setInt(2, idBarang);
                        detailStatement.setInt(3, jumlah);
                        detailStatement.setDouble(4, harga);
                        detailStatement.setDouble(5, subtotal);
                        detailStatement.addBatch();

                        stokStatement.setInt(1, jumlah);
                        stokStatement.setInt(2, idBarang);
                        stokStatement.setInt(3, jumlah);

                        if (stokStatement.executeUpdate() == 0) {
                            throw new SQLException(
                                "Stok barang berubah atau tidak mencukupi."
                            );
                        }
                    }

                    detailStatement.executeBatch();
                }

                connection.commit();
                return idTransaksi;

            } catch (SQLException e) {
                connection.rollback();
                throw e;

            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    //Mengambil riwayat transaksi milik pelanggan.
    public List<String[]> getRiwayatTransaksi(int idPelanggan)
            throws SQLException {

        List<String[]> daftarTransaksi =
                new java.util.ArrayList<>();

        String sql = """
                SELECT
                    id_transaksi,
                    tanggal,
                    total,
                    metode_pembayaran,
                    status_pembayaran,
                    status_transaksi
                FROM transaksi
                WHERE id_pelanggan = ?
                ORDER BY tanggal DESC
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, idPelanggan);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    daftarTransaksi.add(new String[] {
                        String.valueOf(
                            result.getInt("id_transaksi")
                        ),
                        String.valueOf(
                            result.getTimestamp("tanggal")
                        ),
                        String.valueOf(
                            result.getDouble("total")
                        ),
                        result.getString("metode_pembayaran"),
                        result.getString("status_pembayaran"),
                        result.getString("status_transaksi")
                    });
                }
            }
        }

        return daftarTransaksi;
    }

    //Memperbarui status pembayaran transaksi.
    public boolean updateStatusPembayaran(
            int idTransaksi,
            String statusPembayaran,
            int idAdmin) throws SQLException {

        String sql = """
                UPDATE transaksi
                SET status_pembayaran = ?, id_admin = ?
                WHERE id_transaksi = ?
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, statusPembayaran);
            statement.setInt(2, idAdmin);
            statement.setInt(3, idTransaksi);

            return statement.executeUpdate() > 0;
        }
    }

    //Memperbarui status proses transaksi.
    public boolean updateStatusTransaksi(
            int idTransaksi,
            String statusTransaksi) throws SQLException {

        String sql = """
                UPDATE transaksi
                SET status_transaksi = ?
                WHERE id_transaksi = ?
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, statusTransaksi);
            statement.setInt(2, idTransaksi);

            return statement.executeUpdate() > 0;
        }
    }

    //Mengambil seluruh transaksi untuk ditampilkan pada halaman Admin.
    public List<String[]> getSemuaTransaksi() throws SQLException {
        
        List<String[]> daftarTransaksi = new ArrayList<>();
        
        String sql = """
        SELECT
        t.id_transaksi,
        p.nama_pelanggan,
        t.tanggal,
        t.total,
        t.metode_pembayaran,
        t.status_pembayaran,
        t.status_transaksi,
        t.bukti_transfer
        FROM transaksi t
        JOIN pelanggan p
        ON t.id_pelanggan = p.id_pelanggan
        ORDER BY t.tanggal DESC
        """;
        
        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {
            
            while (result.next()) {
                String[] data = {
                    String.valueOf(result.getInt("id_transaksi")),
                    result.getString("nama_pelanggan"),
                    result.getString("tanggal"),
                    String.valueOf(result.getDouble("total")),
                    result.getString("metode_pembayaran"),
                    result.getString("status_pembayaran"),
                    result.getString("status_transaksi"),
                    result.getString("bukti_transfer")
                };
                
                daftarTransaksi.add(data);
            }
        }
        
        return daftarTransaksi;
    }
}