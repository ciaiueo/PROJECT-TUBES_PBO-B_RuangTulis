package com.atkstore.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entitas Keranjang sesuai tabel `keranjang`.
 * Menerapkan Association/Composition terhadap daftar DetailKeranjang (One-to-Many).
 */
public class Keranjang {

    private int idKeranjang;
    private int idPelanggan;
    private LocalDateTime tanggalDibuat;
    private final List<DetailKeranjang> items = new ArrayList<>();

    public Keranjang() {
    }

    public Keranjang(int idKeranjang, int idPelanggan, LocalDateTime tanggalDibuat) {
        this.idKeranjang = idKeranjang;
        this.idPelanggan = idPelanggan;
        this.tanggalDibuat = tanggalDibuat;
    }

    public void setItems(List<DetailKeranjang> daftarItem) {
        this.items.clear();
        if (daftarItem != null) {
            this.items.addAll(daftarItem);
        }
    }

    public List<DetailKeranjang> getItems() {
        return items;
    }

    public double hitungTotal() {
        double total = 0;
        for (DetailKeranjang item : items) {
            total += item.hitungSubtotal();
        }
        return total;
    }

    public int getTotalJumlahBarang() {
        int totalQty = 0;
        for (DetailKeranjang item : items) {
            totalQty += item.getJumlah();
        }
        return totalQty;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int getIdKeranjang() {
        return idKeranjang;
    }

    public void setIdKeranjang(int idKeranjang) {
        this.idKeranjang = idKeranjang;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(int idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public LocalDateTime getTanggalDibuat() {
        return tanggalDibuat;
    }

    public void setTanggalDibuat(LocalDateTime tanggalDibuat) {
        this.tanggalDibuat = tanggalDibuat;
    }
}
