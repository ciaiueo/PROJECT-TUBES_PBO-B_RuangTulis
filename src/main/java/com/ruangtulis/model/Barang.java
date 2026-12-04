package com.ruangtulis.model;

//CLASS - Class untuk merepresentasikan data produk ATK (id, nama, harga, stok, dan gambar).
public class Barang {

    private int idBarang;
    private String namaBarang;
    private double harga;
    private int stok;
    private String gambar;

    //CONSTRUCTOR - Memberikan nilai awal seluruh atribut barang saat objek Barang dibuat.
    public Barang(int idBarang, String namaBarang, double harga, int stok, String gambar) {

        this.idBarang = idBarang;
        this.namaBarang = namaBarang;
        this.harga = harga;
        this.stok = stok;
        this.gambar = gambar;
    }

    public int getIdBarang() {
        return idBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public double getHarga() {
        return harga;
    }

    public int getStok() {
        return stok;
    }

    public String getGambar() {
        return gambar;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public void setHarga(double harga) {
        this.harga = harga;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public void setGambar(String gambar) {
        this.gambar = gambar;
    }
}