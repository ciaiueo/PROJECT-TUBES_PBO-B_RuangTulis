package com.ruangtulis.model;

//CLASS - Class untuk menyimpan rincian barang, jumlah, dan harga satuan pada suatu transaksi.
public class DetailTransaksi {

    private int idDetailTransaksi;
    private int idTransaksi;
    private Barang barang;
    private int jumlah;
    private double hargaSatuan;

    //CONSTRUCTOR - Mengisi data rincian barang transaksi saat objek DetailTransaksi dibuat.
    public DetailTransaksi(int idDetailTransaksi, int idTransaksi, Barang barang, int jumlah, double hargaSatuan) {

        this.idDetailTransaksi = idDetailTransaksi;
        this.idTransaksi = idTransaksi;
        this.barang = barang;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
    }

    public int getIdDetailTransaksi() {
        return idDetailTransaksi;
    }

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public Barang getBarang() {
        return barang;
    }

    public int getJumlah() {
        return jumlah;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public double hitungSubtotal() {
        return hargaSatuan * jumlah;
    }
}