package com.atkstore.model;

/**
 * Entitas DetailTransaksi sesuai tabel `detail_transaksi`.
 * Menerapkan Association dengan class Barang.
 */
public class DetailTransaksi {

    private int idDetail;
    private int idTransaksi;
    private Barang barang;
    private int jumlah;
    private double hargaSatuan;
    private double subtotal;

    public DetailTransaksi() {
    }

    public DetailTransaksi(int idDetail, int idTransaksi, Barang barang, int jumlah, double hargaSatuan) {
        this.idDetail = idDetail;
        this.idTransaksi = idTransaksi;
        this.barang = barang;
        setJumlah(jumlah);
        this.hargaSatuan = hargaSatuan;
        this.subtotal = hitungSubtotal();
    }

    public double hitungSubtotal() {
        return this.hargaSatuan * this.jumlah;
    }

    public int getIdDetail() {
        return idDetail;
    }

    public void setIdDetail(int idDetail) {
        this.idDetail = idDetail;
    }

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(int idTransaksi) {
        this.idTransaksi = idTransaksi;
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
        this.subtotal = hitungSubtotal();
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(double hargaSatuan) {
        if (hargaSatuan < 0) {
            throw new IllegalArgumentException("Harga satuan tidak boleh negatif.");
        }
        this.hargaSatuan = hargaSatuan;
        this.subtotal = hitungSubtotal();
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public String getNamaBarang() {
        return barang != null ? barang.getNamaBarang() : "-";
    }
}
