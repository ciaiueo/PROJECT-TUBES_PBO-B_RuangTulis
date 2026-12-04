package com.ruangtulis.model;

//INTERFACE - Interface ini menjadi kontrak agar semua metode pembayaran punya method prosesPembayaran() dan getNamaMetode().
public interface Pembayaran {

    boolean prosesPembayaran(double totalHarga);

    String getNamaMetode();
}