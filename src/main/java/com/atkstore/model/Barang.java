package com.atkstore.model;

/**
 * Entitas Barang sesuai tabel `barang` di database atk_store.
 */
public class Barang {

    private int idBarang;
    private String namaBarang;
    private double harga;
    private int stok;
    private String gambar;

    public Barang() {
    }

    public Barang(int idBarang, String namaBarang, double harga, int stok, String gambar) {
        this.idBarang = idBarang;
        this.namaBarang = namaBarang;
        setHarga(harga);
        setStok(stok);
        this.gambar = gambar;
    }

    public boolean isStokCukup(int jumlah) {
        return jumlah > 0 && this.stok >= jumlah;
    }

    public void kurangiStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pengurangan stok harus lebih dari 0.");
        }
        if (this.stok < jumlah) {
            throw new IllegalStateException("Stok barang '" + this.namaBarang + "' tidak mencukupi.");
        }
        this.stok -= jumlah;
    }

    public int getIdBarang() {
        return idBarang;
    }

    public void setIdBarang(int idBarang) {
        this.idBarang = idBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        if (harga < 0) {
            throw new IllegalArgumentException("Harga barang tidak boleh negatif.");
        }
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok barang tidak boleh negatif.");
        }
        this.stok = stok;
    }

    public String getGambar() {
        return gambar;
    }

    public void setGambar(String gambar) {
        this.gambar = gambar;
    }

    @Override
    public String toString() {
        return this.namaBarang;
    }
}
