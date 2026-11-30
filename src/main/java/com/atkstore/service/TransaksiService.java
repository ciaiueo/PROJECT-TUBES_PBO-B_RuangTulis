package com.atkstore.service;

import com.atkstore.database.DatabaseConnection;
import com.atkstore.model.Admin;
import com.atkstore.model.Barang;
import com.atkstore.model.DetailTransaksi;
import com.atkstore.model.Pelanggan;
import com.atkstore.model.Pembayaran;
import com.atkstore.model.PembayaranTunai;
import com.atkstore.model.Transaksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Layanan checkout, transaksi, pembayaran, verifikasi admin, riwayat, dan laporan penjualan.
 * Menggunakan JDBC Transaction (commit/rollback) agar proses checkout dan verifikasi konsisten.
 */
public class TransaksiService {

    public static class DashboardSummary {
        public final int jumlahBarang;
        public final int jumlahPelanggan;
        public final int jumlahTransaksi;
        public final double totalPenjualan;

        public DashboardSummary(int jumlahBarang, int jumlahPelanggan, int jumlahTransaksi, double totalPenjualan) {
            this.jumlahBarang = jumlahBarang;
            this.jumlahPelanggan = jumlahPelanggan;
            this.jumlahTransaksi = jumlahTransaksi;
            this.totalPenjualan = totalPenjualan;
        }
    }

    public Transaksi checkout(Pelanggan pelanggan, Pembayaran metodePembayaran, String buktiTransfer)
            throws SQLException {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pelanggan tidak valid.");
        }
        if (metodePembayaran == null) {
            throw new IllegalArgumentException("Metode pembayaran harus dipilih.");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Ambil id_keranjang pelanggan
                Integer idKeranjang = null;
                String kSql = "SELECT id_keranjang FROM keranjang WHERE id_pelanggan = ? ORDER BY id_keranjang DESC LIMIT 1";
                try (PreparedStatement kPs = conn.prepareStatement(kSql)) {
                    kPs.setInt(1, pelanggan.getIdPelanggan());
                    try (ResultSet rs = kPs.executeQuery()) {
                        if (rs.next()) {
                            idKeranjang = rs.getInt("id_keranjang");
                        }
                    }
                }
                if (idKeranjang == null) {
                    throw new IllegalStateException("Keranjang belanja masih kosong.");
                }

                // 2. Ambil item keranjang dan kunci stok barang (FOR UPDATE)
                String itemSql = "SELECT dk.id_barang, dk.jumlah, b.nama_barang, b.harga, b.stok, b.gambar "
                        + "FROM detail_keranjang dk "
                        + "JOIN barang b ON dk.id_barang = b.id_barang "
                        + "WHERE dk.id_keranjang = ? FOR UPDATE";

                Transaksi transaksi = new Transaksi();
                transaksi.setPelanggan(pelanggan);
                transaksi.setTanggal(LocalDateTime.now());

                try (PreparedStatement itemPs = conn.prepareStatement(itemSql)) {
                    itemPs.setInt(1, idKeranjang);
                    try (ResultSet rs = itemPs.executeQuery()) {
                        while (rs.next()) {
                            int idBarang = rs.getInt("id_barang");
                            int jumlah = rs.getInt("jumlah");
                            String namaBarang = rs.getString("nama_barang");
                            double harga = rs.getDouble("harga");
                            int stok = rs.getInt("stok");
                            String gambar = rs.getString("gambar");

                            if (jumlah <= 0) {
                                throw new IllegalStateException("Jumlah barang '" + namaBarang + "' tidak valid.");
                            }
                            if (stok < jumlah) {
                                throw new IllegalStateException("Stok '" + namaBarang + "' tidak mencukupi (tersisa " + stok + ").");
                            }

                            Barang barang = new Barang(idBarang, namaBarang, harga, stok, gambar);
                            DetailTransaksi detail = new DetailTransaksi(0, 0, barang, jumlah, harga);
                            transaksi.tambahDetail(detail);
                        }
                    }
                }

                if (transaksi.getDetails().isEmpty()) {
                    throw new IllegalStateException("Keranjang belanja masih kosong.");
                }

                // 3. Hitung total & proses metode pembayaran melalui interface Pembayaran
                transaksi.hitungTotalDariDetail();
                metodePembayaran.prosesPembayaran(transaksi, 0, buktiTransfer);

                // 4. Simpan header transaksi
                String insTrxSql = "INSERT INTO transaksi (id_admin, id_pelanggan, tanggal, total, metode_pembayaran, "
                        + "status_pembayaran, status_transaksi, bukti_transfer, bayar, kembalian) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                int idTransaksi;
                try (PreparedStatement trxPs = conn.prepareStatement(insTrxSql, Statement.RETURN_GENERATED_KEYS)) {
                    trxPs.setNull(1, Types.INTEGER);
                    trxPs.setInt(2, pelanggan.getIdPelanggan());
                    trxPs.setTimestamp(3, Timestamp.valueOf(transaksi.getTanggal()));
                    trxPs.setDouble(4, transaksi.getTotal());
                    trxPs.setString(5, transaksi.getMetodePembayaran());
                    trxPs.setString(6, transaksi.getStatusPembayaran());
                    trxPs.setString(7, transaksi.getStatusTransaksi());
                    if (transaksi.getBuktiTransfer() != null) {
                        trxPs.setString(8, transaksi.getBuktiTransfer());
                    } else {
                        trxPs.setNull(8, Types.VARCHAR);
                    }
                    trxPs.setDouble(9, transaksi.getBayar());
                    trxPs.setDouble(10, transaksi.getKembalian());
                    trxPs.executeUpdate();

                    try (ResultSet keys = trxPs.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Gagal menyimpan transaksi.");
                        }
                        idTransaksi = keys.getInt(1);
                        transaksi.setIdTransaksi(idTransaksi);
                    }
                }

                // 5. Simpan detail transaksi & kurangi stok barang secara aman
                String insDetailSql = "INSERT INTO detail_transaksi (id_transaksi, id_barang, jumlah, harga_satuan, subtotal) "
                        + "VALUES (?, ?, ?, ?, ?)";
                String updStokSql = "UPDATE barang SET stok = stok - ? WHERE id_barang = ? AND stok >= ?";

                try (PreparedStatement detPs = conn.prepareStatement(insDetailSql);
                     PreparedStatement stokPs = conn.prepareStatement(updStokSql)) {
                    for (DetailTransaksi d : transaksi.getDetails()) {
                        d.setIdTransaksi(idTransaksi);

                        detPs.setInt(1, idTransaksi);
                        detPs.setInt(2, d.getBarang().getIdBarang());
                        detPs.setInt(3, d.getJumlah());
                        detPs.setDouble(4, d.getHargaSatuan());
                        detPs.setDouble(5, d.getSubtotal());
                        detPs.addBatch();

                        stokPs.setInt(1, d.getJumlah());
                        stokPs.setInt(2, d.getBarang().getIdBarang());
                        stokPs.setInt(3, d.getJumlah());
                        int affected = stokPs.executeUpdate();
                        if (affected == 0) {
                            throw new IllegalStateException("Stok '" + d.getNamaBarang() + "' berubah saat checkout.");
                        }
                    }
                    detPs.executeBatch();
                }

                // 6. Kosongkan detail keranjang setelah checkout berhasil
                String clearSql = "DELETE FROM detail_keranjang WHERE id_keranjang = ?";
                try (PreparedStatement clearPs = conn.prepareStatement(clearSql)) {
                    clearPs.setInt(1, idKeranjang);
                    clearPs.executeUpdate();
                }

                conn.commit();
                return transaksi;
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof SQLException sqlEx) {
                    throw sqlEx;
                }
                if (e instanceof RuntimeException runEx) {
                    throw runEx;
                }
                throw new SQLException(e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public Transaksi konfirmasiPembayaranTunai(int idTransaksi, Admin admin, double jumlahUangDiterima)
            throws SQLException {
        if (admin == null) {
            throw new IllegalArgumentException("Admin tidak valid.");
        }
        Transaksi trx = findById(idTransaksi);
        if (trx == null) {
            throw new IllegalArgumentException("Transaksi tidak ditemukan.");
        }
        if (!"Tunai".equalsIgnoreCase(trx.getMetodePembayaran())) {
            throw new IllegalStateException("Transaksi ini bukan pembayaran Tunai.");
        }
        if ("Lunas".equalsIgnoreCase(trx.getStatusPembayaran())) {
            throw new IllegalStateException("Transaksi ini sudah berstatus Lunas.");
        }
        if (jumlahUangDiterima <= 0) {
            throw new IllegalArgumentException("Jumlah uang yang diterima harus lebih dari nol.");
        }

        PembayaranTunai pembayaranTunai = new PembayaranTunai();
        pembayaranTunai.prosesPembayaran(trx, jumlahUangDiterima, null);
        trx.setAdmin(admin);

        String sql = "UPDATE transaksi SET id_admin = ?, bayar = ?, kembalian = ?, "
                + "status_pembayaran = 'Lunas', status_transaksi = 'Selesai' WHERE id_transaksi = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, admin.getIdUser());
            ps.setDouble(2, trx.getBayar());
            ps.setDouble(3, trx.getKembalian());
            ps.setInt(4, idTransaksi);
            ps.executeUpdate();
        }
        return trx;
    }

    public void verifikasiPembayaranTransfer(int idTransaksi, Admin admin, boolean diterima) throws SQLException {
        if (admin == null) {
            throw new IllegalArgumentException("Admin tidak valid.");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Transaksi trx = findByIdInternal(conn, idTransaksi);
                if (trx == null) {
                    throw new IllegalArgumentException("Transaksi tidak ditemukan.");
                }
                if ("Lunas".equalsIgnoreCase(trx.getStatusPembayaran())
                        || "Ditolak".equalsIgnoreCase(trx.getStatusPembayaran())) {
                    throw new IllegalStateException("Pembayaran transaksi ini sudah diverifikasi sebelumnya.");
                }

                if (diterima) {
                    String sql = "UPDATE transaksi SET id_admin = ?, metode_pembayaran = 'Transfer', "
                            + "status_pembayaran = 'Lunas', status_transaksi = 'Selesai', bayar = total, kembalian = 0 "
                            + "WHERE id_transaksi = ?";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setInt(1, admin.getIdUser());
                        ps.setInt(2, idTransaksi);
                        ps.executeUpdate();
                    }
                } else {
                    String sql = "UPDATE transaksi SET id_admin = ?, metode_pembayaran = 'Transfer', "
                            + "status_pembayaran = 'Ditolak', status_transaksi = 'Dibatalkan' "
                            + "WHERE id_transaksi = ?";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setInt(1, admin.getIdUser());
                        ps.setInt(2, idTransaksi);
                        ps.executeUpdate();
                    }

                    // Kembalikan stok barang karena transaksi dibatalkan/ditolak
                    List<DetailTransaksi> details = findDetailsInternal(conn, idTransaksi);
                    String restoreSql = "UPDATE barang SET stok = stok + ? WHERE id_barang = ?";
                    try (PreparedStatement rPs = conn.prepareStatement(restoreSql)) {
                        for (DetailTransaksi d : details) {
                            rPs.setInt(1, d.getJumlah());
                            rPs.setInt(2, d.getBarang().getIdBarang());
                            rPs.addBatch();
                        }
                        rPs.executeBatch();
                    }
                }
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof SQLException sqlEx) {
                    throw sqlEx;
                }
                if (e instanceof RuntimeException runEx) {
                    throw runEx;
                }
                throw new SQLException(e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public Transaksi findById(int idTransaksi) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return findByIdInternal(conn, idTransaksi);
        }
    }

    public List<Transaksi> findAll() throws SQLException {
        return queryTransaksi(null, null, null);
    }

    public List<Transaksi> findRecent(int limit) throws SQLException {
        List<Transaksi> all = findAll();
        if (all.size() <= limit) {
            return all;
        }
        return new ArrayList<>(all.subList(0, limit));
    }

    public List<Transaksi> findByPelanggan(int idPelanggan) throws SQLException {
        return queryTransaksi(idPelanggan, null, null);
    }

    public List<Transaksi> findByDateRange(LocalDate start, LocalDate end) throws SQLException {
        return queryTransaksi(null, start, end);
    }

    public List<DetailTransaksi> findDetailsByTransaksi(int idTransaksi) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return findDetailsInternal(conn, idTransaksi);
        }
    }

    public List<Transaksi.RekapPenjualan> getRekapPenjualan(LocalDate start, LocalDate end) throws SQLException {
        List<Transaksi.RekapPenjualan> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT b.id_barang, b.nama_barang, SUM(dt.jumlah) AS total_terjual, SUM(dt.subtotal) AS total_pendapatan "
                        + "FROM detail_transaksi dt "
                        + "JOIN transaksi t ON dt.id_transaksi = t.id_transaksi "
                        + "JOIN barang b ON dt.id_barang = b.id_barang "
                        + "WHERE t.status_transaksi <> 'Dibatalkan' "
        );
        if (start != null) {
            sql.append("AND DATE(t.tanggal) >= ? ");
        }
        if (end != null) {
            sql.append("AND DATE(t.tanggal) <= ? ");
        }
        sql.append("GROUP BY b.id_barang, b.nama_barang ORDER BY total_pendapatan DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (start != null) {
                ps.setDate(idx++, java.sql.Date.valueOf(start));
            }
            if (end != null) {
                ps.setDate(idx, java.sql.Date.valueOf(end));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transaksi.RekapPenjualan(
                            rs.getInt("id_barang"),
                            rs.getString("nama_barang"),
                            rs.getInt("total_terjual"),
                            rs.getDouble("total_pendapatan")
                    ));
                }
            }
        }
        return list;
    }

    public DashboardSummary getDashboardSummary() throws SQLException {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM barang) AS jml_barang, "
                + "(SELECT COUNT(*) FROM pelanggan) AS jml_pelanggan, "
                + "(SELECT COUNT(*) FROM transaksi) AS jml_transaksi, "
                + "(SELECT IFNULL(SUM(total), 0) FROM transaksi WHERE status_pembayaran = 'Lunas') AS total_penjualan";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return new DashboardSummary(
                        rs.getInt("jml_barang"),
                        rs.getInt("jml_pelanggan"),
                        rs.getInt("jml_transaksi"),
                        rs.getDouble("total_penjualan")
                );
            }
        }
        return new DashboardSummary(0, 0, 0, 0);
    }

    private Transaksi findByIdInternal(Connection conn, int idTransaksi) throws SQLException {
        String sql = baseTransaksiQuery() + " WHERE t.id_transaksi = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTransaksi);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Transaksi trx = mapTransaksiRow(rs);
                    trx.setDetails(findDetailsInternal(conn, trx.getIdTransaksi()));
                    return trx;
                }
            }
        }
        return null;
    }

    private List<Transaksi> queryTransaksi(Integer idPelanggan, LocalDate start, LocalDate end) throws SQLException {
        List<Transaksi> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(baseTransaksiQuery());
        List<Object> params = new ArrayList<>();
        List<String> clauses = new ArrayList<>();

        if (idPelanggan != null) {
            clauses.add("t.id_pelanggan = ?");
            params.add(idPelanggan);
        }
        if (start != null) {
            clauses.add("DATE(t.tanggal) >= ?");
            params.add(java.sql.Date.valueOf(start));
        }
        if (end != null) {
            clauses.add("DATE(t.tanggal) <= ?");
            params.add(java.sql.Date.valueOf(end));
        }
        if (!clauses.isEmpty()) {
            sql.append(" WHERE ").append(String.join(" AND ", clauses));
        }
        sql.append(" ORDER BY t.tanggal DESC, t.id_transaksi DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaksi trx = mapTransaksiRow(rs);
                    trx.setDetails(findDetailsInternal(conn, trx.getIdTransaksi()));
                    list.add(trx);
                }
            }
        }
        return list;
    }

    private String baseTransaksiQuery() {
        return "SELECT t.id_transaksi, t.id_admin, t.id_pelanggan, t.tanggal, t.total, "
                + "t.metode_pembayaran, t.status_pembayaran, t.status_transaksi, "
                + "t.bukti_transfer, t.bayar, t.kembalian, "
                + "p.id_user AS p_id_user, p.nama_pelanggan, p.no_telepon, "
                + "a.nama AS nama_admin, a.username AS username_admin "
                + "FROM transaksi t "
                + "JOIN pelanggan p ON t.id_pelanggan = p.id_pelanggan "
                + "LEFT JOIN users a ON t.id_admin = a.id_user";
    }

    private Transaksi mapTransaksiRow(ResultSet rs) throws SQLException {
        Transaksi trx = new Transaksi();
        trx.setIdTransaksi(rs.getInt("id_transaksi"));

        int idAdmin = rs.getInt("id_admin");
        if (!rs.wasNull()) {
            trx.setAdmin(new Admin(idAdmin, rs.getString("nama_admin"), rs.getString("username_admin"), ""));
        }

        Pelanggan pel = new Pelanggan(
                rs.getInt("id_pelanggan"),
                rs.getInt("p_id_user"),
                rs.getString("nama_pelanggan"),
                rs.getString("no_telepon"),
                "",
                ""
        );
        trx.setPelanggan(pel);

        Timestamp ts = rs.getTimestamp("tanggal");
        trx.setTanggal(ts != null ? ts.toLocalDateTime() : LocalDateTime.now());
        trx.setTotal(rs.getDouble("total"));

        String bukti = rs.getString("bukti_transfer");
        trx.setBuktiTransfer(bukti);

        String metode = rs.getString("metode_pembayaran");
        String statusBayar = rs.getString("status_pembayaran");
        String statusTrx = rs.getString("status_transaksi");

        // Tangani data contoh yang kolom ENUM-nya kosong ('') di database
        if ((metode == null || metode.isBlank()) && bukti != null && !bukti.isBlank()) {
            metode = "Transfer";
        }
        if (statusBayar == null || statusBayar.isBlank()) {
            statusBayar = "Menunggu";
        }
        if (statusTrx == null || statusTrx.isBlank()) {
            statusTrx = "Diproses";
        }

        trx.setMetodePembayaran(metode);
        trx.setStatusPembayaran(statusBayar);
        trx.setStatusTransaksi(statusTrx);
        trx.setBayar(rs.getDouble("bayar"));
        trx.setKembalian(rs.getDouble("kembalian"));
        return trx;
    }

    private List<DetailTransaksi> findDetailsInternal(Connection conn, int idTransaksi) throws SQLException {
        List<DetailTransaksi> list = new ArrayList<>();
        String sql = "SELECT dt.id_detail, dt.id_transaksi, dt.jumlah, dt.harga_satuan, dt.subtotal, "
                + "b.id_barang, b.nama_barang, b.harga, b.stok, b.gambar "
                + "FROM detail_transaksi dt "
                + "JOIN barang b ON dt.id_barang = b.id_barang "
                + "WHERE dt.id_transaksi = ? ORDER BY dt.id_detail ASC";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTransaksi);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Barang barang = new Barang(
                            rs.getInt("id_barang"),
                            rs.getString("nama_barang"),
                            rs.getDouble("harga"),
                            rs.getInt("stok"),
                            rs.getString("gambar")
                    );
                    DetailTransaksi dt = new DetailTransaksi(
                            rs.getInt("id_detail"),
                            rs.getInt("id_transaksi"),
                            barang,
                            rs.getInt("jumlah"),
                            rs.getDouble("harga_satuan")
                    );
                    dt.setSubtotal(rs.getDouble("subtotal"));
                    list.add(dt);
                }
            }
        }
        return list;
    }
}
