package com.atkstore.model;

/**
 * Entitas DetailKeranjang sesuai tabel `detail_keranjang`.
 * Menerapkan Association dengan class Barang.
 */
public class DetailKeranjang {

    private int idDetailKeranjang;
    private int idKeranjang;
    private Barang barang;
    private int jumlah;

    public DetailKeranjang() {
    }

    public DetailKeranjang(int idDetailKeranjang, int idKeranjang, Barang barang, int jumlah) {
        this.idDetailKeranjang = idDetailKeranjang;
        this.idKeranjang = idKeranjang;
        this.barang = barang;
        setJumlah(jumlah);
    }

    public double hitungSubtotal() {
        if (this.barang == null) {
            return 0;
        }
        return this.barang.getHarga() * this.jumlah;
    }

    public int getIdDetailKeranjang() {
        return idDetailKeranjang;
    }

    public void setIdDetailKeranjang(int idDetailKeranjang) {
        this.idDetailKeranjang = idDetailKeranjang;
    }

    public int getIdKeranjang() {
        return idKeranjang;
    }

    public void setIdKeranjang(int idKeranjang) {
        this.idKeranjang = idKeranjang;
    }

    public Barang getBarang() {
        return barang;
    }

    public void setBarang(Barang barang) {
        this.barang = barang;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah barang harus lebih dari nol.");
        }
        this.jumlah = jumlah;
    }

    public String getNamaBarang() {
        return barang != null ? barang.getNamaBarang() : "-";
    }

    public double getHargaSatuan() {
        return barang != null ? barang.getHarga() : 0;
    }

    public int getStokTersedia() {
        return barang != null ? barang.getStok() : 0;
    }
}
