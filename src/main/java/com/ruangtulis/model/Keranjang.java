package com.ruangtulis.model;

import java.util.ArrayList;
import java.util.List;

//CLASS - Class untuk menyimpan daftar item belanja milik satu pelanggan beserta operasi hitungnya.
public class Keranjang {

    private int idKeranjang;
    private int idPelanggan;
    private List<DetailKeranjang> daftarBarang;

    //CONSTRUCTOR - Menginisialisasi id keranjang, id pelanggan, dan list kosong daftarBarang.
    public Keranjang(int idKeranjang, int idPelanggan) {
        this.idKeranjang = idKeranjang;
        this.idPelanggan = idPelanggan;
        this.daftarBarang = new ArrayList<>();
    }

    public int getIdKeranjang() {
        return idKeranjang;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public List<DetailKeranjang> getDaftarBarang() {
        return daftarBarang;
    }

    public void tambahBarang(Barang barang, int jumlah) {

        for (DetailKeranjang detail : daftarBarang) {
            if (detail.getBarang().getIdBarang() == barang.getIdBarang()) {
                detail.setJumlah(detail.getJumlah() + jumlah);
                return;
            }
        }

        DetailKeranjang detailBaru = new DetailKeranjang(
            0, barang, jumlah
        );

        daftarBarang.add(detailBaru);
    }

    public void hapusBarang(int idBarang) {
        daftarBarang.removeIf(
            detail -> detail.getBarang().getIdBarang() == idBarang
        );
    }

    public double hitungTotal() {
        double total = 0;

        for (DetailKeranjang detail : daftarBarang) {
            total += detail.hitungSubtotal();
        }

        return total;
    }

    public void kosongkan() {
        daftarBarang.clear();
    }
}