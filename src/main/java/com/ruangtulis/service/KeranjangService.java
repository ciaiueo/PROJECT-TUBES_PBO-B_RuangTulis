package com.ruangtulis.service;

import java.sql.SQLException;

import com.ruangtulis.dao.KeranjangDAO;
import com.ruangtulis.model.Barang;
import com.ruangtulis.model.Keranjang;

//Class KeranjangService mengatur proses keranjang belanja.
public class KeranjangService {

    private KeranjangDAO keranjangDAO;

    //Menghubungkan KeranjangService dengan KeranjangDAO.
    public KeranjangService() {
        this.keranjangDAO = new KeranjangDAO();
    }

    //Mengambil keranjang milik pelanggan.
    public Keranjang getKeranjang(int idPelanggan)
            throws SQLException {

        if (idPelanggan <= 0) {
            return null;
        }

        return keranjangDAO.getKeranjang(idPelanggan);
    }

    //Menambahkan barang ke keranjang.
    public boolean tambahBarang(
            int idKeranjang,
            Barang barang,
            int jumlah) throws SQLException {

        if (idKeranjang <= 0 || barang == null || jumlah <= 0) {
            return false;
        }

        if (barang.getStok() < jumlah) {
            return false;
        }

        return keranjangDAO.tambahBarang(
            idKeranjang,
            barang.getIdBarang(),
            jumlah
        );
    }

    //Mengubah jumlah barang dalam keranjang.
    public boolean updateJumlah(
            int idDetailKeranjang,
            int jumlah) throws SQLException {

        if (idDetailKeranjang <= 0 || jumlah <= 0) {
            return false;
        }

        return keranjangDAO.updateJumlah(
            idDetailKeranjang,
            jumlah
        );
    }

    //Menghapus satu barang dari keranjang.
    public boolean hapusBarang(int idDetailKeranjang)
            throws SQLException {

        if (idDetailKeranjang <= 0) {
            return false;
        }

        return keranjangDAO.hapusBarang(idDetailKeranjang);
    }

    //Menghapus seluruh barang dari keranjang.
    public boolean kosongkanKeranjang(int idKeranjang)
            throws SQLException {

        if (idKeranjang <= 0) {
            return false;
        }

        return keranjangDAO.kosongkanKeranjang(idKeranjang);
    }

    //Menghitung total harga seluruh barang dalam keranjang.
    public double hitungTotal(Keranjang keranjang) {

        if (keranjang == null) {
            return 0;
        }

        return keranjang.hitungTotal();
    }
}