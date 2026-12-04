package com.ruangtulis.model;

//CLASS - Class untuk menyimpan satu baris item barang dan jumlahnya di dalam keranjang.
public class DetailKeranjang {

    private int idDetailKeranjang;
    private Barang barang;
    private int jumlah;

    //CONSTRUCTOR - Mengisi id detail, objek Barang, dan jumlah beli saat item keranjang dibuat.
    public DetailKeranjang(int idDetailKeranjang, Barang barang, int jumlah) {
        this.idDetailKeranjang = idDetailKeranjang;
        this.barang = barang;
        this.jumlah = jumlah;
    }

    public int getIdDetailKeranjang() {
        return idDetailKeranjang;
    }

    public Barang getBarang() {
        return barang;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public double hitungSubtotal() {
        return barang.getHarga() * jumlah;
    }
}