package com.ruangtulis.service;

import java.sql.SQLException;
import java.util.List;

import com.ruangtulis.dao.LaporanDAO;

//Class LaporanService mengatur pengambilan data laporan penjualan.
public class LaporanService {

    private LaporanDAO laporanDAO;

    //Menghubungkan LaporanService dengan LaporanDAO.
    public LaporanService() {
        this.laporanDAO = new LaporanDAO();
    }

    //Mengambil total pendapatan penjualan.
    public double getTotalPendapatan() throws SQLException {
        return laporanDAO.getTotalPendapatan();
    }

    //Mengambil jumlah transaksi.
    public int getJumlahTransaksi() throws SQLException {
        return laporanDAO.getJumlahTransaksi();
    }

    //Mengambil jumlah pelanggan terdaftar.
    public int getJumlahPelanggan() throws SQLException {
        return laporanDAO.getJumlahPelanggan();
    }

    //Mengambil jumlah jenis barang.
    public int getJumlahBarang() throws SQLException {
        return laporanDAO.getJumlahBarang();
    }

    //Mengambil daftar lima barang terlaris.
    public List<String[]> getBarangTerlaris() throws SQLException {
        return laporanDAO.getBarangTerlaris();
    }

    //Mengambil laporan transaksi berdasarkan periode tanggal.
    public List<String[]> getLaporanPeriode(
            String tanggalAwal,
            String tanggalAkhir) throws SQLException {

        if (tanggalAwal == null || tanggalAkhir == null
                || tanggalAwal.isBlank() || tanggalAkhir.isBlank()
                || tanggalAwal.compareTo(tanggalAkhir) > 0) {
            return List.of();
        }

        return laporanDAO.getLaporanPeriode(
            tanggalAwal,
            tanggalAkhir
        );
    }
}