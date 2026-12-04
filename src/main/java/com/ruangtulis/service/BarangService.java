package com.ruangtulis.service;

import java.sql.SQLException;
import java.util.List;

import com.ruangtulis.dao.BarangDAO;
import com.ruangtulis.model.Barang;

//Class BarangService mengatur proses pengelolaan barang.
public class BarangService {

    private BarangDAO barangDAO;

    //Menghubungkan BarangService dengan BarangDAO.
    public BarangService() {
        this.barangDAO = new BarangDAO();
    }

    //Mengambil seluruh barang dari database.
    public List<Barang> getSemuaBarang() throws SQLException {
        return barangDAO.getSemuaBarang();
    }

    //Mencari barang berdasarkan ID.
    public Barang cariBarang(int idBarang) throws SQLException {

        if (idBarang <= 0) {
            return null;
        }

        return barangDAO.cariBerdasarkanId(idBarang);
    }

    //Menambahkan barang baru.
    public boolean tambahBarang(Barang barang) throws SQLException {

        if (barang == null
                || barang.getNamaBarang() == null
                || barang.getNamaBarang().isBlank()
                || barang.getHarga() <= 0
                || barang.getStok() < 0) {
            return false;
        }

        return barangDAO.tambahBarang(barang);
    }

    //Memperbarui data barang.
    public boolean updateBarang(Barang barang) throws SQLException {

        if (barang == null
                || barang.getIdBarang() <= 0
                || barang.getNamaBarang() == null
                || barang.getNamaBarang().isBlank()
                || barang.getHarga() <= 0
                || barang.getStok() < 0) {
            return false;
        }

        return barangDAO.updateBarang(barang);
    }

    //Menghapus barang berdasarkan ID.
    public boolean hapusBarang(int idBarang) throws SQLException {

        if (idBarang <= 0) {
            return false;
        }

        return barangDAO.hapusBarang(idBarang);
    }
}