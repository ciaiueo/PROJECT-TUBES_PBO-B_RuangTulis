package com.ruangtulis.service;

import java.sql.SQLException;
import java.util.List;

import com.ruangtulis.dao.TransaksiDAO;
import com.ruangtulis.model.DetailKeranjang;
import com.ruangtulis.model.Pembayaran;
import com.ruangtulis.model.PembayaranTransfer;
import com.ruangtulis.model.PembayaranTunai;

//Class TransaksiService mengatur proses transaksi pelanggan.
public class TransaksiService {

    private TransaksiDAO transaksiDAO;

    //Menghubungkan TransaksiService dengan TransaksiDAO.
    public TransaksiService() {
        this.transaksiDAO = new TransaksiDAO();
    }

    //Memproses checkout dengan pembayaran tunai.
    public int checkoutTunai(
            int idPelanggan,
            double uangDiterima,
            List<DetailKeranjang> daftarBarang) throws SQLException {

        if (idPelanggan <= 0 || daftarBarang == null
                || daftarBarang.isEmpty()) {
            return -1;
        }

        double total = hitungTotal(daftarBarang);

        //INTERFACE - Variabel bertipe interface Pembayaran menampung objek PembayaranTunai.
        Pembayaran pembayaran = new PembayaranTunai(uangDiterima);

        // POLYMORPHISM - Memanggil prosesPembayaran() sesuai implementasi objek PembayaranTunai yang digunakan.
        if (!pembayaran.prosesPembayaran(total)) {
            return -1;
        }

        return transaksiDAO.simpanTransaksi(
            idPelanggan,
            null,
            pembayaran.getNamaMetode(),
            uangDiterima,
            null,
            daftarBarang
        );
    }

    //Memproses checkout dengan pembayaran transfer bank.
    public int checkoutTransfer(
            int idPelanggan,
            String buktiTransfer,
            List<DetailKeranjang> daftarBarang) throws SQLException {

        if (idPelanggan <= 0 || daftarBarang == null
                || daftarBarang.isEmpty()) {
            return -1;
        }

        double total = hitungTotal(daftarBarang);

        // INTERFACE - Variabel bertipe interface Pembayaran menampung objek PembayaranTransfer.
        Pembayaran pembayaran = new PembayaranTransfer(buktiTransfer);

        // POLYMORPHISM - Memanggil prosesPembayaran() sesuai implementasi objek PembayaranTransfer yang digunakan.
        if (!pembayaran.prosesPembayaran(total)) {
            return -1;
        }

        return transaksiDAO.simpanTransaksi(
            idPelanggan,
            null,
            pembayaran.getNamaMetode(),
            0,
            buktiTransfer,
            daftarBarang
        );
    }

    //Menghitung total belanja berdasarkan daftar barang.
    private double hitungTotal(List<DetailKeranjang> daftarBarang) {

        double total = 0;

        for (DetailKeranjang detail : daftarBarang) {
            total += detail.hitungSubtotal();
        }

        return total;
    }

    //Mengambil riwayat transaksi pelanggan.
    public List<String[]> getRiwayatTransaksi(int idPelanggan)
            throws SQLException {

        if (idPelanggan <= 0) {
            return List.of();
        }

        return transaksiDAO.getRiwayatTransaksi(idPelanggan);
    }

    //Memverifikasi pembayaran oleh Admin.
    public boolean verifikasiPembayaran(
            int idTransaksi,
            String statusPembayaran,
            int idAdmin) throws SQLException {

        if (idTransaksi <= 0 || idAdmin <= 0
                || (!"Lunas".equals(statusPembayaran)
                && !"Ditolak".equals(statusPembayaran))) {
            return false;
        }

        return transaksiDAO.updateStatusPembayaran(
            idTransaksi,
            statusPembayaran,
            idAdmin
        );
    }

    //Memperbarui status proses transaksi.
    public boolean updateStatusTransaksi(
            int idTransaksi,
            String statusTransaksi) throws SQLException {

        if (idTransaksi <= 0
                || (!"Diproses".equals(statusTransaksi)
                && !"Selesai".equals(statusTransaksi)
                && !"Dibatalkan".equals(statusTransaksi))) {
            return false;
        }

        return transaksiDAO.updateStatusTransaksi(
            idTransaksi,
            statusTransaksi
        );
    }
}